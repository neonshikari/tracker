package com.example.network

import com.example.BuildConfig
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import okhttp3.Call
import okhttp3.Callback
import okhttp3.ConnectionPool
import okhttp3.FormBody
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume

/**
 * Placeholder-aware secrets accessor backed solely by BuildConfig (.env / AI Studio Secrets).
 * Blank or unmodified placeholder strings are treated as unconfigured so providers skip cleanly.
 */
internal object SecretsConfig {
    internal fun sanitize(raw: String?): String? {
        val trimmed = raw?.trim().orEmpty()
        if (trimmed.isEmpty()) return null
        val lower = trimmed.lowercase()
        if (lower.startsWith("your_") ||
            lower.contains("placeholder") ||
            lower == "null" ||
            lower == "default_api_key_placeholder"
        ) {
            return null
        }
        return trimmed
    }

    val tmdbApiKey: String? get() = sanitize(BuildConfig.TMDB_API_KEY)
    val omdbApiKey: String? get() = sanitize(BuildConfig.OMDB_API_KEY)
    val comicVineApiKey: String? get() = sanitize(BuildConfig.COMICVINE_API_KEY)
    val igdbClientId: String? get() = sanitize(BuildConfig.IGDB_CLIENT_ID)
    val igdbClientSecret: String? get() = sanitize(BuildConfig.IGDB_CLIENT_SECRET)
    val hardcoverApiKey: String? get() = sanitize(BuildConfig.HARDCOVER_API_KEY)
}

internal data class HttpResult(
    val code: Int,
    val body: String?
) {
    val isSuccessful: Boolean get() = code in 200..299
}

/**
 * Shared connection-pooled OkHttp client with HTTP/2 multiplexing, strict timeouts,
 * and cooperative coroutine cancellation (in-flight calls abort immediately on cancel).
 */
internal object MediaHttpClient {
    private const val USER_AGENT =
        "Mozilla/5.0 (Linux; Android 14) MediaTracker/2.0 (OkHttp)"
    private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
    private val TEXT_MEDIA_TYPE = "text/plain; charset=utf-8".toMediaType()

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectionPool(ConnectionPool(16, 5, TimeUnit.MINUTES))
        .connectTimeout(4, TimeUnit.SECONDS)
        .readTimeout(5, TimeUnit.SECONDS)
        .writeTimeout(5, TimeUnit.SECONDS)
        .callTimeout(6, TimeUnit.SECONDS)
        .followRedirects(true)
        .retryOnConnectionFailure(true)
        .build()

    suspend fun get(
        url: String,
        headers: Map<String, String> = emptyMap()
    ): String? {
        val result = getDetailed(url, headers)
        return if (result.isSuccessful) result.body else null
    }

    suspend fun getDetailed(
        url: String,
        headers: Map<String, String> = emptyMap()
    ): HttpResult {
        val safeUrl = url.replace("[", "%5B").replace("]", "%5D").replace(" ", "%20")
        val builder = Request.Builder()
            .url(safeUrl)
            .get()
            .header("User-Agent", USER_AGENT)
            .header("Accept", "application/json, text/plain, */*")
        headers.forEach { (k, v) -> builder.header(k, v) }
        return executeCancellable(builder.build())
    }

    suspend fun postJson(
        url: String,
        jsonBody: String,
        headers: Map<String, String> = emptyMap()
    ): String? {
        val result = postJsonDetailed(url, jsonBody, headers)
        return if (result.isSuccessful) result.body else null
    }

    suspend fun postJsonDetailed(
        url: String,
        jsonBody: String,
        headers: Map<String, String> = emptyMap()
    ): HttpResult {
        val builder = Request.Builder()
            .url(url)
            .post(jsonBody.toRequestBody(JSON_MEDIA_TYPE))
            .header("User-Agent", USER_AGENT)
            .header("Accept", "application/json")
        headers.forEach { (k, v) -> builder.header(k, v) }
        return executeCancellable(builder.build())
    }

    suspend fun postRawDetailed(
        url: String,
        body: String,
        headers: Map<String, String> = emptyMap()
    ): HttpResult {
        val builder = Request.Builder()
            .url(url)
            .post(body.toRequestBody(TEXT_MEDIA_TYPE))
            .header("User-Agent", USER_AGENT)
            .header("Accept", "application/json")
        headers.forEach { (k, v) -> builder.header(k, v) }
        return executeCancellable(builder.build())
    }

    suspend fun postFormDetailed(
        url: String,
        formParams: Map<String, String>,
        headers: Map<String, String> = emptyMap()
    ): HttpResult {
        val formBuilder = FormBody.Builder()
        formParams.forEach { (k, v) -> formBuilder.add(k, v) }
        val builder = Request.Builder()
            .url(url)
            .post(formBuilder.build())
            .header("User-Agent", USER_AGENT)
            .header("Accept", "application/json")
        headers.forEach { (k, v) -> builder.header(k, v) }
        return executeCancellable(builder.build())
    }

    private suspend fun executeCancellable(request: Request): HttpResult =
        suspendCancellableCoroutine { continuation ->
            val call = client.newCall(request)
            continuation.invokeOnCancellation {
                call.cancel()
            }
            call.enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    if (continuation.isActive) {
                        continuation.resume(HttpResult(code = -1, body = null))
                    }
                }

                override fun onResponse(call: Call, response: Response) {
                    response.use { res ->
                        val bodyString = try {
                            res.body.string()
                        } catch (_: Exception) {
                            null
                        }
                        if (continuation.isActive) {
                            continuation.resume(HttpResult(code = res.code, body = bodyString))
                        }
                    }
                }
            })
        }
}

/**
 * Thread-safe Twitch OAuth2 Client Credentials manager for IGDB v4.
 * Sends credentials in x-www-form-urlencoded POST body and caches tokens in memory with expiry buffer.
 */
internal object TwitchOAuthManager {
    private const val TOKEN_URL = "https://id.twitch.tv/oauth2/token"
    private const val EXPIRY_BUFFER_MS = 60_000L

    private val mutex = Mutex()
    private var cachedToken: String? = null
    private var tokenExpiryMillis: Long = 0L

    suspend fun getAccessToken(forceRefresh: Boolean = false): Pair<String, String>? {
        val clientId = SecretsConfig.igdbClientId ?: return null
        val clientSecret = SecretsConfig.igdbClientSecret ?: return null

        val now = System.currentTimeMillis()
        if (!forceRefresh) {
            val existing = cachedToken
            if (existing != null && now < tokenExpiryMillis - EXPIRY_BUFFER_MS) {
                return clientId to existing
            }
        }

        return mutex.withLock {
            val lockedNow = System.currentTimeMillis()
            if (!forceRefresh) {
                val existing = cachedToken
                if (existing != null && lockedNow < tokenExpiryMillis - EXPIRY_BUFFER_MS) {
                    return@withLock clientId to existing
                }
            }

            val response = MediaHttpClient.postFormDetailed(
                url = TOKEN_URL,
                formParams = mapOf(
                    "client_id" to clientId,
                    "client_secret" to clientSecret,
                    "grant_type" to "client_credentials"
                )
            )
            if (!response.isSuccessful || response.body.isNullOrBlank()) {
                return@withLock null
            }

            try {
                val json = JSONObject(response.body)
                val accessToken = json.optString("access_token", "").trim()
                val expiresInSec = json.optLong("expires_in", 3600L).coerceAtLeast(120L)
                if (accessToken.isEmpty()) return@withLock null

                cachedToken = accessToken
                tokenExpiryMillis = System.currentTimeMillis() + (expiresInSec * 1000L)
                clientId to accessToken
            } catch (_: Exception) {
                null
            }
        }
    }

    suspend fun invalidateToken() {
        mutex.withLock {
            cachedToken = null
            tokenExpiryMillis = 0L
        }
    }
}

## 2024-05-01 - Managing API Keys Securely with Secrets Gradle Plugin

When migrating hardcoded API keys to `BuildConfig` using the Secrets Gradle Plugin:
1. Always parse the injected `BuildConfig` string carefully, especially if it represents a list (e.g., using `.split(",").map { it.trim() }.filter { it.isNotBlank() && it != "default_api_key_placeholder" }`).
2. Add placeholders to `.env.example` so the variables are correctly parsed by the plugin.
3. In `app/build.gradle.kts`, explicitly map the `System.getenv` variables to `buildConfigField` to ensure CI pipelines (which may not use the `.env` file directly but pass environment variables) can successfully provide the keys during the build process.

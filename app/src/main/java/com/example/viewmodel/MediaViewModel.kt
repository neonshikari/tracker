package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(FlowPreview::class)
class MediaViewModel(application: Application) : AndroidViewModel(application) {

    private val sharedSearchEngine = com.example.network.MediaSearchEngine()
    private val repository: MediaRepository
    private val authRepository: AuthRepository
    private val visualSearchEngine = com.example.network.VisualSearchEngine(sharedSearchEngine)

    val currentUser: StateFlow<User?>
    val allUsers: StateFlow<List<User>>

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    // Visual Search State
    sealed interface VisualSearchUiState {
        object Idle : VisualSearchUiState
        data class Analyzing(val bitmap: android.graphics.Bitmap) : VisualSearchUiState
        data class Result(val result: com.example.network.VisualSearchResult) : VisualSearchUiState
    }

    private val _visualSearchUiState = MutableStateFlow<VisualSearchUiState>(VisualSearchUiState.Idle)
    val visualSearchUiState: StateFlow<VisualSearchUiState> = _visualSearchUiState.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        repository = MediaRepository(database.mediaDao(), sharedSearchEngine)
        authRepository = AuthRepository(database.userDao())

        currentUser = authRepository.currentUser
        allUsers = authRepository.allUsers
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }

    val allMedia: StateFlow<List<MediaItem>> = repository.allMedia
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val inProgressMedia: StateFlow<List<MediaItem>> = repository.inProgressMedia
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteMedia: StateFlow<List<MediaItem>> = repository.favoriteMedia
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedCategory = MutableStateFlow<MediaType?>(null) // null = All in library
    val isViewingAllCollection = MutableStateFlow(false)    // true when "All Library" is opened from Collections list
    val selectedStatus = MutableStateFlow<MediaStatus?>(null)     // null = All statuses
    val searchQuery = MutableStateFlow("")
    val selectedSortOption = MutableStateFlow<SortOption>(SortOption.DATE_ADDED)
    val sortDirection = MutableStateFlow<SortDirection>(SortDirection.DESCENDING)

    val filteredMedia: StateFlow<List<MediaItem>> = combine(
        allMedia,
        selectedCategory,
        selectedStatus,
        searchQuery,
        selectedSortOption,
        sortDirection
    ) { flows: Array<*> ->
        @Suppress("UNCHECKED_CAST")
        val mediaList = flows[0] as List<MediaItem>
        val category = flows[1] as MediaType?
        val status = flows[2] as MediaStatus?
        val query = flows[3] as String
        val sortOpt = flows[4] as SortOption
        val sortDir = flows[5] as SortDirection

        val trimmed = query.trim().lowercase()
        val filtered = mediaList.filter { item ->
            val matchesCategory = category == null || item.category == category
            val matchesStatus = status == null || item.status == status
            val matchesQuery = trimmed.isEmpty() ||
                    item.title.lowercase().contains(trimmed) ||
                    (item.creator?.lowercase()?.contains(trimmed) == true) ||
                    (item.genres?.lowercase()?.contains(trimmed) == true)
            matchesCategory && matchesStatus && matchesQuery
        }

        val sorted = when (sortOpt) {
            SortOption.DATE_ADDED -> filtered.sortedBy { it.addedDate }
            SortOption.DATE_UPDATED -> filtered.sortedBy { it.lastUpdated }
            SortOption.RELEASE_DATE -> filtered.sortedBy { item ->
                item.releaseYear?.take(4)?.toIntOrNull() ?: 0
            }
            SortOption.TITLE -> filtered.sortedBy { it.title.lowercase() }
            SortOption.RATING -> filtered.sortedBy { it.rating }
            SortOption.PROGRESS -> filtered.sortedBy { it.progressPercentage }
        }

        if (sortDir == SortDirection.DESCENDING) {
            sorted.reversed()
        } else {
            sorted
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Internet Search State (single-category only; All-Categories search removed)
    val internetSearchQuery = MutableStateFlow("")
    val internetSearchCategory = MutableStateFlow(MediaType.MOVIE)
    val internetSearchMusicOption = MutableStateFlow(com.example.data.MusicSearchOption.ALBUM)
    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    private val _searchResults = MutableStateFlow<List<SearchResultItem>>(emptyList())
    val searchResults: StateFlow<List<SearchResultItem>> = _searchResults.asStateFlow()

    init {
        // Debounced search with collectLatest so new input immediately cancels in-flight HTTP calls
        viewModelScope.launch {
            combine(internetSearchQuery, internetSearchCategory, internetSearchMusicOption) { query, category, musicOption ->
                Triple(query, category, musicOption)
            }.debounce(300).collectLatest { (query, category, musicOption) ->
                if (query.trim().isEmpty()) {
                    _searchResults.value = emptyList()
                    _isSearching.value = false
                    return@collectLatest
                }
                _isSearching.value = true
                try {
                    val results = repository.searchInternetCatalog(query, category, musicOption)
                    _searchResults.value = results
                } finally {
                    _isSearching.value = false
                }
            }
        }
    }

    fun selectCategory(category: MediaType?) {
        selectedCategory.value = category
        isViewingAllCollection.value = false
    }

    fun openAllCollection() {
        selectedCategory.value = null
        isViewingAllCollection.value = true
    }

    fun returnToCollectionsDirectory() {
        selectedCategory.value = null
        isViewingAllCollection.value = false
    }

    fun selectStatus(status: MediaStatus?) {
        selectedStatus.value = status
    }

    fun selectSortOption(option: SortOption) {
        if (selectedSortOption.value == option) {
            // Toggle direction if same option is reselected
            sortDirection.value = sortDirection.value.toggle()
        } else {
            selectedSortOption.value = option
            // Default direction: TITLE defaults to ASCENDING, others to DESCENDING
            sortDirection.value = if (option == SortOption.TITLE) SortDirection.ASCENDING else SortDirection.DESCENDING
        }
    }

    fun toggleSortDirection() {
        sortDirection.value = sortDirection.value.toggle()
    }

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun updateInternetSearchQuery(query: String) {
        internetSearchQuery.value = query
    }

    fun selectInternetSearchCategory(category: MediaType) {
        internetSearchCategory.value = category
    }

    fun selectInternetSearchMusicOption(option: com.example.data.MusicSearchOption) {
        internetSearchMusicOption.value = option
    }

    fun startVisualSearch(
        bitmap: android.graphics.Bitmap,
        category: MediaType = internetSearchCategory.value
    ) {
        _visualSearchUiState.value = VisualSearchUiState.Analyzing(bitmap)
        viewModelScope.launch {
            val result = visualSearchEngine.analyzeAndSearch(bitmap, category)
            _visualSearchUiState.value = VisualSearchUiState.Result(result)
        }
    }

    fun reSearchVisualQuery(
        newQuery: String,
        bitmap: android.graphics.Bitmap,
        category: MediaType = internetSearchCategory.value
    ) {
        _visualSearchUiState.value = VisualSearchUiState.Analyzing(bitmap)
        viewModelScope.launch {
            val results = repository.searchInternetCatalog(newQuery, category)
            _visualSearchUiState.value = VisualSearchUiState.Result(
                com.example.network.VisualSearchResult(
                    bitmap = bitmap,
                    recognizedText = newQuery,
                    extractedQuery = newQuery,
                    matchedItems = results,
                    category = category
                )
            )
        }
    }

    fun clearVisualSearch() {
        _visualSearchUiState.value = VisualSearchUiState.Idle
    }

    fun fetchTracksForSearchItem(itemId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val item = _searchResults.value.find { it.id == itemId } ?: return@launch
            if (item.category == MediaType.MUSIC && item.tracksData == null) {
                val tracksData = repository.fetchAlbumTracks(item)
                if (tracksData != null) {
                    _searchResults.update { list ->
                        list.map { existing ->
                            if (existing.id == itemId) existing.copy(tracksData = tracksData) else existing
                        }
                    }
                }
            }
        }
    }

    fun fetchSeasonsForSearchItem(itemId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val item = _searchResults.value.find { it.id == itemId } ?: return@launch
            if (item.category == MediaType.TV_SHOW && item.seasonsData == null) {
                val seasonDetails = repository.fetchTvSeasons(item)
                if (seasonDetails != null) {
                    val (totalEpisodes, seasonsJson) = seasonDetails
                    if (seasonsJson != null) {
                        _searchResults.update { list ->
                            list.map { existing ->
                                if (existing.id == itemId) {
                                    existing.copy(
                                        totalProgress = if (totalEpisodes > 0) totalEpisodes else existing.totalProgress,
                                        seasonsData = seasonsJson
                                    )
                                } else {
                                    existing
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    fun addFromSearchResult(
        searchItem: SearchResultItem,
        status: MediaStatus = MediaStatus.IN_PROGRESS,
        initialProgress: Int = 0
    ) {
        viewModelScope.launch {
            val isMovie = searchItem.category == MediaType.MOVIE
            val initialTimesWatched = if (status == MediaStatus.COMPLETED) 1 else 0

            var resolvedSeasonsData = searchItem.seasonsData
            var resolvedTotalProgress = searchItem.totalProgress
            if (resolvedSeasonsData == null && searchItem.category == MediaType.TV_SHOW) {
                val fetched = withContext(Dispatchers.IO) {
                    repository.fetchTvSeasons(searchItem)
                }
                if (fetched != null) {
                    resolvedTotalProgress = fetched.first
                    resolvedSeasonsData = fetched.second
                }
            }

            val finalSeasonsData = resolvedSeasonsData ?: if ((searchItem.category == MediaType.TV_SHOW || searchItem.category == MediaType.ANIME) && resolvedTotalProgress > 0) {
                TvSeason.toJsonArray(TvSeason.generateDefaultSeasons(resolvedTotalProgress))
            } else null

            val parsedSeasons = TvSeason.parseList(finalSeasonsData)
            val seasonEpisodeSum = if (parsedSeasons.isNotEmpty()) parsedSeasons.sumOf { it.episodeCount } else resolvedTotalProgress
            val effectiveTotal = if (seasonEpisodeSum > 0) seasonEpisodeSum else resolvedTotalProgress

            val computedProgress = when {
                isMovie -> 0
                status == MediaStatus.COMPLETED && effectiveTotal > 0 -> effectiveTotal
                else -> initialProgress
            }

            var finalTracksData = searchItem.tracksData
            if (finalTracksData == null && searchItem.category == MediaType.MUSIC) {
                finalTracksData = withContext(Dispatchers.IO) {
                    repository.fetchAlbumTracks(searchItem)
                }
            }
            if (finalTracksData == null && searchItem.category == MediaType.MUSIC && searchItem.totalProgress > 0) {
                finalTracksData = AlbumTrack.toJsonArray(AlbumTrack.generateDefaultTracks(searchItem.totalProgress, searchItem.title))
            }

            val newItem = MediaItem(
                id = searchItem.id,
                title = searchItem.title,
                originalTitle = searchItem.originalTitle,
                category = searchItem.category,
                status = status,
                rating = 0.0f, // Your rating is empty (0.0) by default
                timesWatched = initialTimesWatched,
                progress = computedProgress,
                totalProgress = if (isMovie) 0 else effectiveTotal,
                thumbnailUrl = searchItem.thumbnailUrl,
                backdropUrl = searchItem.backdropUrl,
                releaseYear = searchItem.releaseYear,
                creator = searchItem.creator,
                genres = searchItem.genres,
                synopsis = searchItem.synopsis,
                seasonsData = finalSeasonsData,
                tracksData = finalTracksData,
                addedDate = System.currentTimeMillis(),
                lastUpdated = System.currentTimeMillis()
            )
            repository.insertMedia(newItem)
        }
    }

    fun addCustomMedia(
        title: String,
        category: MediaType,
        status: MediaStatus,
        totalProgress: Int,
        initialProgress: Int,
        rating: Float,
        creator: String?,
        releaseYear: String?,
        synopsis: String?,
        notes: String?,
        timesWatched: Int = 0,
        seasonsData: String? = null,
        tracksData: String? = null
    ) {
        viewModelScope.launch {
            val isMovie = category == MediaType.MOVIE
            val finalSeasonsData = seasonsData ?: if ((category == MediaType.TV_SHOW || category == MediaType.ANIME) && totalProgress > 0) {
                TvSeason.toJsonArray(TvSeason.generateDefaultSeasons(totalProgress))
            } else null

            val parsedSeasons = TvSeason.parseList(finalSeasonsData)
            val seasonEpisodeSum = if (parsedSeasons.isNotEmpty()) parsedSeasons.sumOf { it.episodeCount } else totalProgress
            val effectiveTotal = if (seasonEpisodeSum > 0) seasonEpisodeSum else totalProgress

            val computedProgress = when {
                isMovie -> 0
                status == MediaStatus.COMPLETED && effectiveTotal > 0 -> effectiveTotal
                else -> initialProgress
            }

            val finalTracksData = tracksData ?: if (category == MediaType.MUSIC && totalProgress > 0) {
                AlbumTrack.toJsonArray(AlbumTrack.generateDefaultTracks(totalProgress, title))
            } else null

            val newItem = MediaItem(
                title = title,
                category = category,
                status = status,
                progress = computedProgress,
                totalProgress = if (isMovie) 0 else effectiveTotal,
                rating = rating,
                timesWatched = if (timesWatched > 0) timesWatched else (if (status == MediaStatus.COMPLETED) 1 else 0),
                creator = creator,
                releaseYear = releaseYear ?: "2026",
                synopsis = synopsis,
                notes = notes,
                seasonsData = finalSeasonsData,
                tracksData = finalTracksData,
                thumbnailUrl = "https://images.unsplash.com/photo-1534447677768-be436bb09401?w=500&auto=format&fit=crop",
                backdropUrl = "https://images.unsplash.com/photo-1509198397868-475647b2a1e5?w=1000&auto=format&fit=crop"
            )
            repository.insertMedia(newItem)
        }
    }

    fun addMedia(item: MediaItem) {
        viewModelScope.launch {
            repository.insertMedia(item)
        }
    }

    fun toggleTrackFavorite(id: String, trackNumber: Int) {
        viewModelScope.launch {
            repository.toggleTrackFavorite(id, trackNumber)
        }
    }

    fun updateAlbumTracks(id: String, tracks: List<AlbumTrack>) {
        viewModelScope.launch {
            repository.updateAlbumTracks(id, tracks)
        }
    }

    fun updateSeasonEpisode(id: String, seasonNumber: Int, episodeInSeason: Int) {
        viewModelScope.launch {
            repository.updateSeasonEpisodeProgress(id, seasonNumber, episodeInSeason)
        }
    }

    fun completeSeason(id: String, seasonNumber: Int) {
        viewModelScope.launch {
            repository.completeSeason(id, seasonNumber)
        }
    }

    fun resetSeason(id: String, seasonNumber: Int) {
        viewModelScope.launch {
            repository.resetSeason(id, seasonNumber)
        }
    }

    fun incrementProgress(id: String) {
        viewModelScope.launch {
            repository.incrementProgress(id, 1)
        }
    }

    fun decrementProgress(id: String) {
        viewModelScope.launch {
            repository.decrementProgress(id, 1)
        }
    }

    fun incrementTimesWatched(id: String) {
        viewModelScope.launch {
            repository.incrementTimesWatched(id, 1)
        }
    }

    fun decrementTimesWatched(id: String) {
        viewModelScope.launch {
            repository.decrementTimesWatched(id, 1)
        }
    }

    fun updateTimesWatched(id: String, count: Int) {
        viewModelScope.launch {
            repository.updateTimesWatched(id, count)
        }
    }

    fun updateProgressDirect(id: String, progress: Int) {
        viewModelScope.launch {
            val item = repository.getMediaById(id).firstOrNull() ?: return@launch
            val updated = item.copy(progress = progress.coerceAtLeast(0))
            repository.updateMedia(updated)
        }
    }

    fun updateStatus(id: String, status: MediaStatus) {
        viewModelScope.launch {
            repository.updateStatus(id, status)
        }
    }

    fun updateRating(id: String, rating: Float) {
        viewModelScope.launch {
            repository.updateRating(id, rating)
        }
    }

    fun toggleFavorite(id: String) {
        viewModelScope.launch {
            repository.toggleFavorite(id)
        }
    }

    fun updateNotes(id: String, notes: String) {
        viewModelScope.launch {
            repository.updateNotes(id, notes)
        }
    }

    fun deleteMedia(id: String) {
        viewModelScope.launch {
            repository.deleteMedia(id)
        }
    }

    fun clearLibrary() {
        viewModelScope.launch {
            repository.deleteAllMedia()
        }
    }

    fun exportLibraryToCsv(category: MediaType? = null): String {
        val items = allMedia.value.let { list ->
            if (category == null) list else list.filter { it.category == category }
        }
        return CsvHelper.exportToCsv(items)
    }

    fun exportCategoriesSeparately(): Map<MediaType, String> {
        return CsvHelper.exportByCategory(allMedia.value)
    }

    fun previewImportCounts(parsedItems: List<MediaItem>): Pair<Int, Int> {
        return MediaRepository.previewUpsertCounts(parsedItems, allMedia.value)
    }

    suspend fun importCsvContent(csvText: String, targetCategory: MediaType? = null): CsvImportResult {
        val parseResult = withContext(Dispatchers.Default) {
            CsvHelper.parseCsv(csvText, targetCategory)
        }
        if (parseResult.items.isEmpty()) {
            return CsvImportResult(parseResult, addedCount = 0, updatedCount = 0)
        }
        val (added, updated) = withContext(Dispatchers.IO) {
            repository.upsertImportedMedia(parseResult.items)
        }
        return CsvImportResult(parseResult, addedCount = added, updatedCount = updated)
    }

    fun getMediaByIdFlow(id: String): Flow<MediaItem?> {
        return repository.getMediaById(id)
    }

    fun clearAuthError() {
        _authError.value = null
    }

    fun register(username: String, email: String, pass: String, fullName: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _authError.value = null
            val result = authRepository.register(username, email, pass, fullName)
            result.onSuccess {
                onSuccess()
            }.onFailure { err ->
                _authError.value = err.message ?: "Registration failed."
            }
        }
    }

    fun login(identifier: String, pass: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _authError.value = null
            val result = authRepository.login(identifier, pass)
            result.onSuccess {
                onSuccess()
            }.onFailure { err ->
                _authError.value = err.message ?: "Login failed."
            }
        }
    }

    fun switchUser(user: User) {
        viewModelScope.launch {
            authRepository.switchUser(user)
        }
    }

    fun logout() {
        authRepository.logout()
    }

    fun updateProfile(fullName: String, bio: String, avatarUrl: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _authError.value = null
            val result = authRepository.updateProfile(fullName, bio, avatarUrl)
            result.onSuccess {
                onSuccess()
            }.onFailure { err ->
                _authError.value = err.message ?: "Profile update failed."
            }
        }
    }
}

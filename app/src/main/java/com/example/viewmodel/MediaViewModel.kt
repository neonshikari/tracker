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

    private val repository: MediaRepository
    private val authRepository: AuthRepository
    private val visualSearchEngine = com.example.network.VisualSearchEngine(com.example.network.MediaSearchEngine())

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
        repository = MediaRepository(database.mediaDao())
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
    val selectedStatus = MutableStateFlow<MediaStatus?>(null)     // null = All in library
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

    // Internet Search State
    val internetSearchQuery = MutableStateFlow("")
    val internetSearchCategory = MutableStateFlow<MediaType?>(MediaType.MOVIE)
    val internetSearchMusicOption = MutableStateFlow(com.example.data.MusicSearchOption.ALBUM)
    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    private val _searchResults = MutableStateFlow<List<SearchResultItem>>(emptyList())
    val searchResults: StateFlow<List<SearchResultItem>> = _searchResults.asStateFlow()

    init {
        // Debounce internet search
        viewModelScope.launch {
            combine(internetSearchQuery, internetSearchCategory, internetSearchMusicOption) { query, category, musicOption ->
                Triple(query, category, musicOption)
            }.debounce(300).collect { (query, category, musicOption) ->
                _isSearching.value = true
                val results = repository.searchInternetCatalog(query, category, musicOption)
                _searchResults.value = results
                _isSearching.value = false
            }
        }
    }

    fun selectCategory(category: MediaType?) {
        selectedCategory.value = category
        if (category == null) {
            selectedStatus.value = null
        }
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

    fun selectInternetSearchCategory(category: MediaType?) {
        internetSearchCategory.value = category
    }

    fun selectInternetSearchMusicOption(option: com.example.data.MusicSearchOption) {
        internetSearchMusicOption.value = option
    }

    fun startVisualSearch(bitmap: android.graphics.Bitmap, category: MediaType? = internetSearchCategory.value) {
        _visualSearchUiState.value = VisualSearchUiState.Analyzing(bitmap)
        viewModelScope.launch {
            val result = visualSearchEngine.analyzeAndSearch(bitmap, category)
            _visualSearchUiState.value = VisualSearchUiState.Result(result)
        }
    }

    fun reSearchVisualQuery(newQuery: String, bitmap: android.graphics.Bitmap, category: MediaType? = internetSearchCategory.value) {
        viewModelScope.launch {
            val results = repository.searchInternetCatalog(newQuery, category)
            _visualSearchUiState.value = VisualSearchUiState.Result(
                com.example.network.VisualSearchResult(
                    bitmap = bitmap,
                    recognizedText = newQuery,
                    extractedQuery = newQuery,
                    matchedItems = results
                )
            )
        }
    }

    fun clearVisualSearch() {
        _visualSearchUiState.value = VisualSearchUiState.Idle
    }


    fun fetchTracksForSearchItem(itemId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val items = _searchResults.value.toMutableList()
            val index = items.indexOfFirst { it.id == itemId }
            if (index != -1) {
                val item = items[index]
                if (item.category == MediaType.MUSIC && item.tracksData == null) {
                    val tracksData = repository.fetchAlbumTracks(item)
                    if (tracksData != null) {
                        items[index] = item.copy(tracksData = tracksData)
                        _searchResults.value = items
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
            val finalSeasonsData = searchItem.seasonsData ?: if ((searchItem.category == MediaType.TV_SHOW || searchItem.category == MediaType.ANIME) && searchItem.totalProgress > 0) {
                TvSeason.toJsonArray(TvSeason.generateDefaultSeasons(searchItem.totalProgress))
            } else null

            val parsedSeasons = TvSeason.parseList(finalSeasonsData)
            val seasonEpisodeSum = if (parsedSeasons.isNotEmpty()) parsedSeasons.sumOf { it.episodeCount } else searchItem.totalProgress
            val effectiveTotal = if (seasonEpisodeSum > 0) seasonEpisodeSum else searchItem.totalProgress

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

    fun exportLibraryToCsv(): String {
        val items = allMedia.value
        return CsvHelper.exportToCsv(items)
    }

    suspend fun importCsvContent(csvText: String, targetCategory: MediaType? = null): CsvParseResult {
        val result = CsvHelper.parseCsv(csvText, targetCategory)
        if (result.items.isNotEmpty()) {
            repository.insertMediaList(result.items)
        }
        return result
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
                // SECURITY: Return generic error to prevent data leakage
                _authError.value = "Registration failed."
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
                // SECURITY: Return generic error to prevent data leakage
                _authError.value = "Login failed."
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
                // SECURITY: Return generic error to prevent data leakage
                _authError.value = "Profile update failed."
            }
        }
    }

    private suspend fun seedStarterItems() {
        val starters = listOf(
            MediaItem(
                id = "starter-dune2",
                title = "Dune: Part Two",
                category = MediaType.MOVIE,
                status = MediaStatus.COMPLETED,
                rating = 5.0f,
                progress = 0,
                totalProgress = 0,
                releaseYear = "2024",
                creator = "Denis Villeneuve",
                genres = "Sci-Fi, Adventure",
                synopsis = "Paul Atreides unites with Chani and the Fremen while seeking revenge against the conspirators who destroyed his family.",
                thumbnailUrl = "https://images.unsplash.com/photo-1534447677768-be436bb09401?w=500&auto=format&fit=crop",
                backdropUrl = "https://images.unsplash.com/photo-1509198397868-475647b2a1e5?w=1000&auto=format&fit=crop",
                isFavorite = true,
                notes = "Visual masterpiece! The sound design was breathtaking."
            ),
            MediaItem(
                id = "starter-arcane",
                title = "Arcane",
                category = MediaType.TV_SHOW,
                status = MediaStatus.IN_PROGRESS,
                rating = 4.9f,
                progress = 12,
                totalProgress = 18,
                releaseYear = "2021",
                creator = "Fortiche / Riot Games",
                genres = "Animation, Sci-Fi",
                synopsis = "Set in Piltover and Zaun, the story follows the origins of Vi and Jinx.",
                thumbnailUrl = "https://images.unsplash.com/photo-1563089145-599997674d42?w=500&auto=format&fit=crop",
                backdropUrl = "https://images.unsplash.com/photo-1550745165-9bc0b252726f?w=1000&auto=format&fit=crop",
                isFavorite = true,
                notes = "Season 2 episodes are incredible!"
            ),
            MediaItem(
                id = "starter-eldenring",
                title = "Elden Ring",
                category = MediaType.GAME,
                status = MediaStatus.IN_PROGRESS,
                rating = 4.8f,
                progress = 65,
                totalProgress = 100,
                releaseYear = "2022",
                creator = "FromSoftware",
                genres = "Action RPG, Open World",
                synopsis = "Explore the Lands Between and become the Elden Lord.",
                thumbnailUrl = "https://images.unsplash.com/photo-1542751371-adc38448a05e?w=500&auto=format&fit=crop",
                backdropUrl = "https://images.unsplash.com/photo-1511512578047-dfb367046420?w=1000&auto=format&fit=crop",
                isFavorite = true,
                notes = "Currently at Leyndell Royal Capital."
            ),
            MediaItem(
                id = "starter-hailmary",
                title = "Project Hail Mary",
                category = MediaType.BOOK,
                status = MediaStatus.IN_PROGRESS,
                rating = 4.7f,
                progress = 320,
                totalProgress = 496,
                releaseYear = "2021",
                creator = "Andy Weir",
                genres = "Sci-Fi, Hard Sci-Fi",
                synopsis = "Ryland Grace is the sole survivor on a desperate mission to save humanity.",
                thumbnailUrl = "https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?w=500&auto=format&fit=crop",
                backdropUrl = "https://images.unsplash.com/photo-1451187580459-43490279c0fa?w=1000&auto=format&fit=crop",
                isFavorite = false,
                notes = "Rocky is such an amazing character!"
            ),
            MediaItem(
                id = "starter-chainsawman",
                title = "Chainsaw Man",
                category = MediaType.MANGA,
                status = MediaStatus.IN_PROGRESS,
                rating = 4.8f,
                progress = 145,
                totalProgress = 170,
                releaseYear = "2018",
                creator = "Tatsuki Fujimoto",
                genres = "Action, Horror",
                synopsis = "Denji fuses with Pochita the Chainsaw Devil.",
                thumbnailUrl = "https://images.unsplash.com/photo-1607604276583-eef5d076aa5f?w=500&auto=format&fit=crop",
                backdropUrl = "https://images.unsplash.com/photo-1542751371-adc38448a05e?w=1000&auto=format&fit=crop",
                isFavorite = false
            ),
            MediaItem(
                id = "starter-fmab",
                title = "Fullmetal Alchemist: Brotherhood",
                category = MediaType.ANIME,
                status = MediaStatus.COMPLETED,
                rating = 5.0f,
                progress = 64,
                totalProgress = 64,
                releaseYear = "2009",
                creator = "Studio Bones",
                genres = "Action, Fantasy",
                synopsis = "Two alchemy-practicing brothers seek the Philosopher's Stone.",
                thumbnailUrl = "https://images.unsplash.com/photo-1578632767115-351597cf2477?w=500&auto=format&fit=crop",
                backdropUrl = "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=1000&auto=format&fit=crop",
                isFavorite = true
            ),
            MediaItem(
                id = "starter-abbeyroad",
                title = "Abbey Road",
                category = MediaType.MUSIC,
                status = MediaStatus.COMPLETED,
                rating = 5.0f,
                progress = 17,
                totalProgress = 17,
                timesWatched = 12,
                releaseYear = "1969",
                creator = "The Beatles",
                genres = "Rock, Pop Rock",
                synopsis = "The eleventh studio album by the English rock band the Beatles, featuring Come Together, Something, and Here Comes the Sun.",
                thumbnailUrl = "https://images.unsplash.com/photo-1514525253161-7a46d19cd819?w=500&auto=format&fit=crop",
                backdropUrl = "https://images.unsplash.com/photo-1470225620780-dba8ba36b745?w=1000&auto=format&fit=crop",
                isFavorite = true,
                tracksData = AlbumTrack.toJsonArray(
                    listOf(
                        AlbumTrack(1, "Come Together", "4:20", isFavorite = true),
                        AlbumTrack(2, "Something", "3:03", isFavorite = true),
                        AlbumTrack(3, "Maxwell's Silver Hammer", "3:27"),
                        AlbumTrack(4, "Oh! Darling", "3:26"),
                        AlbumTrack(5, "Octopus's Garden", "2:51"),
                        AlbumTrack(6, "I Want You (She's So Heavy)", "7:47"),
                        AlbumTrack(7, "Here Comes the Sun", "3:05", isFavorite = true),
                        AlbumTrack(8, "Because", "2:45"),
                        AlbumTrack(9, "You Never Give Me Your Money", "4:02"),
                        AlbumTrack(10, "Sun King", "2:26"),
                        AlbumTrack(11, "Mean Mr Mustard", "1:06"),
                        AlbumTrack(12, "Polythene Pam", "1:12"),
                        AlbumTrack(13, "She Came In Through the Bathroom Window", "1:57"),
                        AlbumTrack(14, "Golden Slumbers", "1:31", isFavorite = true),
                        AlbumTrack(15, "Carry That Weight", "1:36"),
                        AlbumTrack(16, "The End", "2:20"),
                        AlbumTrack(17, "Her Majesty", "0:23")
                    )
                ),
                notes = "One of the greatest rock albums of all time. The medley on Side B is pure magic."
            )
        )

        repository.insertMediaList(starters)
    }
}

package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class)
class MediaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MediaRepository
    private val authRepository: AuthRepository

    val currentUser: StateFlow<User?>
    val allUsers: StateFlow<List<User>>

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        repository = MediaRepository(database.mediaDao())
        authRepository = AuthRepository(database.userDao())

        currentUser = authRepository.currentUser
        allUsers = authRepository.allUsers
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        // Initialize default user
        viewModelScope.launch {
            authRepository.initDefaultAccountIfEmpty()
        }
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

    val filteredMedia: StateFlow<List<MediaItem>> = combine(
        allMedia,
        selectedCategory,
        selectedStatus,
        searchQuery
    ) { mediaList, category, status, query ->
        val trimmed = query.trim().lowercase()
        mediaList.filter { item ->
            val matchesCategory = category == null || item.category == category
            val matchesStatus = status == null || item.status == status
            val matchesQuery = trimmed.isEmpty() ||
                    item.title.lowercase().contains(trimmed) ||
                    (item.creator?.lowercase()?.contains(trimmed) == true) ||
                    (item.genres?.lowercase()?.contains(trimmed) == true)
            matchesCategory && matchesStatus && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Internet Search State
    val internetSearchQuery = MutableStateFlow("")
    val internetSearchCategory = MutableStateFlow<MediaType?>(MediaType.MOVIE)
    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    private val _searchResults = MutableStateFlow<List<SearchResultItem>>(emptyList())
    val searchResults: StateFlow<List<SearchResultItem>> = _searchResults.asStateFlow()

    init {
        // Debounce internet search
        viewModelScope.launch {
            combine(internetSearchQuery, internetSearchCategory) { query, category ->
                Pair(query, category)
            }.debounce(300).collect { (query, category) ->
                _isSearching.value = true
                val results = repository.searchInternetCatalog(query, category)
                _searchResults.value = results
                _isSearching.value = false
            }
        }
    }

    fun selectCategory(category: MediaType?) {
        selectedCategory.value = category
    }

    fun selectStatus(status: MediaStatus?) {
        selectedStatus.value = status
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

    fun addFromSearchResult(
        searchItem: SearchResultItem,
        status: MediaStatus = MediaStatus.IN_PROGRESS,
        initialProgress: Int = 0
    ) {
        viewModelScope.launch {
            val newItem = MediaItem(
                id = searchItem.id,
                title = searchItem.title,
                originalTitle = searchItem.originalTitle,
                category = searchItem.category,
                status = status,
                rating = searchItem.defaultRating,
                progress = initialProgress,
                totalProgress = searchItem.totalProgress,
                thumbnailUrl = searchItem.thumbnailUrl,
                backdropUrl = searchItem.backdropUrl,
                releaseYear = searchItem.releaseYear,
                creator = searchItem.creator,
                genres = searchItem.genres,
                synopsis = searchItem.synopsis,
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
        notes: String?
    ) {
        viewModelScope.launch {
            val newItem = MediaItem(
                title = title,
                category = category,
                status = status,
                progress = initialProgress,
                totalProgress = totalProgress,
                rating = rating,
                creator = creator,
                releaseYear = releaseYear ?: "2026",
                synopsis = synopsis,
                notes = notes,
                thumbnailUrl = "https://images.unsplash.com/photo-1534447677768-be436bb09401?w=500&auto=format&fit=crop",
                backdropUrl = "https://images.unsplash.com/photo-1509198397868-475647b2a1e5?w=1000&auto=format&fit=crop"
            )
            repository.insertMedia(newItem)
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

    private suspend fun seedStarterItems() {
        val starters = listOf(
            MediaItem(
                id = "starter-dune2",
                title = "Dune: Part Two",
                category = MediaType.MOVIE,
                status = MediaStatus.COMPLETED,
                rating = 5.0f,
                progress = 166,
                totalProgress = 166,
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
            )
        )

        for (item in starters) {
            repository.insertMedia(item)
        }
    }
}

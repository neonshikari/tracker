package com.example.network

import com.example.data.MediaType
import com.example.data.SearchResultItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

class MediaSearchEngine {

    // Comprehensive curated catalog database spanning all 7 categories
    private val catalog: List<SearchResultItem> = listOf(
        // --- MOVIES ---
        SearchResultItem(
            id = "mov-dune2",
            title = "Dune: Part Two",
            category = MediaType.MOVIE,
            releaseYear = "2024",
            creator = "Denis Villeneuve",
            genres = "Sci-Fi, Adventure, Drama",
            synopsis = "Paul Atreides unites with Chani and the Fremen while seeking revenge against the conspirators who destroyed his family.",
            totalProgress = 166, // runtime in min
            thumbnailUrl = "https://images.unsplash.com/photo-1534447677768-be436bb09401?w=500&auto=format&fit=crop",
            backdropUrl = "https://images.unsplash.com/photo-1509198397868-475647b2a1e5?w=1000&auto=format&fit=crop",
            defaultRating = 4.8f
        ),
        SearchResultItem(
            id = "mov-interstellar",
            title = "Interstellar",
            category = MediaType.MOVIE,
            releaseYear = "2014",
            creator = "Christopher Nolan",
            genres = "Sci-Fi, Drama, Mystery",
            synopsis = "When Earth becomes uninhabitable in the future, a farmer and ex-NASA pilot, Joseph Cooper, is tasked to pilot a spacecraft, along with a team of researchers, to find a new planet for humans.",
            totalProgress = 169,
            thumbnailUrl = "https://images.unsplash.com/photo-1451187580459-43490279c0fa?w=500&auto=format&fit=crop",
            backdropUrl = "https://images.unsplash.com/photo-1506703719100-a0f3a48c0f86?w=1000&auto=format&fit=crop",
            defaultRating = 4.9f
        ),
        SearchResultItem(
            id = "mov-spiritedaway",
            title = "Spirited Away",
            category = MediaType.MOVIE,
            releaseYear = "2001",
            creator = "Hayao Miyazaki",
            genres = "Animation, Fantasy, Adventure",
            synopsis = "During her family's move to the suburbs, a 10-year-old girl wanders into a world ruled by gods, witches, and spirits, and where humans are changed into beasts.",
            totalProgress = 125,
            thumbnailUrl = "https://images.unsplash.com/photo-1578632767115-351597cf2477?w=500&auto=format&fit=crop",
            backdropUrl = "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=1000&auto=format&fit=crop",
            defaultRating = 4.9f
        ),
        SearchResultItem(
            id = "mov-oppenheimer",
            title = "Oppenheimer",
            category = MediaType.MOVIE,
            releaseYear = "2023",
            creator = "Christopher Nolan",
            genres = "Biography, Drama, History",
            synopsis = "The story of American scientist J. Robert Oppenheimer and his role in the development of the atomic bomb.",
            totalProgress = 180,
            thumbnailUrl = "https://images.unsplash.com/photo-1440404653325-ab127d49abc1?w=500&auto=format&fit=crop",
            backdropUrl = "https://images.unsplash.com/photo-1469854523086-cc02fe5d8800?w=1000&auto=format&fit=crop",
            defaultRating = 4.7f
        ),

        // --- TV SHOWS ---
        SearchResultItem(
            id = "tv-arcane",
            title = "Arcane",
            category = MediaType.TV_SHOW,
            releaseYear = "2021",
            creator = "Fortiche / Riot Games",
            genres = "Animation, Action, Sci-Fi",
            synopsis = "Set in the utopian region of Piltover and the oppressed underground of Zaun, the story follows the origins of two iconic League champions-and the power that will tear them apart.",
            totalProgress = 18, // 18 episodes across 2 seasons
            thumbnailUrl = "https://images.unsplash.com/photo-1563089145-599997674d42?w=500&auto=format&fit=crop",
            backdropUrl = "https://images.unsplash.com/photo-1550745165-9bc0b252726f?w=1000&auto=format&fit=crop",
            defaultRating = 4.9f
        ),
        SearchResultItem(
            id = "tv-breakingbad",
            title = "Breaking Bad",
            category = MediaType.TV_SHOW,
            releaseYear = "2008",
            creator = "Vince Gilligan",
            genres = "Crime, Drama, Thriller",
            synopsis = "A chemistry teacher diagnosed with inoperable lung cancer turns to manufacturing and selling methamphetamine with a former student in order to secure his family's financial future.",
            totalProgress = 62, // episodes
            thumbnailUrl = "https://images.unsplash.com/photo-1509198397868-475647b2a1e5?w=500&auto=format&fit=crop",
            backdropUrl = "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=1000&auto=format&fit=crop",
            defaultRating = 5.0f
        ),
        SearchResultItem(
            id = "tv-severance",
            title = "Severance",
            category = MediaType.TV_SHOW,
            releaseYear = "2022",
            creator = "Dan Erickson",
            genres = "Sci-Fi, Mystery, Thriller",
            synopsis = "Mark leads a team of office workers whose memories have been surgically divided between their work and personal lives.",
            totalProgress = 19,
            thumbnailUrl = "https://images.unsplash.com/photo-1486406146926-c627a92ad1ab?w=500&auto=format&fit=crop",
            backdropUrl = "https://images.unsplash.com/photo-1497215728101-856f4ea42174?w=1000&auto=format&fit=crop",
            defaultRating = 4.8f
        ),

        // --- GAMES ---
        SearchResultItem(
            id = "game-eldenring",
            title = "Elden Ring",
            category = MediaType.GAME,
            releaseYear = "2022",
            creator = "FromSoftware / Hidetaka Miyazaki",
            genres = "Action RPG, Open World, Dark Fantasy",
            synopsis = "Rise, Tarnished, and be guided by grace to brandish the power of the Elden Ring and become an Elden Lord in the Lands Between.",
            totalProgress = 100, // estimated hours
            thumbnailUrl = "https://images.unsplash.com/photo-1542751371-adc38448a05e?w=500&auto=format&fit=crop",
            backdropUrl = "https://images.unsplash.com/photo-1511512578047-dfb367046420?w=1000&auto=format&fit=crop",
            defaultRating = 4.9f
        ),
        SearchResultItem(
            id = "game-zeldatotk",
            title = "The Legend of Zelda: Tears of the Kingdom",
            category = MediaType.GAME,
            releaseYear = "2023",
            creator = "Nintendo EPD",
            genres = "Action-Adventure, Open World",
            synopsis = "In this sequel to Breath of the Wild, Link explores the vast land and skies of Hyrule to defeat an ancient evil threat.",
            totalProgress = 120, // hours
            thumbnailUrl = "https://images.unsplash.com/photo-1607604276583-eef5d076aa5f?w=500&auto=format&fit=crop",
            backdropUrl = "https://images.unsplash.com/photo-1579373903781-fd5c0c30c4cd?w=1000&auto=format&fit=crop",
            defaultRating = 4.9f
        ),
        SearchResultItem(
            id = "game-cyberpunk",
            title = "Cyberpunk 2077: Phantom Liberty",
            category = MediaType.GAME,
            releaseYear = "2023",
            creator = "CD Projekt Red",
            genres = "Action RPG, Cyberpunk, Open World",
            synopsis = "Phantom Liberty is a spy-thriller expansion for Cyberpunk 2077. Return as cyber-enhanced mercenary V and embark on a high-stakes mission of espionage.",
            totalProgress = 60,
            thumbnailUrl = "https://images.unsplash.com/photo-1578632767115-351597cf2477?w=500&auto=format&fit=crop",
            backdropUrl = "https://images.unsplash.com/photo-1563089145-599997674d42?w=1000&auto=format&fit=crop",
            defaultRating = 4.7f
        ),

        // --- BOOKS ---
        SearchResultItem(
            id = "book-hailmary",
            title = "Project Hail Mary",
            category = MediaType.BOOK,
            releaseYear = "2021",
            creator = "Andy Weir",
            genres = "Sci-Fi, Hard Sci-Fi, Adventure",
            synopsis = "Ryland Grace is the sole survivor on a desperate, last-chance mission to save humanity from extinction-and he has no memory of who he is.",
            totalProgress = 496, // pages
            thumbnailUrl = "https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?w=500&auto=format&fit=crop",
            backdropUrl = "https://images.unsplash.com/photo-1451187580459-43490279c0fa?w=1000&auto=format&fit=crop",
            defaultRating = 4.8f
        ),
        SearchResultItem(
            id = "book-dune",
            title = "Dune",
            category = MediaType.BOOK,
            releaseYear = "1965",
            creator = "Frank Herbert",
            genres = "Sci-Fi, Epic, Politics",
            synopsis = "Set on the desert planet Arrakis, Dune is the story of Paul Atreides, heir to a noble family in a complex interplanetary feudal empire.",
            totalProgress = 688,
            thumbnailUrl = "https://images.unsplash.com/photo-1512820790803-83ca734da794?w=500&auto=format&fit=crop",
            backdropUrl = "https://images.unsplash.com/photo-1509198397868-475647b2a1e5?w=1000&auto=format&fit=crop",
            defaultRating = 4.9f
        ),
        SearchResultItem(
            id = "book-threebody",
            title = "The Three-Body Problem",
            category = MediaType.BOOK,
            releaseYear = "2008",
            creator = "Cixin Liu",
            genres = "Sci-Fi, Hard Sci-Fi, Alien Contact",
            synopsis = "Set against the backdrop of China's Cultural Revolution, a secret military project sends signals into space to establish contact with aliens.",
            totalProgress = 400,
            thumbnailUrl = "https://images.unsplash.com/photo-1532012197267-da84d127e765?w=500&auto=format&fit=crop",
            backdropUrl = "https://images.unsplash.com/photo-1506703719100-a0f3a48c0f86?w=1000&auto=format&fit=crop",
            defaultRating = 4.6f
        ),

        // --- COMICS ---
        SearchResultItem(
            id = "comic-watchmen",
            title = "Watchmen",
            category = MediaType.COMIC,
            releaseYear = "1987",
            creator = "Alan Moore / Dave Gibbons",
            genres = "Superhero, Dystopian, Mystery",
            synopsis = "In an alternate 1985 America where costumed superheroes are part of the fabric of everyday society, the murder of a former teammate pulls a retired vigilante into a conspiracy.",
            totalProgress = 12, // issues
            thumbnailUrl = "https://images.unsplash.com/photo-1607604276583-eef5d076aa5f?w=500&auto=format&fit=crop",
            backdropUrl = "https://images.unsplash.com/photo-1534447677768-be436bb09401?w=1000&auto=format&fit=crop",
            defaultRating = 5.0f
        ),
        SearchResultItem(
            id = "comic-saga",
            title = "Saga",
            category = MediaType.COMIC,
            releaseYear = "2012",
            creator = "Brian K. Vaughan / Fiona Staples",
            genres = "Space Opera, Fantasy, Romance",
            synopsis = "Saga is an epic space opera/fantasy comic book series following two lovers from extraterrestrial races fleeing authorities during galactic war.",
            totalProgress = 66, // issues
            thumbnailUrl = "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=500&auto=format&fit=crop",
            backdropUrl = "https://images.unsplash.com/photo-1550745165-9bc0b252726f?w=1000&auto=format&fit=crop",
            defaultRating = 4.8f
        ),

        // --- MANGA ---
        SearchResultItem(
            id = "manga-berserk",
            title = "Berserk",
            category = MediaType.MANGA,
            releaseYear = "1989",
            creator = "Kentaro Miura",
            genres = "Dark Fantasy, Action, Drama",
            synopsis = "Guts, a lone mercenary known as the Black Swordsman, seeks revenge against his former commander Griffith in a ruthless medieval world.",
            totalProgress = 373, // chapters
            thumbnailUrl = "https://images.unsplash.com/photo-1578632767115-351597cf2477?w=500&auto=format&fit=crop",
            backdropUrl = "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=1000&auto=format&fit=crop",
            defaultRating = 5.0f
        ),
        SearchResultItem(
            id = "manga-onepiece",
            title = "One Piece",
            category = MediaType.MANGA,
            releaseYear = "1997",
            creator = "Eiichiro Oda",
            genres = "Adventure, Fantasy, Comedy",
            synopsis = "Monkey D. Luffy sets sail with his pirate crew across the Grand Line to find the legendary treasure known as One Piece and become Pirate King.",
            totalProgress = 1110, // chapters
            thumbnailUrl = "https://images.unsplash.com/photo-1563089145-599997674d42?w=500&auto=format&fit=crop",
            backdropUrl = "https://images.unsplash.com/photo-1579373903781-fd5c0c30c4cd?w=1000&auto=format&fit=crop",
            defaultRating = 4.9f
        ),
        SearchResultItem(
            id = "manga-chainsawman",
            title = "Chainsaw Man",
            category = MediaType.MANGA,
            releaseYear = "2018",
            creator = "Tatsuki Fujimoto",
            genres = "Action, Horror, Dark Fantasy",
            synopsis = "Denji is a young man who makes a contract with Pochita, the Chainsaw Devil, fusing with him to become Chainsaw Man.",
            totalProgress = 170, // chapters
            thumbnailUrl = "https://images.unsplash.com/photo-1607604276583-eef5d076aa5f?w=500&auto=format&fit=crop",
            backdropUrl = "https://images.unsplash.com/photo-1542751371-adc38448a05e?w=1000&auto=format&fit=crop",
            defaultRating = 4.8f
        ),

        // --- ANIME ---
        SearchResultItem(
            id = "ani-fmab",
            title = "Fullmetal Alchemist: Brotherhood",
            category = MediaType.ANIME,
            releaseYear = "2009",
            creator = "Bones / Hiromu Arakawa",
            genres = "Action, Adventure, Fantasy",
            synopsis = "Two brothers search for a Philosopher's Stone after an attempt to revive their deceased mother goes awry and leaves them in damaged physical forms.",
            totalProgress = 64, // episodes
            thumbnailUrl = "https://images.unsplash.com/photo-1578632767115-351597cf2477?w=500&auto=format&fit=crop",
            backdropUrl = "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=1000&auto=format&fit=crop",
            defaultRating = 5.0f
        ),
        SearchResultItem(
            id = "ani-frieren",
            title = "Frieren: Beyond Journey's End",
            category = MediaType.ANIME,
            releaseYear = "2023",
            creator = "Madhouse / Kanehito Yamada",
            genres = "Fantasy, Slice of Life, Adventure",
            synopsis = "Elf mage Frieren begins a new journey decades after defeating the Demon King, coming to appreciate the brevity and value of human life.",
            totalProgress = 28, // episodes
            thumbnailUrl = "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=500&auto=format&fit=crop",
            backdropUrl = "https://images.unsplash.com/photo-1506703719100-a0f3a48c0f86?w=1000&auto=format&fit=crop",
            defaultRating = 4.9f
        ),
        SearchResultItem(
            id = "ani-jjk",
            title = "Jujutsu Kaisen",
            category = MediaType.ANIME,
            releaseYear = "2020",
            creator = "MAPPA / Gege Akutami",
            genres = "Action, Supernatural, Fantasy",
            synopsis = "Yuji Itadori, a high school student with extraordinary physical strength, swallows a cursed finger to save a friend and becomes host to Sukuna, King of Curses.",
            totalProgress = 47, // episodes
            thumbnailUrl = "https://images.unsplash.com/photo-1563089145-599997674d42?w=500&auto=format&fit=crop",
            backdropUrl = "https://images.unsplash.com/photo-1550745165-9bc0b252726f?w=1000&auto=format&fit=crop",
            defaultRating = 4.8f
        )
    )

    suspend fun search(query: String, filterCategory: MediaType? = null): List<SearchResultItem> = withContext(Dispatchers.IO) {
        val trimmed = query.trim().lowercase()
        val filtered = catalog.filter { item ->
            val matchesCategory = filterCategory == null || item.category == filterCategory
            val matchesQuery = trimmed.isEmpty() ||
                    item.title.lowercase().contains(trimmed) ||
                    (item.creator?.lowercase()?.contains(trimmed) == true) ||
                    (item.genres?.lowercase()?.contains(trimmed) == true)
            matchesCategory && matchesQuery
        }

        if (filtered.isNotEmpty()) {
            return@withContext filtered
        }

        // If no match in catalog and query is not blank, generate a smart search candidate so user can add anything!
        if (trimmed.isNotEmpty()) {
            val generatedCategory = filterCategory ?: MediaType.MOVIE
            return@withContext listOf(
                SearchResultItem(
                    id = "custom-${UUID.randomUUID().toString().take(8)}",
                    title = query.replaceFirstChar { it.uppercase() },
                    category = generatedCategory,
                    releaseYear = "2026",
                    creator = "Custom Entry",
                    genres = "General",
                    synopsis = "User-created tracker entry for $query.",
                    totalProgress = when (generatedCategory) {
                        MediaType.MOVIE -> 120
                        MediaType.TV_SHOW -> 12
                        MediaType.GAME -> 40
                        MediaType.BOOK -> 350
                        MediaType.COMIC -> 6
                        MediaType.MANGA -> 50
                        MediaType.ANIME -> 24
                    },
                    thumbnailUrl = "https://images.unsplash.com/photo-1534447677768-be436bb09401?w=500&auto=format&fit=crop",
                    backdropUrl = "https://images.unsplash.com/photo-1509198397868-475647b2a1e5?w=1000&auto=format&fit=crop",
                    defaultRating = 4.0f
                )
            )
        }

        return@withContext catalog.filter { item -> filterCategory == null || item.category == filterCategory }
    }

    fun getPopularRecommendations(): List<SearchResultItem> {
        return catalog.shuffled().take(6)
    }
}

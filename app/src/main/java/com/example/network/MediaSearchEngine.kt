package com.example.network

import kotlinx.coroutines.async
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.awaitAll
import com.example.data.MediaType
import com.example.data.SearchResultItem
import com.example.data.TvSeason
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.UUID

class MediaSearchEngine {

    // Primary TMDb API keys for high-reliability Movie & TV search
    private val tmdbApiKeys = listOf(
        "15d2dde12714272b31f0a402262e0717",
        "f8e5a35071192e4132049b165213b3c3",
        "38a7330554157d620cd212354c46f499",
        "c2007886a01ddf4e7c08796850d5360f",
        "2251ee2b4506eb365fb93060bf3d8396"
    )

    // Primary OMDb API keys for Movie & Cinema search
    private val omdbApiKeys = listOf(
        "trilogy",
        "b78e24e1",
        "5e68340d",
        "2d34e6d7"
    )

    // Primary ComicVine API keys for Comic search
    private val comicVineApiKeys = listOfNotNull(
        com.example.BuildConfig.COMICVINE_API_KEY.takeIf { it.isNotBlank() }
    )

    // IGDB / Twitch API Credentials (optional Twitch Client ID & Secret for custom IGDB access)
    private var igdbClientId: String? = null
    private var igdbClientSecret: String? = null
    private var igdbAccessToken: String? = null
    private var igdbTokenExpiryTime: Long = 0L

    // Rich curated catalog for instant search matches
    private val catalog: List<SearchResultItem> = listOf(
        // MOVIES
        SearchResultItem(
            id = "mov-dune2",
            title = "Dune: Part Two",
            category = MediaType.MOVIE,
            releaseYear = "2024",
            creator = "Denis Villeneuve",
            genres = "Sci-Fi, Adventure, Drama",
            synopsis = "Paul Atreides unites with Chani and the Fremen while seeking revenge against the conspirators who destroyed his family.",
            totalProgress = 0,
            thumbnailUrl = "https://image.tmdb.org/t/p/w500/1pdfLPoA6S3Mft1M9KIm332f1y7.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w780/xOMo8A8M2P3P0L9B1uG3l33.jpg",
            defaultRating = 4.8f
        ),
        SearchResultItem(
            id = "mov-inception",
            title = "Inception",
            category = MediaType.MOVIE,
            releaseYear = "2010",
            creator = "Christopher Nolan",
            genres = "Sci-Fi, Action, Heist",
            synopsis = "A thief who steals corporate secrets through dream-sharing technology is given the inverse task of planting an idea into the mind of a C.E.O.",
            totalProgress = 0,
            thumbnailUrl = "https://image.tmdb.org/t/p/w500/oYuLE1311oA8L329381.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w780/s3T131923.jpg",
            defaultRating = 4.9f
        ),
        SearchResultItem(
            id = "mov-interstellar",
            title = "Interstellar",
            category = MediaType.MOVIE,
            releaseYear = "2014",
            creator = "Christopher Nolan",
            genres = "Sci-Fi, Drama, Mystery",
            synopsis = "When Earth becomes uninhabitable, Joseph Cooper leads an interstellar space mission through a wormhole to find a new home for humanity.",
            totalProgress = 0,
            thumbnailUrl = "https://image.tmdb.org/t/p/w500/gEU2QniE6E77NI6lCU6MxlNBvIx.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w780/x2LSRK2Cm7M3uzm2i123.jpg",
            defaultRating = 4.9f
        ),
        SearchResultItem(
            id = "mov-batman",
            title = "The Dark Knight",
            category = MediaType.MOVIE,
            releaseYear = "2008",
            creator = "Christopher Nolan",
            genres = "Action, Crime, Drama",
            synopsis = "When the menace known as the Joker wreaks havoc and chaos on the people of Gotham, Batman must accept one of the greatest psychological tests.",
            totalProgress = 0,
            thumbnailUrl = "https://image.tmdb.org/t/p/w500/qJ2tW6WMUDA9M1A139.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w780/nMK283912.jpg",
            defaultRating = 5.0f
        ),

        // TV SHOWS
        SearchResultItem(
            id = "tv-arcane",
            title = "Arcane",
            category = MediaType.TV_SHOW,
            releaseYear = "2021",
            creator = "Fortiche / Riot Games",
            genres = "Animation, Action, Sci-Fi",
            synopsis = "Set in utopian Piltover and underground Zaun, the story follows the origins of Vi and Jinx.",
            totalProgress = 18,
            thumbnailUrl = "https://image.tmdb.org/t/p/w500/fqld228419.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w780/3819238.jpg",
            defaultRating = 4.9f,
            seasonsData = "[{\"seasonNumber\":1,\"name\":\"Season 1\",\"episodeCount\":9,\"airYear\":\"2021\"},{\"seasonNumber\":2,\"name\":\"Season 2\",\"episodeCount\":9,\"airYear\":\"2024\"}]"
        ),
        SearchResultItem(
            id = "tv-breakingbad",
            title = "Breaking Bad",
            category = MediaType.TV_SHOW,
            releaseYear = "2008",
            creator = "Vince Gilligan",
            genres = "Crime, Drama, Thriller",
            synopsis = "A chemistry teacher diagnosed with inoperable lung cancer turns to manufacturing and selling methamphetamine with a former student.",
            totalProgress = 62,
            thumbnailUrl = "https://image.tmdb.org/t/p/w500/ztkUQ810.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w780/ztkUQ810.jpg",
            defaultRating = 5.0f,
            seasonsData = "[{\"seasonNumber\":1,\"name\":\"Season 1\",\"episodeCount\":7,\"airYear\":\"2008\"},{\"seasonNumber\":2,\"name\":\"Season 2\",\"episodeCount\":13,\"airYear\":\"2009\"},{\"seasonNumber\":3,\"name\":\"Season 3\",\"episodeCount\":13,\"airYear\":\"2010\"},{\"seasonNumber\":4,\"name\":\"Season 4\",\"episodeCount\":13,\"airYear\":\"2011\"},{\"seasonNumber\":5,\"name\":\"Season 5\",\"episodeCount\":16,\"airYear\":\"2012\"}]"
        ),
        SearchResultItem(
            id = "tv-strangerthings",
            title = "Stranger Things",
            category = MediaType.TV_SHOW,
            releaseYear = "2016",
            creator = "The Duffer Brothers",
            genres = "Sci-Fi, Horror, Drama",
            synopsis = "When a young boy vanishes, a small town uncovers a mystery involving secret experiments, terrifying supernatural forces and one strange little girl.",
            totalProgress = 34,
            thumbnailUrl = "https://image.tmdb.org/t/p/w500/49WJfeN0moxb9IPfGn8AIqMGskD.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w780/56v2KjBlU4XaOv9rVYEQypROD7P.jpg",
            defaultRating = 4.8f,
            seasonsData = "[{\"seasonNumber\":1,\"name\":\"Season 1\",\"episodeCount\":8,\"airYear\":\"2016\"},{\"seasonNumber\":2,\"name\":\"Season 2\",\"episodeCount\":9,\"airYear\":\"2017\"},{\"seasonNumber\":3,\"name\":\"Season 3\",\"episodeCount\":8,\"airYear\":\"2019\"},{\"seasonNumber\":4,\"name\":\"Season 4\",\"episodeCount\":9,\"airYear\":\"2022\"}]"
        ),
        SearchResultItem(
            id = "tv-shogun",
            title = "Shōgun",
            category = MediaType.TV_SHOW,
            releaseYear = "2024",
            creator = "Rachel Kondo & Justin Marks",
            genres = "Historical Drama, Adventure",
            synopsis = "In Japan in the year 1600, Lord Yoshii Toranaga is fighting for his life as his enemies on the Council of Regents unite against him.",
            totalProgress = 10,
            thumbnailUrl = "https://image.tmdb.org/t/p/w500/7O4iVfOMQmdCSPxOwl6filAC9Pr.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w780/5zMw5Y2e5e7qP9c2F5M3A3d0W0.jpg",
            defaultRating = 4.9f,
            seasonsData = "[{\"seasonNumber\":1,\"name\":\"Season 1\",\"episodeCount\":10,\"airYear\":\"2024\"}]"
        ),
        SearchResultItem(
            id = "tv-bettercallsaul",
            title = "Better Call Saul",
            category = MediaType.TV_SHOW,
            releaseYear = "2015",
            creator = "Vince Gilligan, Peter Gould",
            genres = "Crime, Drama, Legal",
            synopsis = "The trials and tribulations of criminal lawyer Jimmy McGill in the years leading up to his fateful run-in with Walter White and Jesse Pinkman.",
            totalProgress = 63,
            thumbnailUrl = "https://image.tmdb.org/t/p/w500/fC2HDm5t0kHsfNxPkUQIZyhDXv5.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w780/hPea3Qy5Gd6z4GIRMMCnScpm4mg.jpg",
            defaultRating = 4.9f,
            seasonsData = "[{\"seasonNumber\":1,\"name\":\"Season 1\",\"episodeCount\":10,\"airYear\":\"2015\"},{\"seasonNumber\":2,\"name\":\"Season 2\",\"episodeCount\":10,\"airYear\":\"2016\"},{\"seasonNumber\":3,\"name\":\"Season 3\",\"episodeCount\":10,\"airYear\":\"2017\"},{\"seasonNumber\":4,\"name\":\"Season 4\",\"episodeCount\":10,\"airYear\":\"2018\"},{\"seasonNumber\":5,\"name\":\"Season 5\",\"episodeCount\":10,\"airYear\":\"2020\"},{\"seasonNumber\":6,\"name\":\"Season 6\",\"episodeCount\":13,\"airYear\":\"2022\"}]"
        ),
        SearchResultItem(
            id = "tv-peakyblinders",
            title = "Peaky Blinders",
            category = MediaType.TV_SHOW,
            releaseYear = "2013",
            creator = "Steven Knight",
            genres = "Crime, Drama, History",
            synopsis = "A gangster family epic set in 1900s England, centering on a gang who sew razor blades in the peaks of their caps, and their fierce boss Tommy Shelby.",
            totalProgress = 36,
            thumbnailUrl = "https://image.tmdb.org/t/p/w500/vUUqzWa2LnHIVqkaKV9hkRpukUb.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w780/75HgkcrHk719sS33n4tS23q123.jpg",
            defaultRating = 4.8f,
            seasonsData = "[{\"seasonNumber\":1,\"name\":\"Season 1\",\"episodeCount\":6,\"airYear\":\"2013\"},{\"seasonNumber\":2,\"name\":\"Season 2\",\"episodeCount\":6,\"airYear\":\"2014\"},{\"seasonNumber\":3,\"name\":\"Season 3\",\"episodeCount\":6,\"airYear\":\"2016\"},{\"seasonNumber\":4,\"name\":\"Season 4\",\"episodeCount\":6,\"airYear\":\"2017\"},{\"seasonNumber\":5,\"name\":\"Season 5\",\"episodeCount\":6,\"airYear\":\"2019\"},{\"seasonNumber\":6,\"name\":\"Season 6\",\"episodeCount\":6,\"airYear\":\"2022\"}]"
        ),
        SearchResultItem(
            id = "tv-sopranos",
            title = "The Sopranos",
            category = MediaType.TV_SHOW,
            releaseYear = "1999",
            creator = "David Chase",
            genres = "Crime, Drama",
            synopsis = "New Jersey mob boss Tony Soprano deals with personal and professional issues in his home and business life that's affecting his mental state.",
            totalProgress = 86,
            thumbnailUrl = "https://image.tmdb.org/t/p/w500/6nTjP3x0XfS6qR3D3u9n4xL7kY.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w780/6nTjP3x0XfS6qR3D3u9n4xL7kY.jpg",
            defaultRating = 5.0f,
            seasonsData = "[{\"seasonNumber\":1,\"name\":\"Season 1\",\"episodeCount\":13,\"airYear\":\"1999\"},{\"seasonNumber\":2,\"name\":\"Season 2\",\"episodeCount\":13,\"airYear\":\"2000\"},{\"seasonNumber\":3,\"name\":\"Season 3\",\"episodeCount\":13,\"airYear\":\"2001\"},{\"seasonNumber\":4,\"name\":\"Season 4\",\"episodeCount\":13,\"airYear\":\"2002\"},{\"seasonNumber\":5,\"name\":\"Season 5\",\"episodeCount\":13,\"airYear\":\"2004\"},{\"seasonNumber\":6,\"name\":\"Season 6\",\"episodeCount\":21,\"airYear\":\"2006\"}]"
        ),
        SearchResultItem(
            id = "tv-gameofthrones",
            title = "Game of Thrones",
            category = MediaType.TV_SHOW,
            releaseYear = "2011",
            creator = "David Benioff, D.B. Weiss",
            genres = "Fantasy, Drama, Action",
            synopsis = "Nine noble families fight for control over the lands of Westeros, while an ancient enemy returns after being dormant for millennia.",
            totalProgress = 73,
            thumbnailUrl = "https://image.tmdb.org/t/p/w500/1XS1oqL89opfnbLl8WnZY1O1u0c.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w780/suopoADq0k8YZr4dQXLi6q0xIOa.jpg",
            defaultRating = 4.8f,
            seasonsData = "[{\"seasonNumber\":1,\"name\":\"Season 1\",\"episodeCount\":10,\"airYear\":\"2011\"},{\"seasonNumber\":2,\"name\":\"Season 2\",\"episodeCount\":10,\"airYear\":\"2012\"},{\"seasonNumber\":3,\"name\":\"Season 3\",\"episodeCount\":10,\"airYear\":\"2013\"},{\"seasonNumber\":4,\"name\":\"Season 4\",\"episodeCount\":10,\"airYear\":\"2014\"},{\"seasonNumber\":5,\"name\":\"Season 5\",\"episodeCount\":10,\"airYear\":\"2015\"},{\"seasonNumber\":6,\"name\":\"Season 6\",\"episodeCount\":10,\"airYear\":\"2016\"},{\"seasonNumber\":7,\"name\":\"Season 7\",\"episodeCount\":7,\"airYear\":\"2017\"},{\"seasonNumber\":8,\"name\":\"Season 8\",\"episodeCount\":6,\"airYear\":\"2019\"}]"
        ),

        // GAMES
        SearchResultItem(
            id = "game-bloodborne",
            title = "Bloodborne",
            category = MediaType.GAME,
            releaseYear = "2015",
            creator = "FromSoftware",
            genres = "Action RPG, Dark Fantasy, Soulslike",
            synopsis = "A hunter awakens in the decrepit, gothic city of Yharnam, plagued by an endemic illness that transforms inhabitants into horrifying beasts. Navigate the nightmare to find the paleblood.",
            totalProgress = 40,
            thumbnailUrl = "https://upload.wikimedia.org/wikipedia/en/6/68/Bloodborne_Cover_Wallpaper.jpg",
            backdropUrl = "https://upload.wikimedia.org/wikipedia/en/6/68/Bloodborne_Cover_Wallpaper.jpg",
            defaultRating = 5.0f
        ),
        SearchResultItem(
            id = "game-eldenring",
            title = "Elden Ring",
            category = MediaType.GAME,
            releaseYear = "2022",
            creator = "FromSoftware",
            genres = "Action RPG, Fantasy",
            synopsis = "Brandish the power of the Elden Ring and become an Elden Lord in the Lands Between.",
            totalProgress = 40,
            thumbnailUrl = "https://cdn.cloudflare.steamstatic.com/steam/apps/1245620/header.jpg",
            backdropUrl = "https://cdn.cloudflare.steamstatic.com/steam/apps/1245620/header.jpg",
            defaultRating = 4.9f
        ),
        SearchResultItem(
            id = "game-zelda-totk",
            title = "The Legend of Zelda: Tears of the Kingdom",
            category = MediaType.GAME,
            releaseYear = "2023",
            creator = "Nintendo",
            genres = "Action-Adventure, Open World",
            synopsis = "Link embarks on an epic journey across the land and skies of Hyrule to discover the origins of the mysterious gloom and rescue Princess Zelda.",
            totalProgress = 60,
            thumbnailUrl = "https://upload.wikimedia.org/wikipedia/en/f/fb/The_Legend_of_Zelda_Tears_of_the_Kingdom_cover.jpg",
            backdropUrl = "https://upload.wikimedia.org/wikipedia/en/f/fb/The_Legend_of_Zelda_Tears_of_the_Kingdom_cover.jpg",
            defaultRating = 4.9f
        ),
        SearchResultItem(
            id = "game-gow-ragnarok",
            title = "God of War Ragnarök",
            category = MediaType.GAME,
            releaseYear = "2022",
            creator = "Santa Monica Studio",
            genres = "Action-Adventure, Hack and Slash, Mythological",
            synopsis = "Kratos and Atreus must journey to each of the Nine Realms in search of answers as Asgardian forces prepare for a prophesied battle that will end the world.",
            totalProgress = 45,
            thumbnailUrl = "https://upload.wikimedia.org/wikipedia/en/e/ee/God_of_War_Ragnar%C3%B6k_cover.jpg",
            backdropUrl = "https://upload.wikimedia.org/wikipedia/en/e/ee/God_of_War_Ragnar%C3%B6k_cover.jpg",
            defaultRating = 4.9f
        ),
        SearchResultItem(
            id = "game-cyberpunk",
            title = "Cyberpunk 2077",
            category = MediaType.GAME,
            releaseYear = "2020",
            creator = "CD PROJEKT RED",
            genres = "RPG, Open World, Sci-Fi",
            synopsis = "Cyberpunk 2077 is an open-world, action-adventure story set in Night City.",
            totalProgress = 50,
            thumbnailUrl = "https://cdn.cloudflare.steamstatic.com/steam/apps/1091500/header.jpg",
            backdropUrl = "https://cdn.cloudflare.steamstatic.com/steam/apps/1091500/header.jpg",
            defaultRating = 4.8f
        ),

        // BOOKS
        SearchResultItem(
            id = "book-hailmary",
            title = "Project Hail Mary",
            category = MediaType.BOOK,
            releaseYear = "2021",
            creator = "Andy Weir",
            genres = "Sci-Fi, Hard Sci-Fi",
            synopsis = "Ryland Grace is the sole survivor on a desperate, last-chance mission to save humanity from extinction.",
            totalProgress = 496,
            thumbnailUrl = "https://covers.openlibrary.org/b/isbn/9780593135204-L.jpg",
            backdropUrl = "https://covers.openlibrary.org/b/isbn/9780593135204-L.jpg",
            defaultRating = 4.8f
        ),
        SearchResultItem(
            id = "book-dune",
            title = "Dune",
            category = MediaType.BOOK,
            releaseYear = "1965",
            creator = "Frank Herbert",
            genres = "Sci-Fi, Masterpiece",
            synopsis = "Set on the desert planet Arrakis, Dune is the story of the boy Paul Atreides, heir to a noble family tasking with ruling an inhospitable world.",
            totalProgress = 688,
            thumbnailUrl = "https://covers.openlibrary.org/b/isbn/9780441172719-L.jpg",
            backdropUrl = "https://covers.openlibrary.org/b/isbn/9780441172719-L.jpg",
            defaultRating = 4.9f
        ),

        // COMICS
        SearchResultItem(
            id = "comic-watchmen",
            title = "Watchmen",
            category = MediaType.COMIC,
            releaseYear = "1986",
            creator = "Alan Moore, Dave Gibbons",
            genres = "Graphic Novel, Superhero, Mystery",
            synopsis = "In an alternate 1985 America, costumed superheroes are part of the fabric of everyday society.",
            totalProgress = 12,
            thumbnailUrl = "https://covers.openlibrary.org/b/isbn/9781401238964-L.jpg",
            backdropUrl = "https://covers.openlibrary.org/b/isbn/9781401238964-L.jpg",
            defaultRating = 5.0f
        ),

        // MANGA
        SearchResultItem(
            id = "manga-berserk",
            title = "Berserk",
            category = MediaType.MANGA,
            releaseYear = "1989",
            creator = "Kentaro Miura",
            genres = "Dark Fantasy, Action",
            synopsis = "Guts, a lone mercenary known as the Black Swordsman, seeks revenge against Griffith.",
            totalProgress = 373,
            thumbnailUrl = null,
            backdropUrl = null,
            defaultRating = 5.0f
        ),

        // ANIME
        SearchResultItem(
            id = "ani-fmab",
            title = "Fullmetal Alchemist: Brotherhood",
            category = MediaType.ANIME,
            releaseYear = "2009",
            creator = "Bones / Hiromu Arakawa",
            genres = "Action, Adventure, Fantasy",
            synopsis = "Two brothers search for a Philosopher's Stone after a failed alchemy attempt.",
            totalProgress = 64,
            thumbnailUrl = "https://image.tmdb.org/t/p/w500/5ZFUEOULaVml7p19UP7Dkh6Y9Mz.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w780/1AtqnfgqMv2r6t0k0K165uV7dI3.jpg",
            defaultRating = 5.0f,
            seasonsData = "[{\"seasonNumber\":1,\"name\":\"Season 1\",\"episodeCount\":14,\"airYear\":\"2009\"},{\"seasonNumber\":2,\"name\":\"Season 2\",\"episodeCount\":12,\"airYear\":\"2009\"},{\"seasonNumber\":3,\"name\":\"Season 3\",\"episodeCount\":13,\"airYear\":\"2009\"},{\"seasonNumber\":4,\"name\":\"Season 4\",\"episodeCount\":11,\"airYear\":\"2010\"},{\"seasonNumber\":5,\"name\":\"Season 5\",\"episodeCount\":14,\"airYear\":\"2010\"}]"
        ),
        SearchResultItem(
            id = "ani-aot",
            title = "Attack on Titan",
            category = MediaType.ANIME,
            releaseYear = "2013",
            creator = "Wit Studio / MAPPA",
            genres = "Action, Dark Fantasy, Mystery",
            synopsis = "After his hometown is destroyed and his mother is killed, young Eren Jaeger vows to cleanse the earth of the giant humanoid Titans.",
            totalProgress = 87,
            thumbnailUrl = "https://image.tmdb.org/t/p/w500/hTP1DtLGFamjfu8WqjnuQdP1n4i.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w780/iIhQ0zMeql1T9zWk5n4hG3G4M3m.jpg",
            defaultRating = 5.0f,
            seasonsData = "[{\"seasonNumber\":1,\"name\":\"Season 1\",\"episodeCount\":25,\"airYear\":\"2013\"},{\"seasonNumber\":2,\"name\":\"Season 2\",\"episodeCount\":12,\"airYear\":\"2017\"},{\"seasonNumber\":3,\"name\":\"Season 3\",\"episodeCount\":22,\"airYear\":\"2018\"},{\"seasonNumber\":4,\"name\":\"The Final Season\",\"episodeCount\":28,\"airYear\":\"2020\"}]"
        ),
        SearchResultItem(
            id = "ani-demonslayer",
            title = "Demon Slayer: Kimetsu no Yaiba",
            category = MediaType.ANIME,
            releaseYear = "2019",
            creator = "ufotable / Koyoharu Gotouge",
            genres = "Action, Supernatural, Fantasy",
            synopsis = "A youth begins a quest to fight demons and turn his sister back into a human after his family is slaughtered.",
            totalProgress = 55,
            thumbnailUrl = "https://image.tmdb.org/t/p/w500/xUfRZu2mi8jH6SzQEJGP6tjBuYj.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w780/7RyHsO4yDXtBv1zUU3mTpHeQ0d5.jpg",
            defaultRating = 4.9f,
            seasonsData = "[{\"seasonNumber\":1,\"name\":\"Season 1 (Tanjiro Kamado, Unwavering Resolve)\",\"episodeCount\":26,\"airYear\":\"2019\"},{\"seasonNumber\":2,\"name\":\"Season 2 (Mugen Train & Entertainment District)\",\"episodeCount\":18,\"airYear\":\"2021\"},{\"seasonNumber\":3,\"name\":\"Season 3 (Swordsmith Village Arc)\",\"episodeCount\":11,\"airYear\":\"2023\"},{\"seasonNumber\":4,\"name\":\"Season 4 (Hashira Training Arc)\",\"episodeCount\":8,\"airYear\":\"2024\"}]"
        ),
        SearchResultItem(
            id = "ani-jjk",
            title = "Jujutsu Kaisen",
            category = MediaType.ANIME,
            releaseYear = "2020",
            creator = "MAPPA / Gege Akutami",
            genres = "Action, Supernatural, Fantasy",
            synopsis = "A boy swallows a cursed talisman - the finger of a demon - and becomes cursed himself, joining a secret school of Jujutsu sorcerers.",
            totalProgress = 47,
            thumbnailUrl = "https://image.tmdb.org/t/p/w500/hFWP5whq9G4n4YqK5o4H26mB2lT.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w780/jB2huP59q0aI1E74x716278.jpg",
            defaultRating = 4.9f,
            seasonsData = "[{\"seasonNumber\":1,\"name\":\"Season 1\",\"episodeCount\":24,\"airYear\":\"2020\"},{\"seasonNumber\":2,\"name\":\"Season 2 (Hidden Inventory & Shibuya)\",\"episodeCount\":23,\"airYear\":\"2023\"}]"
        ),
        SearchResultItem(
            id = "ani-deathnote",
            title = "Death Note",
            category = MediaType.ANIME,
            releaseYear = "2006",
            creator = "Madhouse / Tsugumi Ohba",
            genres = "Psychological, Mystery, Thriller",
            synopsis = "An intelligent high school student goes on a secret crusade to eliminate criminals from the world after discovering a notebook capable of killing anyone whose name is written into it.",
            totalProgress = 37,
            thumbnailUrl = "https://image.tmdb.org/t/p/w500/iigTJJskR1PcjjT09AcNe0qaoCl.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w780/7k31209378.jpg",
            defaultRating = 4.9f,
            seasonsData = "[{\"seasonNumber\":1,\"name\":\"Season 1\",\"episodeCount\":37,\"airYear\":\"2006\"}]"
        ),
        SearchResultItem(
            id = "ani-frieren",
            title = "Frieren: Beyond Journey's End",
            category = MediaType.ANIME,
            releaseYear = "2023",
            creator = "Madhouse / Kanehito Yamada",
            genres = "Fantasy, Adventure, Drama",
            synopsis = "An elf mage reflects on life and mortality as she embarks on a journey to the final resting place of souls following the defeat of the Demon King.",
            totalProgress = 28,
            thumbnailUrl = "https://image.tmdb.org/t/p/w500/dqZENchTd7lp5zht7BdlqM7RBhD.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w780/dqZENchTd7lp5zht7BdlqM7RBhD.jpg",
            defaultRating = 5.0f,
            seasonsData = "[{\"seasonNumber\":1,\"name\":\"Season 1\",\"episodeCount\":28,\"airYear\":\"2023\"}]"
        ),
        SearchResultItem(
            id = "ani-spyxfamily",
            title = "Spy x Family",
            category = MediaType.ANIME,
            releaseYear = "2022",
            creator = "WIT STUDIO & CloverWorks",
            genres = "Comedy, Action, Slice of Life",
            synopsis = "A spy on an undercover mission marries a telepathic orphan girl and a skilled assassin, with none of them knowing the others' secrets.",
            totalProgress = 37,
            thumbnailUrl = "https://image.tmdb.org/t/p/w500/3r4LYGFbgm95G6tq0kdnf4d5z.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w780/3r4LYGFbgm95G6tq0kdnf4d5z.jpg",
            defaultRating = 4.8f,
            seasonsData = "[{\"seasonNumber\":1,\"name\":\"Season 1\",\"episodeCount\":25,\"airYear\":\"2022\"},{\"seasonNumber\":2,\"name\":\"Season 2\",\"episodeCount\":12,\"airYear\":\"2023\"}]"
        ),

        // MUSIC ALBUMS
        SearchResultItem(
            id = "album-darkside",
            title = "The Dark Side of the Moon",
            category = MediaType.MUSIC,
            releaseYear = "1973",
            creator = "Pink Floyd",
            genres = "Progressive Rock, Psychedelic Rock",
            synopsis = "The eighth studio album by the English rock band Pink Floyd, exploring themes of conflict, greed, time, and mental illness.",
            totalProgress = 10,
            thumbnailUrl = "https://coverartarchive.org/release-group/a5f22f7f-0545-4235-8664-969d2d0f074a/front-500",
            backdropUrl = "https://coverartarchive.org/release-group/a5f22f7f-0545-4235-8664-969d2d0f074a/front-500",
            defaultRating = 5.0f,
            tracksData = com.example.data.AlbumTrack.toJsonArray(com.example.data.AlbumTrack.generateDefaultTracks(10, "The Dark Side of the Moon"))
        ),
        SearchResultItem(
            id = "album-abbeyroad",
            title = "Abbey Road",
            category = MediaType.MUSIC,
            releaseYear = "1969",
            creator = "The Beatles",
            genres = "Rock, Pop Rock",
            synopsis = "The eleventh studio album by the English rock band the Beatles, featuring legendary tracks like Come Together and Here Comes the Sun.",
            totalProgress = 17,
            thumbnailUrl = "https://coverartarchive.org/release-group/5fb5eb5e-56e6-3195-a2fe-fe813eb9ee8e/front-500",
            backdropUrl = "https://coverartarchive.org/release-group/5fb5eb5e-56e6-3195-a2fe-fe813eb9ee8e/front-500",
            defaultRating = 5.0f,
            tracksData = com.example.data.AlbumTrack.toJsonArray(com.example.data.AlbumTrack.generateDefaultTracks(17, "Abbey Road"))
        ),
        SearchResultItem(
            id = "album-thriller",
            title = "Thriller",
            category = MediaType.MUSIC,
            releaseYear = "1982",
            creator = "Michael Jackson",
            genres = "Pop, Post-Disco, Funk, Rock",
            synopsis = "The sixth studio album by Michael Jackson, becoming the best-selling album of all time worldwide.",
            totalProgress = 9,
            thumbnailUrl = "https://coverartarchive.org/release-group/f3f382dc-3904-3758-b6ff-aa7d4b4a11f2/front-500",
            backdropUrl = "https://coverartarchive.org/release-group/f3f382dc-3904-3758-b6ff-aa7d4b4a11f2/front-500",
            defaultRating = 5.0f,
            tracksData = com.example.data.AlbumTrack.toJsonArray(com.example.data.AlbumTrack.generateDefaultTracks(9, "Thriller"))
        ),
        SearchResultItem(
            id = "album-ram",
            title = "Random Access Memories",
            category = MediaType.MUSIC,
            releaseYear = "2013",
            creator = "Daft Punk",
            genres = "Electronic, Disco, Funk",
            synopsis = "The fourth and final studio album by the French electronic music duo Daft Punk, featuring Get Lucky.",
            totalProgress = 13,
            thumbnailUrl = "https://coverartarchive.org/release-group/8c7e0c45-ca68-45b0-8c29-450f3b499120/front-500",
            backdropUrl = "https://coverartarchive.org/release-group/8c7e0c45-ca68-45b0-8c29-450f3b499120/front-500",
            defaultRating = 4.9f,
            tracksData = com.example.data.AlbumTrack.toJsonArray(com.example.data.AlbumTrack.generateDefaultTracks(13, "Random Access Memories"))
        ),
        SearchResultItem(
            id = "album-1989",
            title = "1989 (Taylor's Version)",
            category = MediaType.MUSIC,
            releaseYear = "2023",
            creator = "Taylor Swift",
            genres = "Synth-Pop, Pop",
            synopsis = "The fourth re-recorded album by Taylor Swift, celebrating her definitive transition to pure pop.",
            totalProgress = 21,
            thumbnailUrl = "https://coverartarchive.org/release-group/79dc6e88-6617-48f1-bd1b-df0e3fdf3998/front-500",
            backdropUrl = "https://coverartarchive.org/release-group/79dc6e88-6617-48f1-bd1b-df0e3fdf3998/front-500",
            defaultRating = 4.9f
        ),
        SearchResultItem(
            id = "album-21",
            title = "21",
            category = MediaType.MUSIC,
            releaseYear = "2011",
            creator = "Adele",
            genres = "Soul, Pop, R&B",
            synopsis = "The second studio album by English singer-songwriter Adele, featuring Rolling in the Deep and Someone Like You.",
            totalProgress = 11,
            thumbnailUrl = "https://coverartarchive.org/release-group/f27118bf-bf94-3b60-aa2a-6058d4a3b7d1/front-500",
            backdropUrl = "https://coverartarchive.org/release-group/f27118bf-bf94-3b60-aa2a-6058d4a3b7d1/front-500",
            defaultRating = 4.9f
        ),
        SearchResultItem(
            id = "album-meteora",
            title = "Meteora",
            category = MediaType.MUSIC,
            releaseYear = "2003",
            creator = "Linkin Park",
            genres = "Alternative Metal, Nu Metal, Hard Rock",
            synopsis = "The second studio album by American rock band Linkin Park, featuring Numb, Somewhere I Belong, and Faint.",
            totalProgress = 13,
            thumbnailUrl = "https://is1-ssl.mzstatic.com/image/thumb/Music116/v4/bf/20/df/bf20dfbd-cb15-772d-efdc-352277cbbcf3/093624881117.jpg/600x600bb.jpg",
            backdropUrl = "https://is1-ssl.mzstatic.com/image/thumb/Music116/v4/bf/20/df/bf20dfbd-cb15-772d-efdc-352277cbbcf3/093624881117.jpg/600x600bb.jpg",
            defaultRating = 5.0f,
            tracksData = com.example.data.AlbumTrack.toJsonArray(com.example.data.AlbumTrack.generateDefaultTracks(13, "Meteora"))
        ),
        SearchResultItem(
            id = "album-hybridtheory",
            title = "Hybrid Theory",
            category = MediaType.MUSIC,
            releaseYear = "2000",
            creator = "Linkin Park",
            genres = "Nu Metal, Rap Rock, Alternative Rock",
            synopsis = "The debut studio album by Linkin Park, featuring In the End, Crawling, One Step Closer, and Papercut.",
            totalProgress = 12,
            thumbnailUrl = "https://is1-ssl.mzstatic.com/image/thumb/Music125/v4/93/78/34/937834a3-7d0d-e218-1c4b-32db8eaec55b/093624921608.jpg/600x600bb.jpg",
            backdropUrl = "https://is1-ssl.mzstatic.com/image/thumb/Music125/v4/93/78/34/937834a3-7d0d-e218-1c4b-32db8eaec55b/093624921608.jpg/600x600bb.jpg",
            defaultRating = 5.0f,
            tracksData = com.example.data.AlbumTrack.toJsonArray(com.example.data.AlbumTrack.generateDefaultTracks(12, "Hybrid Theory"))
        )
    )

        suspend fun search(query: String, filterCategory: MediaType? = null, musicOption: com.example.data.MusicSearchOption = com.example.data.MusicSearchOption.ALBUM): List<SearchResultItem> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            return@withContext emptyList()
        }

        val apiResults = mutableListOf<SearchResultItem>()
        val encoded = try { URLEncoder.encode(trimmed, "UTF-8") } catch (e: Exception) { trimmed }

        // Route API queries based on requested category to ensure high precision
        when (filterCategory) {
            MediaType.MOVIE -> {
                fetchTmdbMovies(encoded, apiResults)
                fetchOmdbMovies(encoded, apiResults)
                fetchItunesMedia(encoded, MediaType.MOVIE, apiResults)
                if (apiResults.isEmpty()) {
                    fetchWikipedia(encoded, MediaType.MOVIE, apiResults)
                }
            }
            MediaType.TV_SHOW -> {
                fetchTmdbTvShows(encoded, apiResults)
                fetchTVMazeShows(encoded, apiResults)
                fetchItunesMedia(encoded, MediaType.TV_SHOW, apiResults)
            }
            MediaType.GAME -> {
                fetchWikipediaGames(encoded, trimmed, apiResults)
                fetchSteamGames(encoded, apiResults)
                fetchIgdbGames(trimmed, apiResults)
                fetchCheapSharkGames(encoded, apiResults)
                fetchItunesMedia(encoded, MediaType.GAME, apiResults)
            }
            MediaType.BOOK -> {
                fetchGoogleBooks(encoded, isComicSearch = false, targetCategory = MediaType.BOOK, results = apiResults)
                fetchOpenLibraryBooks(encoded, apiResults)
            }
            MediaType.COMIC -> {
                fetchComicVineComics(encoded, apiResults)
                fetchGoogleBooksComics(encoded, apiResults)
                fetchOpenLibraryComics(encoded, apiResults)
                fetchItunesComics(encoded, apiResults)
            }
            MediaType.MANGA -> {
                fetchAniList(trimmed, "MANGA", apiResults)
                fetchKitsuManga(encoded, apiResults)
                fetchJikanManga(encoded, apiResults)
            }
            MediaType.ANIME -> {
                fetchAniList(trimmed, "ANIME", apiResults)
                fetchKitsuAnime(encoded, apiResults)
                fetchJikanAnime(encoded, apiResults)
            }
            MediaType.MUSIC -> {
                fetchItunesAlbums(encoded, trimmed, apiResults, musicOption)
                fetchDeezerAlbums(encoded, apiResults, musicOption)
                fetchMusicBrainzAlbums(encoded, trimmed, apiResults, musicOption)
            }
            null -> {
                // Multi-category search
                fetchTmdbMovies(encoded, apiResults)
                fetchOmdbMovies(encoded, apiResults)
                fetchTmdbTvShows(encoded, apiResults)
                fetchComicVineComics(encoded, apiResults)
                fetchWikipediaGames(encoded, trimmed, apiResults)
                fetchSteamGames(encoded, apiResults)
                fetchIgdbGames(trimmed, apiResults)
                fetchAniList(trimmed, "ANIME", apiResults)
                fetchAniList(trimmed, "MANGA", apiResults)
                fetchGoogleBooks(encoded, isComicSearch = false, targetCategory = MediaType.BOOK, results = apiResults)
                fetchMusicBrainzAlbums(encoded, trimmed, apiResults, musicOption)
                fetchItunesAlbums(encoded, trimmed, apiResults, musicOption)
            }
        }

        // Search local curated catalog matches
        val catalogMatches = catalog.filter { item ->
            val matchesCategory = filterCategory == null || item.category == filterCategory
            val matchesQuery = item.title.lowercase().contains(trimmed.lowercase()) ||
                    (item.creator?.lowercase()?.contains(trimmed.lowercase()) == true) ||
                    (item.genres?.lowercase()?.contains(trimmed.lowercase()) == true)
            matchesCategory && matchesQuery
        }

        // Filter API results strictly by requested category if provided
        val filteredApi = if (filterCategory != null) {
            apiResults.filter { it.category == filterCategory }
        } else {
            apiResults
        }

        val combined = (filteredApi + catalogMatches)
            .distinctBy { "${it.category}-${it.title.lowercase().trim()}" }

        // Sort results by artist release tier & relevancy across all media types
        val sortedResults = combined.sortedWith(
            Comparator { item1, item2 ->
                val isMusic1 = item1.category == MediaType.MUSIC
                val isMusic2 = item2.category == MediaType.MUSIC

                if (isMusic1 && isMusic2) {
                    val tier1 = getMusicReleaseTier(item1)
                    val tier2 = getMusicReleaseTier(item2)

                    // Check exact title match first if user typed a specific album title
                    val exact1 = item1.title.equals(trimmed, ignoreCase = true)
                    val exact2 = item2.title.equals(trimmed, ignoreCase = true)

                    if (exact1 != exact2) {
                        return@Comparator if (exact1) -1 else 1
                    }

                    // Sort by Release Tier: LPs (0) -> EPs (1) -> Singles, Mixtapes, Collections, Remixes (2)
                    if (tier1 != tier2) {
                        return@Comparator tier1.compareTo(tier2)
                    }
                }

                val score1 = calculateRelevancyAndPopularityScore(item1, trimmed)
                val score2 = calculateRelevancyAndPopularityScore(item2, trimmed)
                score2.compareTo(score1)
            }
        )

        return@withContext sortedResults
    }

    /**
     * Helper to classify music release into tier:
     * 0 -> All LPs (Full Studio Albums)
     * 1 -> EPs
     * 2 -> Singles, Mixtapes, Collections/Compilations, Remixes, Live Albums, etc.
     */

    private fun getMusicReleaseTier(item: SearchResultItem): Int {
        if (item.category != MediaType.MUSIC) return 0

        val titleLower = item.title.lowercase().trim()
        val synopsisLower = item.synopsis?.lowercase() ?: ""
        val genresLower = item.genres?.lowercase() ?: ""
        val tracks = item.totalProgress

        // 1. Explicit EP check
        val isEpExplicit = titleLower.contains(" ep") ||
                titleLower.contains("(ep)") ||
                titleLower.contains("[ep]") ||
                titleLower.endsWith(" ep") ||
                synopsisLower.contains("ep by") ||
                synopsisLower.contains("extended play") ||
                genresLower.equals("ep", ignoreCase = true) ||
                genresLower.contains("ep,") ||
                genresLower.contains("ep")

        // 2. Singles, Mixtapes, Collections, Compilations, Remixes, Live Albums
        val isTier2 = titleLower.contains("single") ||
                titleLower.contains("remix") ||
                titleLower.contains(" mix") ||
                titleLower.contains("mixtape") ||
                titleLower.contains("collection") ||
                titleLower.contains("compilation") ||
                titleLower.contains("greatest hits") ||
                titleLower.contains("best of") ||
                titleLower.contains("live at") ||
                titleLower.contains("live in") ||
                titleLower.contains("anthology") ||
                synopsisLower.contains("single") ||
                synopsisLower.contains("remix") ||
                synopsisLower.contains("mixtape") ||
                synopsisLower.contains("compilation") ||
                genresLower.contains("single") ||
                genresLower.contains("remix") ||
                genresLower.contains("mixtape") ||
                genresLower.contains("collection") ||
                tracks <= 2

        if (isTier2 && !isEpExplicit) {
            return 2 // Tier 2: Singles, Mixtapes, Collections, Compilations, Remixes, etc.
        }

        if (isEpExplicit || tracks in 3..6) {
            return 1 // Tier 1: EPs
        }

        return 0 // Tier 0: LPs (Full Studio Albums)
    }

    /**
     * Calculates a ranking score based on title match relevancy, creator/artist match, rating, and release date.
     */
    private fun calculateRelevancyAndPopularityScore(item: SearchResultItem, query: String): Double {
        val q = query.lowercase().trim()
        val titleLower = item.title.lowercase().trim()
        var score = 0.0

        // 1. Exact Title Match
        if (titleLower == q) {
            score += 2000.0
        }
        // 2. Title Starts With Query
        else if (titleLower.startsWith(q)) {
            score += 1000.0
        }
        // 3. Title Contains Full Query
        else if (titleLower.contains(q)) {
            score += 500.0
        }

        // 4. Word Level Matches
        val qWords = q.split(WHITESPACE_REGEX).filter { it.isNotBlank() }
        var wordsMatched = 0
        for (word in qWords) {
            if (word.length >= 2 && titleLower.contains(word)) {
                wordsMatched++
                score += 80.0
            }
        }
        if (qWords.isNotEmpty() && wordsMatched == qWords.size) {
            score += 250.0 // All query words found in title
        }

        // 5. Creator / Artist / Author / Publisher Match
        val creatorLower = item.creator?.lowercase()?.trim() ?: ""
        if (creatorLower == q) {
            score += 2000.0 // Exact artist match (e.g. user entered artist name -> boost artist's albums!)
        } else if (creatorLower.startsWith(q)) {
            score += 1000.0
        } else if (creatorLower.contains(q)) {
            score += 600.0
        } else {
            var creatorWordsMatched = 0
            for (word in qWords) {
                if (word.length >= 2 && creatorLower.contains(word)) {
                    creatorWordsMatched++
                    score += 60.0
                }
            }
            if (qWords.isNotEmpty() && creatorWordsMatched == qWords.size) {
                score += 300.0 // All query words found in creator/artist name
            }

        }
        // 6. Genre Match
        val genreLower = item.genres?.lowercase()?.trim() ?: ""
        if (genreLower.contains(q)) {
            score += 150.0
        }

        // 7. Synopsis Match
        val synopsisLower = item.synopsis?.lowercase()?.trim() ?: ""
        if (synopsisLower.contains(q)) {
            score += 40.0
        }

        // 8. Popularity & Rating Weight
        score += (item.defaultRating ?: 4.0f) * 20.0

        // 9. Recency Boost
        val year = item.releaseYear?.toIntOrNull() ?: 2000
        if (year in 1900..2028) {
            score += (year - 1900) * 0.1
        }

        // 10. Poster / Artwork Quality Boost
        if (!item.thumbnailUrl.isNullOrBlank()) {
            score += 50.0
        }

        return score
    }

    companion object {
        private val RELEASE_YEAR_REGEX = "\\b(19[89]\\d|20[0-2]\\d)\\b".toRegex()
        private val DEV_REGEX = "(?:developed by|developed and published by|created by)\\s+([A-Za-z0-9\\s&]+?)(?:\\s+and|\\s+for|\\s+in|\\.|,)".toRegex(RegexOption.IGNORE_CASE)
        private val WHITESPACE_REGEX = "\\s+".toRegex()
    }

    // Fast & Comprehensive Wikipedia Video Games API Integration
    private fun fetchWikipediaGames(encodedQuery: String, rawQuery: String, results: MutableList<SearchResultItem>) {
        try {
            val urlStr = "https://en.wikipedia.org/w/api.php?action=query&format=json&generator=search&gsrsearch=$encodedQuery+video+game&gsrlimit=6&prop=pageimages|extracts|info&pithumbsize=600&exintro=1&explaintext=1"
            val jsonStr = httpGet(urlStr) ?: return
            val root = JSONObject(jsonStr)
            val queryObj = root.optJSONObject("query") ?: return
            val pages = queryObj.optJSONObject("pages") ?: return

            val keys = pages.keys()
            while (keys.hasNext()) {
                val pageKey = keys.next()
                val page = pages.getJSONObject(pageKey)
                val rawTitle = page.optString("title")
                val cleanTitle = rawTitle.replace(" (video game)", "").replace(" (game)", "").trim()
                if (cleanTitle.isBlank() || cleanTitle.startsWith("List of") || cleanTitle.startsWith("Category:")) continue

                val extract = page.optString("extract", "")
                val extractLower = extract.lowercase()
                // Verify relevance to video games
                if (!extractLower.contains("game") && !extractLower.contains("playstation") &&
                    !extractLower.contains("nintendo") && !extractLower.contains("xbox") &&
                    !extractLower.contains("fromsoftware") && !extractLower.contains("rpg") &&
                    !extractLower.contains("action") && !extractLower.contains("adventure")) {
                    continue
                }

                val thumbObj = page.optJSONObject("thumbnail")
                val thumbUrl = thumbObj?.optString("source")?.ifBlank { null }

                // Extract release year from text
                val yearMatch = RELEASE_YEAR_REGEX.find(extract)
                val releaseYear = yearMatch?.value ?: "2022"

                // Extract developer if mentioned
                val devMatch = DEV_REGEX.find(extract)
                val developer = devMatch?.groupValues?.get(1)?.trim() ?: "Video Game"

                // Derive genres
                val genres = when {
                    extractLower.contains("action role-playing") || extractLower.contains("action-rpg") || extractLower.contains("soulslike") -> "Action RPG, Dark Fantasy"
                    extractLower.contains("role-playing") || extractLower.contains("rpg") -> "Role-Playing (RPG), Adventure"
                    extractLower.contains("first-person shooter") || extractLower.contains("fps") -> "First-Person Shooter, Action"
                    extractLower.contains("platform") -> "Platformer, Adventure"
                    extractLower.contains("action-adventure") -> "Action-Adventure"
                    extractLower.contains("survival horror") -> "Survival Horror, Adventure"
                    extractLower.contains("stealth") -> "Stealth, Action"
                    extractLower.contains("racing") -> "Racing, Simulation"
                    extractLower.contains("fighting") -> "Fighting, Action"
                    else -> "Video Game, Action-Adventure"
                }

                results.add(
                    SearchResultItem(
                        id = "wiki-game-${page.optLong("pageid")}",
                        title = cleanTitle,
                        category = MediaType.GAME,
                        releaseYear = releaseYear,
                        creator = developer,
                        genres = genres,
                        synopsis = if (extract.length > 300) extract.take(300) + "..." else extract.ifBlank { "Video game entry for $cleanTitle." },
                        totalProgress = 40,
                        thumbnailUrl = thumbUrl,
                        backdropUrl = thumbUrl,
                        defaultRating = 4.8f
                    )
                )
            }
        } catch (e: Exception) {
            // Ignore
        }
    }


    // Steam & SteamDB Games API Integration
    private suspend fun fetchSteamGames(encodedQuery: String, results: MutableList<SearchResultItem>) = withContext(Dispatchers.IO) {
        try {
            val urlStr = "https://store.steampowered.com/api/storesearch/?term=$encodedQuery&l=english&cc=US"
            val jsonStr = httpGet(urlStr) ?: return@withContext
            val root = JSONObject(jsonStr)
            val items = root.optJSONArray("items") ?: return@withContext

            val maxItems = minOf(items.length(), 8)

            // Prepare Deferred for concurrent fetching
            val deferredDetails = mutableMapOf<Int, Deferred<JSONObject?>>()
            for (i in 0 until minOf(maxItems, 2)) {
                val item = items.getJSONObject(i)
                val id = item.optLong("id")
                deferredDetails[i] = async {
                    try {
                        val detailJson = httpGet("https://store.steampowered.com/api/appdetails?appids=$id")
                        if (detailJson != null) JSONObject(detailJson) else null
                    } catch (e: Exception) {
                        null
                    }
                }
            }

            for (i in 0 until maxItems) {
                val item = items.getJSONObject(i)
                val name = item.optString("name")
                if (name.isBlank()) continue

                val id = item.optLong("id")
                val metascore = item.optInt("metascore", 85)
                
                // SteamDB & Steam Library 600x900 Portrait Cover
                val portraitCover = "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/$id/library_600x900_2x.jpg"
                val headerImage = "https://cdn.cloudflare.steamstatic.com/steam/apps/$id/header.jpg"

                var releaseYear = "2022"
                var developer = "Steam Game"
                var genreStr = "Video Game, Action"
                var synopsis = "PC Video game available on Steam Store & SteamDB."

                // For top items, fetch rich details concurrently
                if (i < 2) {
                    try {
                        val detailRoot = deferredDetails[i]?.await()
                        if (detailRoot != null) {
                            val appObj = detailRoot.optJSONObject(id.toString())
                            if (appObj?.optBoolean("success") == true) {
                                val data = appObj.optJSONObject("data")
                                if (data != null) {
                                    val shortDesc = data.optString("short_description", "")
                                    if (shortDesc.isNotBlank()) synopsis = shortDesc

                                    val releaseDateObj = data.optJSONObject("release_date")
                                    val dateStr = releaseDateObj?.optString("date", "")
                                    if (!dateStr.isNullOrBlank()) {
                                        val yearMatch = RELEASE_YEAR_REGEX.find(dateStr)
                                        if (yearMatch != null) releaseYear = yearMatch.value
                                    }

                                    val devsArr = data.optJSONArray("developers")
                                    if (devsArr != null && devsArr.length() > 0) {
                                        developer = devsArr.getString(0)
                                    }

                                    val genresArr = data.optJSONArray("genres")
                                    if (genresArr != null && genresArr.length() > 0) {
                                        genreStr = (0 until genresArr.length()).joinToString(", ") {
                                            genresArr.getJSONObject(it).optString("description")
                                        }
                                    }
                                }
                            }
                        }
                    } catch (e: Exception) {
                        // Keep defaults
                    }
                }

                results.add(
                    SearchResultItem(
                        id = "steam-game-$id",
                        title = name,
                        category = MediaType.GAME,
                        releaseYear = releaseYear,
                        creator = developer,
                        genres = genreStr,
                        synopsis = synopsis,
                        totalProgress = 40,
                        thumbnailUrl = portraitCover,
                        backdropUrl = headerImage,
                        defaultRating = (metascore / 20.0).toFloat().coerceIn(1.0f, 5.0f)
                    )
                )
            }
        } catch (e: Exception) {
            // Ignore
        }
    }

    // IGDB Video Games API Integration (v4 with Apicalypse & Twitch OAuth)
    private fun fetchIgdbGames(rawQuery: String, results: MutableList<SearchResultItem>) {
        try {
            val cleanQuery = rawQuery.replace("\"", "\\\"").trim()
            if (cleanQuery.isBlank()) return

            // If custom Twitch Client ID & Secret configured, obtain or refresh token
            val clientId = igdbClientId ?: "kimne78kx3ncx6brgo4mv6wki5h1ko"
            val token = igdbAccessToken

            if (token != null && igdbClientId != null) {
                val queryBody = "fields name, summary, cover.image_id, first_release_date, involved_companies.company.name, genres.name, total_rating; search \"$cleanQuery\"; limit 8;"
                val headers = mapOf(
                    "Client-ID" to clientId,
                    "Authorization" to "Bearer $token",
                    "Content-Type" to "text/plain"
                )
                val responseStr = httpPostWithHeaders("https://api.igdb.com/v4/games", queryBody, headers)
                if (!responseStr.isNullOrBlank()) {
                    val array = JSONArray(responseStr)
                    for (i in 0 until array.length()) {
                        val item = array.getJSONObject(i)
                        val name = item.optString("name")
                        if (name.isBlank()) continue

                        val id = item.optLong("id")
                        val summary = item.optString("summary", "Video game entry for $name.")
                        val rating = (item.optDouble("total_rating", 85.0) / 20.0).toFloat().coerceIn(1.0f, 5.0f)

                        val coverObj = item.optJSONObject("cover")
                        val coverImageId = coverObj?.optString("image_id", "")
                        val coverUrl = if (!coverImageId.isNullOrBlank()) {
                            "https://images.igdb.com/igdb/image/upload/t_cover_big/$coverImageId.jpg"
                        } else null
                        val backdropUrl = if (!coverImageId.isNullOrBlank()) {
                            "https://images.igdb.com/igdb/image/upload/t_1080p/$coverImageId.jpg"
                        } else null

                        var releaseYear = "2022"
                        val releaseTimestamp = item.optLong("first_release_date", 0L)
                        if (releaseTimestamp > 0) {
                            val cal = java.util.Calendar.getInstance()
                            cal.timeInMillis = releaseTimestamp * 1000
                            releaseYear = cal.get(java.util.Calendar.YEAR).toString()
                        }

                        val companiesArr = item.optJSONArray("involved_companies")
                        val developer = if (companiesArr != null && companiesArr.length() > 0) {
                            val comp = companiesArr.getJSONObject(0).optJSONObject("company")
                            comp?.optString("name", "Video Game") ?: "Video Game"
                        } else "Video Game"

                        val genresArr = item.optJSONArray("genres")
                        val genreStr = if (genresArr != null && genresArr.length() > 0) {
                            (0 until genresArr.length()).joinToString(", ") {
                                genresArr.getJSONObject(it).optString("name")
                            }
                        } else "Action-Adventure"

                        results.add(
                            SearchResultItem(
                                id = "igdb-game-$id",
                                title = name,
                                category = MediaType.GAME,
                                releaseYear = releaseYear,
                                creator = developer,
                                genres = genreStr,
                                synopsis = summary,
                                totalProgress = 40,
                                thumbnailUrl = coverUrl,
                                backdropUrl = backdropUrl,
                                defaultRating = rating
                            )
                        )
                    }
                }
            }
        } catch (e: Exception) {
            // Ignore
        }
    }

    // CheapShark Video Games API
    private fun fetchCheapSharkGames(encodedQuery: String, results: MutableList<SearchResultItem>) {
        val urlStr = "https://www.cheapshark.com/api/1.0/games?title=$encodedQuery&limit=8"
        val jsonStr = httpGet(urlStr) ?: return
        val array = JSONArray(jsonStr)

        for (i in 0 until array.length()) {
            val item = array.getJSONObject(i)
            val title = item.optString("external")
            if (title.isBlank()) continue

            val id = item.optString("gameID", UUID.randomUUID().toString())
            val thumb = item.optString("thumb", "")

            results.add(
                SearchResultItem(
                    id = "cheapshark-$id",
                    title = title,
                    category = MediaType.GAME,
                    releaseYear = "2022",
                    creator = "PC Game",
                    genres = "Video Game",
                    synopsis = "Video game listing for $title.",
                    totalProgress = 40,
                    thumbnailUrl = thumb.ifBlank { null },
                    backdropUrl = thumb.ifBlank { null },
                    defaultRating = 4.5f
                )
            )
        }
    }

    // AniList GraphQL API for Anime & Manga
    private fun fetchAniList(rawQuery: String, type: String, results: MutableList<SearchResultItem>) {
        val graphql = JSONObject()
        graphql.put("query", """
            query (${'$'}search: String, ${'$'}type: MediaType) {
              Page(perPage: 8) {
                media(search: ${'$'}search, type: ${'$'}type, sort: [SEARCH_MATCH, POPULARITY_DESC]) {
                  id
                  title {
                    romaji
                    english
                    native
                  }
                  coverImage {
                    extraLarge
                    large
                    medium
                  }
                  bannerImage
                  startDate {
                    year
                  }
                  episodes
                  chapters
                  averageScore
                  description
                  genres
                  studios(isMain: true) {
                    nodes {
                      name
                    }
                  }
                  staff(perPage: 1) {
                    nodes {
                      name { full }
                    }
                  }
                }
              }
            }
        """.trimIndent())

        val variables = JSONObject()
        variables.put("search", rawQuery)
        variables.put("type", type)
        graphql.put("variables", variables)

        val jsonStr = httpPost("https://graphql.anilist.co", graphql.toString()) ?: return
        val root = JSONObject(jsonStr)
        val data = root.optJSONObject("data") ?: return
        val page = data.optJSONObject("Page") ?: return
        val mediaArray = page.optJSONArray("media") ?: return

        val targetCategory = if (type == "ANIME") MediaType.ANIME else MediaType.MANGA

        for (i in 0 until mediaArray.length()) {
            val item = mediaArray.getJSONObject(i)
            val titleObj = item.optJSONObject("title")
            val title = titleObj?.optString("english", titleObj.optString("romaji", titleObj.optString("native", ""))) ?: ""
            if (title.isBlank()) continue

            val id = item.optLong("id")
            val desc = item.optString("description", "").replace(Regex("<[^>]*>"), "")
            val score = item.optDouble("averageScore", 80.0) / 20.0
            val startDateObj = item.optJSONObject("startDate")
            val year = startDateObj?.optInt("year", 2022)?.toString() ?: "2022"

            val episodes = item.optInt("episodes", 24)
            val chapters = item.optInt("chapters", 100)

            val coverObj = item.optJSONObject("coverImage")
            var coverUrl = coverObj?.optString("extraLarge")
                ?: coverObj?.optString("large")
                ?: coverObj?.optString("medium")
                ?: ""
            if (coverUrl == "null") coverUrl = ""

            val bannerUrl = item.optString("bannerImage", "")

            val studioArr = item.optJSONObject("studios")?.optJSONArray("nodes")
            val studioName = if (studioArr != null && studioArr.length() > 0) studioArr.getJSONObject(0).optString("name") else null
            val staffArr = item.optJSONObject("staff")?.optJSONArray("nodes")
            val staffName = if (staffArr != null && staffArr.length() > 0) staffArr.getJSONObject(0).optJSONObject("name")?.optString("full") else null
            val creatorName = studioName ?: staffName ?: if (type == "ANIME") "Anime Studio" else "Manga Author"

            val genresArr = item.optJSONArray("genres")
            val genreStr = if (genresArr != null && genresArr.length() > 0) {
                (0 until genresArr.length()).joinToString(", ") { genresArr.getString(it) }
            } else if (type == "ANIME") "Anime" else "Manga"

            val epTotal = if (type == "ANIME") (if (episodes > 0) episodes else 24) else (if (chapters > 0) chapters else 100)
            val animeSeasons = if (type == "ANIME") com.example.data.TvSeason.toJsonArray(com.example.data.TvSeason.generateDefaultSeasons(epTotal)) else null

            results.add(
                SearchResultItem(
                    id = "anilist-${type.lowercase()}-$id",
                    title = title,
                    category = targetCategory,
                    releaseYear = if (year != "0" && year.isNotBlank()) year else "2022",
                    creator = creatorName,
                    genres = genreStr,
                    synopsis = if (desc.isNotBlank()) desc.take(250) + "..." else "AniList $type entry.",
                    totalProgress = epTotal,
                    thumbnailUrl = coverUrl.ifBlank { null },
                    backdropUrl = if (bannerUrl.isNotBlank() && bannerUrl != "null") bannerUrl else coverUrl.ifBlank { null },
                    defaultRating = score.toFloat().coerceIn(1.0f, 5.0f),
                    seasonsData = animeSeasons
                )
            )
        }
    }

    // OMDb API Integration for Movies and Cinema
    private fun fetchOmdbMovies(encodedQuery: String, results: MutableList<SearchResultItem>) {
        for (key in omdbApiKeys) {
            val urlStr = "https://www.omdbapi.com/?s=$encodedQuery&type=movie&apikey=$key"
            val jsonStr = httpGet(urlStr) ?: continue
            val root = JSONObject(jsonStr)
            if (root.optString("Response", "False").equals("False", ignoreCase = true)) continue

            val searchArray = root.optJSONArray("Search") ?: continue
            for (i in 0 until searchArray.length()) {
                val movie = searchArray.getJSONObject(i)
                val title = movie.optString("Title")
                if (title.isBlank()) continue

                val imdbID = movie.optString("imdbID", UUID.randomUUID().toString())
                val year = movie.optString("Year", "2022").take(4)
                var poster = movie.optString("Poster", "")
                if (poster == "N/A" || poster == "null") poster = ""

                results.add(
                    SearchResultItem(
                        id = "omdb-$imdbID",
                        title = title,
                        category = MediaType.MOVIE,
                        releaseYear = if (year.isNotBlank()) year else "2022",
                        creator = null,
                        genres = "Movie, Cinema",
                        synopsis = "Feature film '$title' ($year).",
                        totalProgress = 0,
                        thumbnailUrl = poster.ifBlank { null },
                        backdropUrl = poster.ifBlank { null },
                        defaultRating = 4.7f
                    )
                )
            }
            if (searchArray.length() > 0) break
        }
    }

    private fun getTmdbJsonResults(urlStr: String): org.json.JSONArray? {
        val jsonStr = httpGet(urlStr) ?: return null
        return org.json.JSONObject(jsonStr).optJSONArray("results")
    }

    private fun parseTmdbImageUrl(path: String, width: String): String? {
        return if (path.isNotBlank() && path != "null") {
            "https://image.tmdb.org/t/p/$width$path"
        } else null
    }

    // TMDb Movies API Integration
    private fun fetchTmdbMovies(encodedQuery: String, results: MutableList<SearchResultItem>) {
        for (key in tmdbApiKeys) {
            val urlStr = "https://api.themoviedb.org/3/search/movie?api_key=$key&query=$encodedQuery&include_adult=false&language=en-US"
            val items = getTmdbJsonResults(urlStr) ?: continue

            for (i in 0 until minOf(items.length(), 10)) {
                val item = items.getJSONObject(i)
                val title = item.optString("title", item.optString("original_title", ""))
                if (title.isBlank()) continue

                val id = item.optLong("id")
                val releaseDate = item.optString("release_date", "2023").take(4)
                val overview = item.optString("overview", "Movie entry.")
                val voteAvg = item.optDouble("vote_average", 7.5)
                val posterPath = item.optString("poster_path", "")
                val backdropPath = item.optString("backdrop_path", "")

                val posterUrl = parseTmdbImageUrl(posterPath, "w500")
                val backdropUrl = parseTmdbImageUrl(backdropPath, "w780") ?: posterUrl

                results.add(
                    SearchResultItem(
                        id = "tmdb-mov-$id",
                        title = title,
                        category = MediaType.MOVIE,
                        releaseYear = if (releaseDate.isNotBlank()) releaseDate else "2023",
                        creator = null,
                        genres = "Movie, Cinema",
                        synopsis = if (overview.isNotBlank()) overview else "TMDb Movie Result",
                        totalProgress = 0,
                        thumbnailUrl = posterUrl,
                        backdropUrl = backdropUrl,
                        defaultRating = (voteAvg / 2.0).toFloat().coerceIn(1.0f, 5.0f)
                    )
                )
            }
            if (items.length() > 0) break
        }
    }

    // TMDb TV Shows API Integration
    private fun fetchTmdbTvShows(encodedQuery: String, results: MutableList<SearchResultItem>) {
        for (key in tmdbApiKeys) {
            val urlStr = "https://api.themoviedb.org/3/search/tv?api_key=$key&query=$encodedQuery&include_adult=false&language=en-US"
            val items = getTmdbJsonResults(urlStr) ?: continue

            for (i in 0 until minOf(items.length(), 10)) {
                val item = items.getJSONObject(i)
                val name = item.optString("name", item.optString("original_name", ""))
                if (name.isBlank()) continue

                val id = item.optLong("id")
                val firstAirDate = item.optString("first_air_date", "2022").take(4)
                val overview = item.optString("overview", "TV Series.")
                val voteAvg = item.optDouble("vote_average", 8.0)
                val posterPath = item.optString("poster_path", "")
                val backdropPath = item.optString("backdrop_path", "")

                val posterUrl = parseTmdbImageUrl(posterPath, "w500")
                val backdropUrl = parseTmdbImageUrl(backdropPath, "w780") ?: posterUrl

                // Fetch season info for TV results if possible, or build structured seasons
                val seasonDetails = fetchTmdbTvShowDetails(id, key)
                val totalEpisodes = seasonDetails?.first ?: 12
                val seasonsJson = seasonDetails?.second ?: TvSeason.toJsonArray(TvSeason.generateDefaultSeasons(totalEpisodes))

                results.add(
                    SearchResultItem(
                        id = "tmdb-tv-$id",
                        title = name,
                        category = MediaType.TV_SHOW,
                        releaseYear = if (firstAirDate.isNotBlank()) firstAirDate else "2022",
                        creator = "TV Network",
                        genres = "TV Series, Drama",
                        synopsis = if (overview.isNotBlank()) overview else "TMDb TV Series Result",
                        totalProgress = totalEpisodes,
                        thumbnailUrl = posterUrl,
                        backdropUrl = backdropUrl,
                        defaultRating = (voteAvg / 2.0).toFloat().coerceIn(1.0f, 5.0f),
                        seasonsData = seasonsJson
                    )
                )
            }
            if (items.length() > 0) break
        }
    }

    private fun fetchTmdbTvShowDetails(tmdbId: Long, key: String): Pair<Int, String?>? {
        try {
            val urlStr = "https://api.themoviedb.org/3/tv/$tmdbId?api_key=$key&language=en-US"
            val jsonStr = httpGet(urlStr) ?: return null
            val root = JSONObject(jsonStr)
            val seasonsArr = root.optJSONArray("seasons") ?: return null
            val list = mutableListOf<TvSeason>()
            for (i in 0 until seasonsArr.length()) {
                val s = seasonsArr.getJSONObject(i)
                val sNum = s.optInt("season_number", -1)
                if (sNum <= 0) continue // Skip specials (Season 0)
                val sName = s.optString("name", "Season $sNum")
                val epCount = s.optInt("episode_count", 10).let { if (it <= 0) 10 else it }
                val airDate = s.optString("air_date", "").take(4).ifBlank { null }
                val sOverview = s.optString("overview", "").ifBlank { null }
                list.add(TvSeason(seasonNumber = sNum, name = sName, episodeCount = epCount, airYear = airDate, overview = sOverview))
            }
            if (list.isNotEmpty()) {
                val total = list.sumOf { it.episodeCount }
                return Pair(total, TvSeason.toJsonArray(list))
            }
        } catch (e: Exception) {
        }
        return null
    }

    // ComicVine API Integration for Comics
    private fun fetchComicVineComics(encodedQuery: String, results: MutableList<SearchResultItem>) {
        for (key in comicVineApiKeys) {
            val urlStr = "https://comicvine.gamespot.com/api/search/?api_key=$key&format=json&query=$encodedQuery&resources=volume,issue&limit=10"
            val jsonStr = httpGet(urlStr) ?: continue
            val root = JSONObject(jsonStr)
            val items = root.optJSONArray("results") ?: continue

            for (i in 0 until items.length()) {
                val item = items.getJSONObject(i)
                val name = item.optString("name")
                if (name.isBlank() || name == "null") continue

                val id = item.optString("id", UUID.randomUUID().toString())
                val deck = item.optString("deck", "Comic series.").replace(Regex("<[^>]*>"), "")
                val startYear = item.optString("start_year", "2020")
                val issueCount = item.optInt("count_of_issues", 6)

                val publisherObj = item.optJSONObject("publisher")
                val publisherName = publisherObj?.optString("name", "Comic Publisher") ?: "Comic Publisher"

                val imageObj = item.optJSONObject("image")
                var coverUrl = imageObj?.optString("medium_url")
                    ?: imageObj?.optString("small_url")
                    ?: imageObj?.optString("original_url")
                    ?: ""
                if (coverUrl == "null") coverUrl = ""
                coverUrl = coverUrl.replace("http://", "https://")

                results.add(
                    SearchResultItem(
                        id = "comicvine-$id",
                        title = name,
                        category = MediaType.COMIC,
                        releaseYear = if (startYear.isNotBlank() && startYear != "null") startYear else "2020",
                        creator = publisherName,
                        genres = "Comic Book, Graphic Novel",
                        synopsis = if (deck.isNotBlank()) deck else "ComicVine series entry.",
                        totalProgress = if (issueCount > 0) issueCount else 6,
                        thumbnailUrl = coverUrl.ifBlank { null },
                        backdropUrl = coverUrl.ifBlank { null },
                        defaultRating = 4.8f
                    )
                )
            }
            if (items.length() > 0) break
        }
    }

    // Google Books Comics Search
    private fun fetchGoogleBooksComics(encodedQuery: String, results: MutableList<SearchResultItem>) {
        val queryVariants = listOf(
            "$encodedQuery+subject:comics",
            "$encodedQuery+graphic+novel",
            encodedQuery
        )
        val seenIds = mutableSetOf<String>()

        for (qp in queryVariants) {
            val urlStr = "https://www.googleapis.com/books/v1/volumes?q=$qp&maxResults=10"
            val jsonStr = httpGet(urlStr) ?: continue
            val root = JSONObject(jsonStr)
            val items = root.optJSONArray("items") ?: continue

            for (i in 0 until items.length()) {
                val item = items.getJSONObject(i)
                val idStr = item.optString("id", UUID.randomUUID().toString())
                if (seenIds.contains(idStr)) continue

                val volumeInfo = item.optJSONObject("volumeInfo") ?: continue
                val title = volumeInfo.optString("title")
                if (title.isBlank()) continue

                seenIds.add(idStr)

                val authorsArr = volumeInfo.optJSONArray("authors")
                val authorStr = if (authorsArr != null && authorsArr.length() > 0) authorsArr.getString(0) else "Comic Creator"
                val publishedDate = volumeInfo.optString("publishedDate", "2020").take(4)
                val description = volumeInfo.optString("description", "Comic book / graphic novel.").replace(Regex("<[^>]*>"), "")
                val pageCount = volumeInfo.optInt("pageCount", 6)

                val imageLinks = volumeInfo.optJSONObject("imageLinks")
                var coverUrl = imageLinks?.optString("thumbnail") ?: imageLinks?.optString("smallThumbnail") ?: ""
                if (coverUrl == "null") coverUrl = ""
                coverUrl = coverUrl.replace("http://", "https://").replace("&edge=curl", "")

                results.add(
                    SearchResultItem(
                        id = "gbooks-comic-$idStr",
                        title = title,
                        category = MediaType.COMIC,
                        releaseYear = if (publishedDate.isNotBlank()) publishedDate else "2020",
                        creator = authorStr,
                        genres = "Comic Book, Graphic Novel",
                        synopsis = description.take(250) + if (description.length > 250) "..." else "",
                        totalProgress = if (pageCount in 1..1000) pageCount else 6,
                        thumbnailUrl = coverUrl.ifBlank { null },
                        backdropUrl = coverUrl.ifBlank { null },
                        defaultRating = 4.8f
                    )
                )
            }
            if (results.count { it.category == MediaType.COMIC } >= 8) break
        }
    }

    // OpenLibrary API for Comics
    private fun fetchOpenLibraryComics(encodedQuery: String, results: MutableList<SearchResultItem>) {
        val urlStr = "https://openlibrary.org/search.json?q=$encodedQuery&limit=12&sort=editions"
        val jsonStr = httpGet(urlStr) ?: return
        val root = JSONObject(jsonStr)
        val docs = root.optJSONArray("docs") ?: return

        for (i in 0 until docs.length()) {
            val doc = docs.getJSONObject(i)
            val title = doc.optString("title")
            if (title.isBlank()) continue

            val keyStr = doc.optString("key", UUID.randomUUID().toString()).replace("/", "_")
            val authors = doc.optJSONArray("author_name")
            val authorStr = if (authors != null && authors.length() > 0) authors.getString(0) else "Comic Creator"
            val firstYear = doc.optInt("first_publish_year", 2020)
            val coverId = doc.optInt("cover_i", -1)

            val coverUrl = if (coverId > 0) {
                "https://covers.openlibrary.org/b/id/$coverId-M.jpg"
            } else null

            results.add(
                SearchResultItem(
                    id = "openlib-comic-$keyStr",
                    title = title,
                    category = MediaType.COMIC,
                    releaseYear = "$firstYear",
                    creator = authorStr,
                    genres = "Comic Book, Graphic Novel",
                    synopsis = "Comic/Graphic Novel publication: $title.",
                    totalProgress = 6,
                    thumbnailUrl = coverUrl,
                    backdropUrl = coverUrl,
                    defaultRating = 4.7f
                )
            )
        }
    }

    // iTunes Ebooks Search for Comics
    private fun fetchItunesComics(encodedQuery: String, results: MutableList<SearchResultItem>) {
        val urlStr = "https://itunes.apple.com/search?term=$encodedQuery&entity=ebook&limit=10"
        val jsonStr = httpGet(urlStr) ?: return
        val root = JSONObject(jsonStr)
        val items = root.optJSONArray("results") ?: return

        for (i in 0 until items.length()) {
            val item = items.getJSONObject(i)
            val trackName = item.optString("trackName", item.optString("collectionName", ""))
            if (trackName.isBlank()) continue

            val artistName = item.optString("artistName", "Comic Creator")
            val releaseDate = item.optString("releaseDate", "2022").take(4)
            val description = item.optString("description", "Comic release.").replace(Regex("<[^>]*>"), "")
            val artwork = item.optString("artworkUrl100", "").replace("100x100bb", "600x600bb")

            results.add(
                SearchResultItem(
                    id = "itunes-comic-${item.optLong("trackId", UUID.randomUUID().hashCode().toLong())}",
                    title = trackName,
                    category = MediaType.COMIC,
                    releaseYear = if (releaseDate.isNotBlank()) releaseDate else "2022",
                    creator = artistName,
                    genres = "Comic, Graphic Novel",
                    synopsis = description.take(250) + if (description.length > 250) "..." else "",
                    totalProgress = 6,
                    thumbnailUrl = artwork.ifBlank { null },
                    backdropUrl = artwork.ifBlank { null },
                    defaultRating = 4.7f
                )
            )
        }
    }

    // Google Books API (Supports Books)
    private fun fetchGoogleBooks(encodedQuery: String, isComicSearch: Boolean, targetCategory: MediaType, results: MutableList<SearchResultItem>) {
        val urlStr = "https://www.googleapis.com/books/v1/volumes?q=$encodedQuery&maxResults=8"
        val jsonStr = httpGet(urlStr) ?: return
        val root = JSONObject(jsonStr)
        val items = root.optJSONArray("items") ?: return

        for (i in 0 until items.length()) {
            val item = items.getJSONObject(i)
            val volumeInfo = item.optJSONObject("volumeInfo") ?: continue
            val title = volumeInfo.optString("title")
            if (title.isBlank()) continue

            val authorsArr = volumeInfo.optJSONArray("authors")
            val authorStr = if (authorsArr != null && authorsArr.length() > 0) authorsArr.getString(0) else "Author"
            val publishedDate = volumeInfo.optString("publishedDate", "2022").take(4)
            val description = volumeInfo.optString("description", "No description available.").replace(Regex("<[^>]*>"), "")
            val pageCount = volumeInfo.optInt("pageCount", 320)

            val imageLinks = volumeInfo.optJSONObject("imageLinks")
            var coverUrl = imageLinks?.optString("thumbnail") ?: imageLinks?.optString("smallThumbnail") ?: ""
            if (coverUrl == "null") coverUrl = ""
            coverUrl = coverUrl.replace("http://", "https://")

            results.add(
                SearchResultItem(
                    id = "gbooks-${item.optString("id", UUID.randomUUID().toString())}",
                    title = title,
                    category = targetCategory,
                    releaseYear = if (publishedDate.isNotBlank()) publishedDate else "2022",
                    creator = authorStr,
                    genres = "Literature, Fiction",
                    synopsis = description.take(250) + if (description.length > 250) "..." else "",
                    totalProgress = if (pageCount > 0) pageCount else 320,
                    thumbnailUrl = coverUrl.ifBlank { null },
                    backdropUrl = coverUrl.ifBlank { null },
                    defaultRating = 4.7f
                )
            )
        }
    }

    // Kitsu API for Manga & Manhwa
    private fun fetchKitsuManga(encodedQuery: String, results: MutableList<SearchResultItem>) {
        val urlStr = "https://kitsu.io/api/edge/manga?filter%5Btext%5D=$encodedQuery&page%5Blimit%5D=8"
        val jsonStr = httpGet(urlStr) ?: return
        val root = JSONObject(jsonStr)
        val data = root.optJSONArray("data") ?: return

        for (i in 0 until data.length()) {
            val item = data.getJSONObject(i)
            val attr = item.optJSONObject("attributes") ?: continue
            val title = attr.optString("canonicalTitle", attr.optJSONObject("titles")?.optString("en", ""))
            if (title.isBlank()) continue

            val synopsis = attr.optString("synopsis", "No synopsis available.").take(250)
            val ratingRaw = attr.optString("averageRating", "80.0").toDoubleOrNull() ?: 80.0
            val startDate = attr.optString("startDate", "2020").take(4)
            val chapterCount = attr.optInt("chapterCount", 100)

            val posterObj = attr.optJSONObject("posterImage")
            var posterUrl = posterObj?.optString("medium") ?: posterObj?.optString("small") ?: posterObj?.optString("original") ?: ""
            if (posterUrl == "null") posterUrl = ""

            results.add(
                SearchResultItem(
                    id = "kitsu-manga-${item.optString("id")}",
                    title = title,
                    category = MediaType.MANGA,
                    releaseYear = if (startDate.isNotBlank()) startDate else "2020",
                    creator = "Manga Artist",
                    genres = "Manga, Action, Fantasy",
                    synopsis = synopsis + if (synopsis.length >= 250) "..." else "",
                    totalProgress = if (chapterCount > 0) chapterCount else 100,
                    thumbnailUrl = posterUrl.ifBlank { null },
                    backdropUrl = posterUrl.ifBlank { null },
                    defaultRating = (ratingRaw / 20.0).toFloat().coerceIn(1.0f, 5.0f)
                )
            )
        }
    }

    // Kitsu API for Anime
    private fun fetchKitsuAnime(encodedQuery: String, results: MutableList<SearchResultItem>) {
        val urlStr = "https://kitsu.io/api/edge/anime?filter%5Btext%5D=$encodedQuery&page%5Blimit%5D=8"
        val jsonStr = httpGet(urlStr) ?: return
        val root = JSONObject(jsonStr)
        val data = root.optJSONArray("data") ?: return

        for (i in 0 until data.length()) {
            val item = data.getJSONObject(i)
            val attr = item.optJSONObject("attributes") ?: continue
            val title = attr.optString("canonicalTitle", attr.optJSONObject("titles")?.optString("en", ""))
            if (title.isBlank()) continue

            val synopsis = attr.optString("synopsis", "No synopsis available.").take(250)
            val ratingRaw = attr.optString("averageRating", "85.0").toDoubleOrNull() ?: 85.0
            val startDate = attr.optString("startDate", "2021").take(4)
            val episodeCount = attr.optInt("episodeCount", 24)

            val posterObj = attr.optJSONObject("posterImage")
            var posterUrl = posterObj?.optString("medium") ?: posterObj?.optString("small") ?: posterObj?.optString("original") ?: ""
            if (posterUrl == "null") posterUrl = ""

            val epTotal = if (episodeCount > 0) episodeCount else 24
            val animeSeasons = com.example.data.TvSeason.toJsonArray(com.example.data.TvSeason.generateDefaultSeasons(epTotal))

            results.add(
                SearchResultItem(
                    id = "kitsu-ani-${item.optString("id")}",
                    title = title,
                    category = MediaType.ANIME,
                    releaseYear = if (startDate.isNotBlank()) startDate else "2021",
                    creator = "Anime Studio",
                    genres = "Anime, Fantasy, Sci-Fi",
                    synopsis = synopsis + if (synopsis.length >= 250) "..." else "",
                    totalProgress = epTotal,
                    thumbnailUrl = posterUrl.ifBlank { null },
                    backdropUrl = posterUrl.ifBlank { null },
                    defaultRating = (ratingRaw / 20.0).toFloat().coerceIn(1.0f, 5.0f),
                    seasonsData = animeSeasons
                )
            )
        }
    }

    private fun fetchTVMazeShows(encodedQuery: String, results: MutableList<SearchResultItem>) {
        val urlStr = "https://api.tvmaze.com/search/shows?q=$encodedQuery"
        val jsonStr = httpGet(urlStr) ?: return
        val array = JSONArray(jsonStr)
        for (i in 0 until minOf(array.length(), 8)) {
            val wrapper = array.getJSONObject(i)
            val show = wrapper.optJSONObject("show") ?: continue
            val name = show.optString("name")
            if (name.isBlank()) continue
            val id = show.optLong("id")
            val premiered = show.optString("premiered", "2022").take(4)
            val summaryRaw = show.optString("summary", "TV series.").replace(Regex("<[^>]*>"), "")
            val rating = show.optJSONObject("rating")?.optDouble("average", 8.0) ?: 8.0
            val genresArr = show.optJSONArray("genres")
            val genreStr = if (genresArr != null && genresArr.length() > 0) {
                (0 until genresArr.length()).joinToString(", ") { genresArr.getString(it) }
            } else "Drama, TV"

            val imageObj = show.optJSONObject("image")
            var poster = imageObj?.optString("original") ?: imageObj?.optString("medium") ?: ""
            if (poster == "null") poster = ""

            val seasonsDetails = fetchTvMazeSeasons(id)
            val totalEpisodes = seasonsDetails?.first ?: 12
            val seasonsJson = seasonsDetails?.second ?: TvSeason.toJsonArray(TvSeason.generateDefaultSeasons(totalEpisodes))

            results.add(
                SearchResultItem(
                    id = "tvmaze-$id",
                    title = name,
                    category = MediaType.TV_SHOW,
                    releaseYear = if (premiered.isNotBlank()) premiered else "2022",
                    creator = "TV Network",
                    genres = genreStr,
                    synopsis = summaryRaw.take(240) + "...",
                    totalProgress = totalEpisodes,
                    thumbnailUrl = poster.ifBlank { null },
                    backdropUrl = poster.ifBlank { null },
                    defaultRating = (rating / 2.0).toFloat().coerceIn(1.0f, 5.0f),
                    seasonsData = seasonsJson
                )
            )
        }
    }

    private fun fetchTvMazeSeasons(showId: Long): Pair<Int, String?>? {
        try {
            val urlStr = "https://api.tvmaze.com/shows/$showId/seasons"
            val jsonStr = httpGet(urlStr) ?: return null
            val arr = JSONArray(jsonStr)
            val list = mutableListOf<TvSeason>()
            for (i in 0 until arr.length()) {
                val s = arr.getJSONObject(i)
                val sNum = s.optInt("number", i + 1)
                val name = s.optString("name", "Season $sNum").ifBlank { "Season $sNum" }
                val epCount = s.optInt("episodeOrder", 10).let { if (it <= 0) 10 else it }
                val premiere = s.optString("premiereDate", "").take(4).ifBlank { null }
                val summary = s.optString("summary", "").replace(Regex("<[^>]*>"), "").ifBlank { null }
                list.add(TvSeason(seasonNumber = sNum, name = name, episodeCount = epCount, airYear = premiere, overview = summary))
            }
            if (list.isNotEmpty()) {
                val total = list.sumOf { it.episodeCount }
                return Pair(total, TvSeason.toJsonArray(list))
            }
        } catch (e: Exception) {
        }
        return null
    }

    private fun fetchJikanAnime(encodedQuery: String, results: MutableList<SearchResultItem>) {
        val urlStr = "https://api.jikan.moe/v4/anime?q=$encodedQuery&limit=6"
        val jsonStr = httpGet(urlStr) ?: return
        val root = JSONObject(jsonStr)
        val data = root.optJSONArray("data") ?: return
        for (i in 0 until data.length()) {
            val item = data.getJSONObject(i)
            val title = item.optString("title")
            if (title.isBlank()) continue
            val malId = item.optLong("mal_id")
            val score = item.optDouble("score", 8.5) / 2.0
            val episodes = item.optInt("episodes", 24)
            val synopsis = item.optString("synopsis", "No synopsis available.").take(250) + "..."
            val images = item.optJSONObject("images")?.optJSONObject("jpg")
            var poster = images?.optString("large_image_url") ?: images?.optString("image_url") ?: ""
            if (poster == "null") poster = ""
            val year = item.optInt("year", 2023).toString()

            val epTotal = if (episodes > 0) episodes else 24
            val animeSeasons = com.example.data.TvSeason.toJsonArray(com.example.data.TvSeason.generateDefaultSeasons(epTotal))

            results.add(
                SearchResultItem(
                    id = "jikan-ani-$malId",
                    title = title,
                    category = MediaType.ANIME,
                    releaseYear = if (year != "0") year else "2023",
                    creator = "MyAnimeList Studio",
                    genres = "Anime, Fantasy, Action",
                    synopsis = synopsis,
                    totalProgress = epTotal,
                    thumbnailUrl = poster.ifBlank { null },
                    backdropUrl = poster.ifBlank { null },
                    defaultRating = score.toFloat().coerceIn(1.0f, 5.0f),
                    seasonsData = animeSeasons
                )
            )
        }
    }

    private fun fetchJikanManga(encodedQuery: String, results: MutableList<SearchResultItem>) {
        val urlStr = "https://api.jikan.moe/v4/manga?q=$encodedQuery&limit=6"
        val jsonStr = httpGet(urlStr) ?: return
        val root = JSONObject(jsonStr)
        val data = root.optJSONArray("data") ?: return
        for (i in 0 until data.length()) {
            val item = data.getJSONObject(i)
            val title = item.optString("title")
            if (title.isBlank()) continue
            val malId = item.optLong("mal_id")
            val score = item.optDouble("score", 8.2) / 2.0
            val chapters = item.optInt("chapters", 100)
            val synopsis = item.optString("synopsis", "No synopsis available.").take(250) + "..."
            val images = item.optJSONObject("images")?.optJSONObject("jpg")
            var poster = images?.optString("large_image_url") ?: images?.optString("image_url") ?: ""
            if (poster == "null") poster = ""

            results.add(
                SearchResultItem(
                    id = "jikan-manga-$malId",
                    title = title,
                    category = MediaType.MANGA,
                    releaseYear = "2022",
                    creator = "Manga Author",
                    genres = "Manga, Action, Drama",
                    synopsis = synopsis,
                    totalProgress = if (chapters > 0) chapters else 100,
                    thumbnailUrl = poster.ifBlank { null },
                    backdropUrl = poster.ifBlank { null },
                    defaultRating = score.toFloat().coerceIn(1.0f, 5.0f)
                )
            )
        }
    }

    private fun fetchOpenLibraryBooks(encodedQuery: String, results: MutableList<SearchResultItem>) {
        val urlStr = "https://openlibrary.org/search.json?q=$encodedQuery&limit=6&sort=editions"
        val jsonStr = httpGet(urlStr) ?: return
        val root = JSONObject(jsonStr)
        val docs = root.optJSONArray("docs") ?: return
        for (i in 0 until docs.length()) {
            val doc = docs.getJSONObject(i)
            val title = doc.optString("title")
            if (title.isBlank()) continue
            val key = doc.optString("key", UUID.randomUUID().toString()).replace("/", "-")
            val authors = doc.optJSONArray("author_name")
            val authorStr = if (authors != null && authors.length() > 0) authors.getString(0) else "Author"
            val year = doc.optInt("first_publish_year", 2021).toString()
            val coverI = doc.optInt("cover_i", 0)
            val pages = doc.optInt("number_of_pages_median", 350)

            val coverUrl = if (coverI > 0) {
                "https://covers.openlibrary.org/b/id/$coverI-L.jpg"
            } else null

            results.add(
                SearchResultItem(
                    id = "openlib-$key",
                    title = title,
                    category = MediaType.BOOK,
                    releaseYear = year,
                    creator = authorStr,
                    genres = "Literature, Fiction",
                    synopsis = "Work by $authorStr, published in $year.",
                    totalProgress = if (pages > 0) pages else 350,
                    thumbnailUrl = coverUrl,
                    backdropUrl = coverUrl,
                    defaultRating = 4.5f
                )
            )
        }
    }

    private fun fetchItunesMedia(encodedQuery: String, filterCategory: MediaType, results: MutableList<SearchResultItem>) {
        val mediaTypeParam = when (filterCategory) {
            MediaType.MOVIE -> "movie"
            MediaType.TV_SHOW -> "tvShow"
            MediaType.GAME -> "software"
            else -> "movie"
        }
        val urlStr = "https://itunes.apple.com/search?term=$encodedQuery&media=$mediaTypeParam&limit=8"
        val jsonStr = httpGet(urlStr) ?: return
        val root = JSONObject(jsonStr)
        val array = root.optJSONArray("results") ?: return

        for (i in 0 until array.length()) {
            val item = array.getJSONObject(i)
            val trackName = item.optString("trackName", item.optString("collectionName", ""))
            if (trackName.isBlank()) continue

            val artistName = item.optString("artistName", "Creator")
            val artwork = item.optString("artworkUrl100", "").replace("100x100bb", "600x600bb")
            val genre = item.optString("primaryGenreName", "General")
            val releaseDate = item.optString("releaseDate", "2023").take(4)
            val description = item.optString("longDescription", item.optString("description", "Media entry."))

            results.add(
                SearchResultItem(
                    id = "itunes-${item.optLong("trackId", item.optLong("collectionId", UUID.randomUUID().hashCode().toLong()))}",
                    title = trackName,
                    category = filterCategory,
                    releaseYear = if (releaseDate.isNotBlank()) releaseDate else "2023",
                    creator = artistName,
                    genres = genre,
                    synopsis = description.take(220) + "...",
                    totalProgress = when (filterCategory) {
                        MediaType.MOVIE -> 0
                        MediaType.TV_SHOW -> 12
                        MediaType.GAME -> 40
                        else -> 100
                    },
                    thumbnailUrl = artwork.ifBlank { null },
                    backdropUrl = artwork.ifBlank { null },
                    defaultRating = 4.6f
                )
            )
        }
    }

    /**
     * Checks if a music item is a Single (or single-track release), so that
     * music search results strictly and exclusively return full albums (LP) and Extended Plays (EP).
     */
    private fun isMusicSingle(
        title: String,
        primaryType: String? = null,
        trackCount: Int = 10,
        synopsis: String? = null,
        genres: String? = null
    ): Boolean {
        if (trackCount > 2) return false // Multi-track releases are albums/EPs

        val lowerTitle = title.trim().lowercase()
        val lowerType = primaryType?.trim()?.lowercase() ?: ""

        if (lowerType == "single" || lowerType == "single track") {
            return trackCount <= 2
        }

        if ((lowerTitle.endsWith(" - single") || lowerTitle.endsWith(" (single)")) && trackCount <= 2) {
            return true
        }

        return trackCount <= 1 && !lowerTitle.contains("ep")
    }

    fun fetchItunesAlbumTracks(collectionId: Long): String? {
        if (collectionId <= 0L) return null
        try {
            val urlStr = "https://itunes.apple.com/lookup?id=$collectionId&entity=song"
            val jsonStr = httpGet(urlStr) ?: return null
            val root = JSONObject(jsonStr)
            val results = root.optJSONArray("results") ?: return null
            val tracks = mutableListOf<com.example.data.AlbumTrack>()
            for (i in 0 until results.length()) {
                val item = results.getJSONObject(i)
                if (item.optString("wrapperType") == "track") {
                    val tName = item.optString("trackName")
                    if (tName.isNotBlank()) {
                        val tNum = item.optInt("trackNumber", tracks.size + 1)
                        val millis = item.optLong("trackTimeMillis", 0L)
                        val durationStr = if (millis > 0) {
                            val secs = (millis / 1000) % 60
                            val mins = (millis / 1000) / 60
                            "$mins:${if (secs < 10) "0$secs" else "$secs"}"
                        } else null
                        val previewUrl = item.optString("previewUrl", "").ifBlank { null }
                        tracks.add(com.example.data.AlbumTrack(trackNumber = tNum, title = tName, duration = durationStr, previewUrl = previewUrl))
                    }
                }
            }
            if (tracks.isNotEmpty()) {
                return com.example.data.AlbumTrack.toJsonArray(tracks)
            }
        } catch (e: Exception) {
            // Ignore
        }
        return null
    }

    fun fetchDeezerAlbumTracks(albumId: String): String? {
        if (albumId.isBlank()) return null
        try {
            val urlStr = "https://api.deezer.com/album/$albumId/tracks"
            val jsonStr = httpGet(urlStr) ?: return null
            val root = JSONObject(jsonStr)
            val data = root.optJSONArray("data") ?: return null
            val tracks = mutableListOf<com.example.data.AlbumTrack>()
            for (i in 0 until data.length()) {
                val item = data.getJSONObject(i)
                val tName = item.optString("title")
                if (tName.isNotBlank()) {
                    val tNum = item.optInt("track_position", i + 1)
                    val secsTotal = item.optInt("duration", 0)
                    val durationStr = if (secsTotal > 0) {
                        val mins = secsTotal / 60
                        val secs = secsTotal % 60
                        "$mins:${if (secs < 10) "0$secs" else "$secs"}"
                    } else null
                    tracks.add(com.example.data.AlbumTrack(trackNumber = tNum, title = tName, duration = durationStr))
                }
            }
            if (tracks.isNotEmpty()) {
                return com.example.data.AlbumTrack.toJsonArray(tracks)
            }
        } catch (e: Exception) {
            // Ignore
        }
        return null
    }

    fun fetchMusicBrainzReleaseGroupTracks(mbid: String, albumTitle: String, artistName: String): String? {
        if (mbid.isBlank()) return null
        try {
            val urlStr = "https://musicbrainz.org/ws/2/release?release-group=$mbid&inc=recordings&fmt=json&limit=1"
            val jsonStr = httpGet(urlStr) ?: return null
            val root = JSONObject(jsonStr)
            val releases = root.optJSONArray("releases")
            if (releases != null && releases.length() > 0) {
                val firstRelease = releases.getJSONObject(0)
                val media = firstRelease.optJSONArray("media")
                if (media != null && media.length() > 0) {
                    val tracksList = mutableListOf<com.example.data.AlbumTrack>()
                    for (mIdx in 0 until media.length()) {
                        val mediaObj = media.getJSONObject(mIdx)
                        val tracks = mediaObj.optJSONArray("tracks") ?: continue
                        for (tIdx in 0 until tracks.length()) {
                            val tObj = tracks.getJSONObject(tIdx)
                            val tTitle = tObj.optString("title")
                            if (tTitle.isNotBlank()) {
                                val tNumStr = tObj.optString("number")
                                val tNum = tNumStr.toIntOrNull() ?: (tracksList.size + 1)
                                val millis = tObj.optLong("length", 0L)
                                val durationStr = if (millis > 0) {
                                    val secs = (millis / 1000) % 60
                                    val mins = (millis / 1000) / 60
                                    "$mins:${if (secs < 10) "0$secs" else "$secs"}"
                                } else null
                                tracksList.add(com.example.data.AlbumTrack(trackNumber = tNum, title = tTitle, duration = durationStr))
                            }
                        }
                    }
                    if (tracksList.isNotEmpty()) {
                        return com.example.data.AlbumTrack.toJsonArray(tracksList)
                    }
                }
            }
        } catch (e: Exception) {
            // Ignore
        }

        // iTunes fallback for MusicBrainz release groups
        try {
            val searchQuery = java.net.URLEncoder.encode("$artistName $albumTitle", "UTF-8")
            val itunesUrl = "https://itunes.apple.com/search?term=$searchQuery&entity=album&limit=1"
            val itunesJson = httpGet(itunesUrl) ?: return null
            val root = JSONObject(itunesJson)
            val results = root.optJSONArray("results")
            if (results != null && results.length() > 0) {
                val collectionId = results.getJSONObject(0).optLong("collectionId", 0L)
                if (collectionId > 0L) {
                    return fetchItunesAlbumTracks(collectionId)
                }
            }
        } catch (e: Exception) {
            // Ignore
        }
        return null
    }
    fun fetchAlbumTracks(item: SearchResultItem): String? {
        val id = item.id
        if (id.startsWith("mb-")) {
            val mbid = id.substringAfter("mb-")
            return fetchMusicBrainzReleaseGroupTracks(mbid, item.title, item.creator ?: "")
        }
        if (id.startsWith("itunes-album-")) {
            val collectionId = id.substringAfter("itunes-album-").toLongOrNull() ?: return null
            return fetchItunesAlbumTracks(collectionId)
        }
        if (id.startsWith("deezer-album-")) {
            val albumId = id.substringAfter("deezer-album-")
            return fetchDeezerAlbumTracks(albumId)
        }
        return null
    }

    // MusicBrainz Album and Artist Integration
    private fun fetchMusicBrainzAlbums(encodedQuery: String, rawQuery: String, results: MutableList<SearchResultItem>, musicOption: com.example.data.MusicSearchOption) {
        val seenMbids = mutableSetOf<String>()

        val prefix = when (musicOption) {
            com.example.data.MusicSearchOption.ARTIST -> "artist:"
            com.example.data.MusicSearchOption.ALBUM -> "releasegroup:"
        }

        val rgUrl = "https://musicbrainz.org/ws/2/release-group/?query=${prefix}${encodedQuery}%20AND%20(primarytype:album%20OR%20primarytype:ep)&fmt=json&limit=20"
        parseMusicBrainzReleaseGroups(rgUrl, seenMbids, results)
    }

    private fun parseMusicBrainzReleaseGroups(urlStr: String, seenMbids: MutableSet<String>, results: MutableList<SearchResultItem>) {
        val jsonStr = httpGet(urlStr) ?: return
        try {
            val root = JSONObject(jsonStr)
            val releaseGroups = root.optJSONArray("release-groups") ?: return
            for (i in 0 until releaseGroups.length()) {
                val rg = releaseGroups.getJSONObject(i)
                val mbid = rg.optString("id")
                if (mbid.isBlank() || seenMbids.contains(mbid)) continue

                val title = rg.optString("title")
                if (title.isBlank()) continue

                val primaryType = rg.optString("primary-type", "Album")
                seenMbids.add(mbid)

                val firstReleaseDate = rg.optString("first-release-date", "2020").take(4)
                var artistName = "Music Artist"
                val artistCredits = rg.optJSONArray("artist-credit")
                if (artistCredits != null && artistCredits.length() > 0) {
                    val firstCredit = artistCredits.opt(0)
                    if (firstCredit is JSONObject) {
                        artistName = firstCredit.optString("name", "Music Artist")
                    } else if (firstCredit is String) {
                        artistName = firstCredit
                    }
                }

                val titleLower = title.lowercase().trim()
                val isSingle = primaryType.equals("Single", ignoreCase = true) || titleLower.endsWith(" - single") || titleLower.contains("(single)")
                val isEp = primaryType.equals("EP", ignoreCase = true) || titleLower.contains(" ep") || titleLower.contains("(ep)") || titleLower.contains("[ep]")
                val releaseTypeBadge = when {
                    isEp -> "EP"
                    isSingle -> "Single"
                    titleLower.contains("mixtape") -> "Mixtape"
                    titleLower.contains("compilation") || titleLower.contains("collection") || titleLower.contains("greatest hits") -> "Collection"
                    titleLower.contains("remix") -> "Remix"
                    else -> "Studio Album (LP)"
                }
                val trackCount = if (isSingle) 1 else if (isEp) 5 else 10

                val coverUrl = "https://coverartarchive.org/release-group/$mbid/front-500"

                results.add(
                    SearchResultItem(
                        id = "mb-$mbid",
                        title = title,
                        category = MediaType.MUSIC,
                        releaseYear = if (firstReleaseDate.isNotBlank()) firstReleaseDate else "2020",
                        creator = artistName,
                        genres = releaseTypeBadge,
                        synopsis = "$releaseTypeBadge by $artistName ($firstReleaseDate).",
                        totalProgress = trackCount,
                        thumbnailUrl = coverUrl,
                        backdropUrl = coverUrl,
                        defaultRating = 4.8f,
                        tracksData = null
                    )
                )
            }
        } catch (e: Exception) {
            // Ignore
        }
    }

    // iTunes Music Album & Artist Integration
    private fun fetchItunesAlbums(encodedQuery: String, rawQuery: String, results: MutableList<SearchResultItem>, musicOption: com.example.data.MusicSearchOption) {
        val seenIds = mutableSetOf<String>()

        // 1. Search by album title or keyword
        if (musicOption == com.example.data.MusicSearchOption.ALBUM) {
            val albumUrl = "https://itunes.apple.com/search?term=$encodedQuery&entity=album&limit=25"
            parseItunesAlbums(albumUrl, seenIds, results)
        }

        // 2. Search by artist name to fetch full artist discography
        if (musicOption == com.example.data.MusicSearchOption.ARTIST) {
            val artistSearchUrl = "https://itunes.apple.com/search?term=$encodedQuery&entity=musicArtist&limit=3"
            val artistJson = httpGet(artistSearchUrl)
            if (artistJson != null) {
                try {
                    val root = JSONObject(artistJson)
                    val artistResults = root.optJSONArray("results")
                    if (artistResults != null) {
                        for (i in 0 until artistResults.length()) {
                            val artistObj = artistResults.getJSONObject(i)
                            val artistId = artistObj.optLong("artistId", 0L)
                            if (artistId > 0) {
                                val lookupUrl = "https://itunes.apple.com/lookup?id=$artistId&entity=album&limit=25"
                                parseItunesAlbums(lookupUrl, seenIds, results)
                            }
                        }
                    }
                } catch (e: Exception) {
                    // Ignore
                }
            }
        }
    }

    private fun parseItunesAlbums(urlStr: String, seenIds: MutableSet<String>, results: MutableList<SearchResultItem>) {

        val jsonStr = httpGet(urlStr) ?: return
        try {
            val root = JSONObject(jsonStr)
            val items = root.optJSONArray("results") ?: return
            for (i in 0 until items.length()) {
                val item = items.getJSONObject(i)
                val wrapperType = item.optString("wrapperType")
                if (wrapperType.isNotEmpty() && wrapperType != "collection") continue

                val collectionType = item.optString("collectionType", "")
                val albumName = item.optString("collectionName", item.optString("trackName", ""))
                if (albumName.isBlank()) continue

                val trackCount = item.optInt("trackCount", 10)

                val collectionId = item.optLong("collectionId", 0L)
                val collectionIdStr = if (collectionId > 0) "$collectionId" else UUID.randomUUID().toString()
                if (seenIds.contains(collectionIdStr)) continue
                seenIds.add(collectionIdStr)

                val artistName = item.optString("artistName", "Artist")
                val artwork = item.optString("artworkUrl100", "").replace("100x100bb", "600x600bb")
                val genre = item.optString("primaryGenreName", "Music")
                val releaseDate = item.optString("releaseDate", "2023").take(4)
                val copyright = item.optString("copyright", "")

                val titleLower = albumName.lowercase().trim()
                val isSingle = collectionType.equals("Single", ignoreCase = true) || titleLower.endsWith(" - single") || titleLower.contains("(single)") || trackCount <= 2
                val isEp = collectionType.equals("EP", ignoreCase = true) || titleLower.contains(" - ep") || titleLower.contains("(ep)") || titleLower.contains("[ep]") || (trackCount in 3..6 && !isSingle)
                val isMixtape = titleLower.contains("mixtape")
                val isCollection = titleLower.contains("collection") || titleLower.contains("compilation") || titleLower.contains("greatest hits") || titleLower.contains("best of")
                val isRemix = titleLower.contains("remix")

                val releaseTypeBadge = when {
                    isEp -> "EP"
                    isSingle -> "Single"
                    isMixtape -> "Mixtape"
                    isCollection -> "Collection"
                    isRemix -> "Remix"
                    else -> "Studio Album (LP)"
                }

                results.add(
                    SearchResultItem(
                        id = "itunes-album-$collectionIdStr",
                        title = albumName,
                        category = MediaType.MUSIC,
                        releaseYear = if (releaseDate.isNotBlank()) releaseDate else "2023",
                        creator = artistName,
                        genres = "$genre, $releaseTypeBadge",
                        synopsis = if (copyright.isNotBlank()) "$albumName ($releaseTypeBadge) by $artistName. $copyright" else "$releaseTypeBadge by $artistName ($releaseDate) containing $trackCount tracks.",
                        totalProgress = if (trackCount > 0) trackCount else if (isEp) 5 else 10,
                        thumbnailUrl = artwork.ifBlank { null },
                        backdropUrl = artwork.ifBlank { null },
                        defaultRating = 4.8f,
                        tracksData = null
                    )
                )
            }
        } catch (e: Exception) {
            // Ignore
        }
    }

    // Deezer Music Album Search Integration
    private suspend fun fetchDeezerAlbums(encodedQuery: String, results: MutableList<SearchResultItem>, musicOption: com.example.data.MusicSearchOption) {
        val seenIds = mutableSetOf<String>()

        // 1. Direct album search
        val albumUrl = "https://api.deezer.com/search/album?q=$encodedQuery&limit=25"
        val jsonStr = httpGet(albumUrl)
        if (jsonStr != null) {
            parseDeezerAlbumJson(jsonStr, seenIds, results)
        }

        // 2. Artist search -> lookup artist albums
        val artistUrl = "https://api.deezer.com/search/artist?q=$encodedQuery&limit=2"
        val artistJsonStr = httpGet(artistUrl)
        if (artistJsonStr != null) {
            try {
                val root = JSONObject(artistJsonStr)
                val data = root.optJSONArray("data")
                if (data != null) {
                    val artistIds = mutableListOf<String>()
                    for (i in 0 until data.length()) {
                        val artistObj = data.getJSONObject(i)
                        val artistId = artistObj.optString("id", "")
                        if (artistId.isNotBlank()) {
                            artistIds.add(artistId)
                        }
                    }

                    if (artistIds.isNotEmpty()) {
                        coroutineScope {
                            val deferredAlbums = artistIds.map { artistId ->
                                async(Dispatchers.IO) {
                                    val discographyUrl = "https://api.deezer.com/artist/$artistId/albums?limit=25"
                                    httpGet(discographyUrl)
                                }
                            }

                            deferredAlbums.awaitAll().forEach { discJson ->
                                if (discJson != null) {
                                    parseDeezerAlbumJson(discJson, seenIds, results)
                                }
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                // Ignore
            }
        }
    }

    private fun parseDeezerAlbumJson(jsonStr: String, seenIds: MutableSet<String>, results: MutableList<SearchResultItem>) {
        try {
            val root = JSONObject(jsonStr)
            val data = root.optJSONArray("data") ?: return
            for (i in 0 until data.length()) {
                val albumObj = data.getJSONObject(i)
                val recordType = albumObj.optString("record_type", "").lowercase()
                val idStr = albumObj.optString("id", "")
                if (idStr.isBlank() || seenIds.contains(idStr)) continue

                val title = albumObj.optString("title", "")
                if (title.isBlank()) continue

                val nbTracks = albumObj.optInt("nb_tracks", 10)
                seenIds.add(idStr)

                val artistObj = albumObj.optJSONObject("artist")
                val artistName = artistObj?.optString("name", "Artist") ?: "Artist"
                val coverUrl = albumObj.optString("cover_big", albumObj.optString("cover_medium", ""))

                val titleLower = title.lowercase().trim()
                val isSingle = recordType == "single" || titleLower.endsWith(" - single") || titleLower.contains("(single)") || nbTracks <= 2
                val isEp = recordType == "ep" || titleLower.contains(" - ep") || titleLower.contains("(ep)") || titleLower.contains("[ep]") || (nbTracks in 3..6 && !isSingle)
                val isMixtape = titleLower.contains("mixtape")
                val isCollection = recordType == "compile" || titleLower.contains("collection") || titleLower.contains("compilation") || titleLower.contains("greatest hits") || titleLower.contains("best of")
                val isRemix = titleLower.contains("remix")

                val releaseTypeBadge = when {
                    isEp -> "EP"
                    isSingle -> "Single"
                    isMixtape -> "Mixtape"
                    isCollection -> "Collection"
                    isRemix -> "Remix"
                    else -> "Studio Album (LP)"
                }

                results.add(
                    SearchResultItem(
                        id = "deezer-album-$idStr",
                        title = title,
                        category = MediaType.MUSIC,
                        releaseYear = "2022",
                        creator = artistName,
                        genres = "Music, $releaseTypeBadge",
                        synopsis = "$releaseTypeBadge by $artistName.",
                        totalProgress = if (nbTracks > 0) nbTracks else if (isEp) 5 else 10,
                        thumbnailUrl = coverUrl.ifBlank { null },
                        backdropUrl = coverUrl.ifBlank { null },
                        defaultRating = 4.8f,
                        tracksData = null
                    )
                )
            }
        } catch (e: Exception) {
            // Ignore
        }
    }

    private fun fetchWikipedia(encodedQuery: String, filterCategory: MediaType, results: MutableList<SearchResultItem>) {
        val urlStr = "https://en.wikipedia.org/w/api.php?action=opensearch&search=$encodedQuery&limit=4&format=json"
        val jsonStr = httpGet(urlStr) ?: return
        val array = JSONArray(jsonStr)
        if (array.length() >= 4) {
            val titles = array.getJSONArray(1)
            val descriptions = array.getJSONArray(2)
            for (i in 0 until titles.length()) {
                val title = titles.getString(i)
                val desc = if (i < descriptions.length()) descriptions.getString(i) else "Media entry"
                results.add(
                    SearchResultItem(
                        id = "wiki-${UUID.randomUUID().toString().take(8)}",
                        title = title,
                        category = filterCategory,
                        releaseYear = "2023",
                        creator = "Wikipedia Search",
                        genres = "General",
                        synopsis = desc.ifBlank { "Media result for $title." },
                        totalProgress = if (filterCategory == MediaType.MOVIE) 0 else 100,
                        thumbnailUrl = null,
                        backdropUrl = null,
                        defaultRating = 4.5f
                    )
                )
            }
        }
    }

    private fun httpGet(urlStr: String): String? {
        return try {
            val safeUrl = urlStr.replace("[", "%5B").replace("]", "%5D").replace(" ", "%20")
            val uri = java.net.URI(safeUrl)
            val conn = uri.toURL().openConnection() as HttpURLConnection
            conn.requestMethod = "GET"
            conn.connectTimeout = 7000
            conn.readTimeout = 7000
            conn.instanceFollowRedirects = true
            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36 MediaTracker/1.0")
            conn.setRequestProperty("Accept", "application/json, text/plain, */*")
            if (conn.responseCode in 200..299) {
                conn.inputStream.bufferedReader().use { it.readText() }
            } else null
        } catch (e: Exception) {
            null
        }
    }

    private fun httpPost(urlStr: String, jsonBody: String): String? {
        return try {
            val url = URL(urlStr)
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.connectTimeout = 7000
            conn.readTimeout = 7000
            conn.doOutput = true
            conn.setRequestProperty("Content-Type", "application/json")
            conn.setRequestProperty("Accept", "application/json")
            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) MediaTracker/1.0")
            conn.outputStream.use { os ->
                os.write(jsonBody.toByteArray(Charsets.UTF_8))
            }
            if (conn.responseCode in 200..299) {
                conn.inputStream.bufferedReader().use { it.readText() }
            } else null
        } catch (e: Exception) {
            null
        }
    }

    private fun httpPostWithHeaders(urlStr: String, body: String, headers: Map<String, String>): String? {
        return try {
            val url = URL(urlStr)
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.connectTimeout = 7000
            conn.readTimeout = 7000
            conn.doOutput = true
            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) MediaTracker/1.0")
            for ((k, v) in headers) {
                conn.setRequestProperty(k, v)
            }
            conn.outputStream.use { os ->
                os.write(body.toByteArray(Charsets.UTF_8))
            }
            if (conn.responseCode in 200..299) {
                conn.inputStream.bufferedReader().use { it.readText() }
            } else null
        } catch (e: Exception) {
            null
        }
    }

    fun getPopularRecommendations(): List<SearchResultItem> {
        return catalog.shuffled().take(6)
    }
}

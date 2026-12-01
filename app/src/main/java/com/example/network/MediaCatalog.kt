package com.example.network

import com.example.data.AlbumTrack
import com.example.data.MediaType
import com.example.data.SearchResultItem

/**
 * Curated local media catalog for instant fallback matches and popular recommendations.
 */
internal object MediaCatalog {
    val items: List<SearchResultItem> = listOf(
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
            synopsis = "Set on the desert planet Arrakis, Dune is the story of the boy Paul Atreides, heir to a noble family tasked with ruling an inhospitable world.",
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
            tracksData = AlbumTrack.toJsonArray(AlbumTrack.generateDefaultTracks(10, "The Dark Side of the Moon"))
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
            tracksData = AlbumTrack.toJsonArray(AlbumTrack.generateDefaultTracks(17, "Abbey Road"))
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
            tracksData = AlbumTrack.toJsonArray(AlbumTrack.generateDefaultTracks(9, "Thriller"))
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
            tracksData = AlbumTrack.toJsonArray(AlbumTrack.generateDefaultTracks(13, "Random Access Memories"))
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
            tracksData = AlbumTrack.toJsonArray(AlbumTrack.generateDefaultTracks(13, "Meteora"))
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
            tracksData = AlbumTrack.toJsonArray(AlbumTrack.generateDefaultTracks(12, "Hybrid Theory"))
        )
    )

    fun search(query: String, category: MediaType): List<SearchResultItem> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return emptyList()
        return items.filter { item ->
            item.category == category && (
                item.title.lowercase().contains(q) ||
                    (item.creator?.lowercase()?.contains(q) == true) ||
                    (item.genres?.lowercase()?.contains(q) == true)
                )
        }
    }
}

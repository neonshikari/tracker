# Tracker

Tracker is a native Android media journal for organizing movies, TV shows, games, books, comics, manga, anime, and music albums.

Library data is stored locally with Room. The app also supports online catalog search, visual poster and cover recognition, progress tracking, ratings, notes, favorites, collection statistics, themes, and CSV import/export.

## Features

- Track eight media categories: movies, TV shows, games, books, comics, manga, anime, and music
- Update status, progress, ratings, notes, and favorites
- Search TMDb, OMDb, Steam, IGDB, AniList, Hardcover, ComicVine, iTunes, and additional public catalogs
- Search for media by photographing or selecting a poster or cover
- Browse filtered collections and sort entries by title, rating, progress, or date
- View collection completion and consumption statistics
- Import and export the full library or individual categories as CSV
- Choose between multiple app themes
- Use local accounts for separate library access

## Requirements

- Android Studio with Android SDK 37
- JDK 17
- An Android device or emulator running Android 8.0 (API 24) or newer

## Getting started

1. Clone the repository:

   ```bash
   git clone https://github.com/neonshikari/tracker.git
   cd tracker
   ```

2. Copy the environment template:

   ```bash
   cp .env.example .env
   ```

3. Add API keys for the services you want to use, then open the project in Android Studio.

4. Build and run the `app` module on a device or emulator.

You can also build and install the debug APK from the command line:

```bash
./gradlew assembleDebug
./gradlew installDebug
```

The generated APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## API configuration

Tracker uses a `.env` file for API credentials. The following variables are supported:

| Variable | Service |
| --- | --- |
| `TMDB_API_KEY` | TMDb movie and TV metadata |
| `OMDB_API_KEY` | OMDb movie search |
| `COMICVINE_API_KEY` | ComicVine comics |
| `IGDB_CLIENT_ID` | IGDB video game search client ID |
| `IGDB_CLIENT_SECRET` | IGDB video game search client secret |
| `HARDCOVER_API_KEY` | Hardcover book search |

The app includes fallback and keyless catalog sources for some categories, so it can run without every credential configured. Do not commit `.env`; it is excluded by `.gitignore`.

## Data and CSV

Tracker stores its library in a local Room database on the device. Use **Settings > Import & Export** to:

- Export the entire library to one CSV file
- Export one category to CSV
- Export every populated category to a folder
- Import a CSV file with preview and upsert behavior

The app does not upload the local library to a remote service.

## Tech stack

- Kotlin
- Jetpack Compose and Material 3
- Room
- MVVM and `StateFlow`
- Coroutines
- OkHttp
- Coil
- ML Kit text recognition
- Gradle Kotlin DSL

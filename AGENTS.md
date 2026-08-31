# Project Context: Media Tracker
This is a native Android application built with Kotlin and Jetpack Compose. 

# 1. Architecture & State Management
- **Strict MVVM:** All business logic and UI state must live in ViewModels. Use `StateFlow` and `collectAsStateWithLifecycle()` for exposing state to Compose.
- **Unidirectional Data Flow (UDF):** UI components should only emit events (callbacks) upwards and receive state downwards. 
- **Single Source of Truth:** Use Room Database for local persistence as the absolute source of truth.

# 2. Dependency Management & Build System
- **Version Catalog:** All dependencies MUST be managed centrally in `gradle/libs.versions.toml`. When referencing TOML variables in Gradle scripts, strictly convert kebab-case to dot-notation (e.g., `libs.androidx.core.ktx`).
- **AGP Constraints [CRITICAL]:** Do NOT upgrade the Android Gradle Plugin (`agp`) version beyond `9.1.1` unless explicitly requested, as newer versions may break the host's internal Gradle wrapper compatibility.
- **KSP Alignment:** When updating Kotlin, ensure the Google KSP version is strictly aligned with the target Kotlin compiler version.

# 3. UI/UX & Compose Guidelines
- **Material Design 3:** Strictly adhere to M3 guidelines for spacing, typography, and color schemes (`MaterialTheme.colorScheme`).
- **Testability:** Apply `Modifier.testTag("snake_case_name")` to all interactive UI components (buttons, text fields, list items) to enable robust Robolectric/Roborazzi testing.
- **Responsiveness:** Never use hardcoded pixel widths/heights for layout structures. Prefer `fillMaxWidth()`, `weight()`, and adaptive layouts using Window Size Classes.
- **Edge-to-Edge:** Ensure the UI respects system window insets (status bars, navigation bars) using `Scaffold` and `WindowInsets`.

# 4. Agent Behavior & Editing Rules
- **Read Before Write:** ALWAYS call `view_file` on a target file before attempting to use `edit_file`. Never assume the structure of existing code.
- **Surgical Edits:** When modifying large files, use precise target strings rather than rewriting entire blocks or functions to minimize the risk of syntax malformations.
- **No Mock Data:** If I ask to build a feature, integrate the real Android APIs, Retrofit clients, or Room databases. Do not build "simulated" or fake UI shells unless explicitly instructed.
- **API Keys & Secrets:** Always use `.env` files mapped to `BuildConfig` variables for API keys. NEVER instruct the user to use `local.properties`.

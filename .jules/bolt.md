## 2024-08-30 - Memoization in Android Models

**Learning:** When adding caching/memoization fields to Room @Entity data classes to avoid recalculations in Jetpack Compose UI (like `MediaItem`), Room needs `@Ignore` on these transient properties so it doesn't attempt to map them to the database schema.

**Action:** Add `@Ignore` from `androidx.room.Ignore` to any transient, in-memory caching properties on Room entities.

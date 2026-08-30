# Palette's Journal
## 2024-10-24 - Accessibility on password toggles
**Learning:** Icon buttons toggling visibility (like passwords) are a common accessibility issue where they lack description for state changes.
**Action:** When finding `contentDescription = null` around `IconButton`, specifically evaluate if they toggle visual state that should be announced to screen readers.

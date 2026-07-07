# Chapter 18: Kotlin Flows & Reactive Streams

## Purpose & Theory
A standard suspending function returns a single value asynchronously. A **Flow** is a cold stream that emits multiple values sequentially over time.

---

## Cold Flows vs. Hot Flows
*   **Cold Flow (Flow):** Only executes when a terminal operator (like `collect`) is invoked. Used for database query streams.
*   **Hot Flow (StateFlow / SharedFlow):** Emits values even if no observers are active.
    *   **`StateFlow`:** Holds the current state (like a variable) and updates observers when values change. Always requires an initial value.
    *   **`SharedFlow`:** Emits one-off events (like a popup or navigation change) to active listeners.

---

## Project Integration: Preferences Stream
In [SettingsRepositoryImpl.kt](file:///run/media/brijesh/D/kotlin_projects/Dana/app/src/main/java/com/bm/dana/core/data/local/datastore/SettingsRepositoryImpl.kt), we expose preferences as a Flow:

```kotlin
override fun getUserPreferences(): Flow<UserPreferences> {
    return dataStore.data.map { preferences ->
        // Map preferences keys to UserPreferences model
    }
}
```

In [DanaInputMethodService.kt](file:///run/media/brijesh/D/kotlin_projects/Dana/app/src/main/java/com/bm/dana/keyboard/DanaInputMethodService.kt), we collect this flow to update the keyboard layout settings:
```kotlin
lifecycleScope.launch {
    settingsRepository.getUserPreferences().collect { prefs ->
        preferences = prefs
    }
}
```\n
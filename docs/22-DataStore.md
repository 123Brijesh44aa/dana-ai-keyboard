# Chapter 22: DataStore Settings Preferences

## Purpose & Theory
Traditional Android development used **SharedPreferences**, which executes synchronous, blocking disk writes on the UI thread. This can cause strict mode errors and dropped UI frames.
**Jetpack DataStore** replaces SharedPreferences. It uses Kotlin Coroutines and Flow to store data asynchronously, transactional, and safely.

---

## implementation details
We use Preferences DataStore in [SettingsRepositoryImpl.kt](file:///run/media/brijesh/D/kotlin_projects/Dana/app/src/main/java/com/bm/dana/core/data/local/datastore/SettingsRepositoryImpl.kt):

```kotlin
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "dana_settings")

override fun getUserPreferences(): Flow<UserPreferences> {
    return dataStore.data.map { preferences ->
        UserPreferences(
            vibrationFeedbackEnabled = preferences[PreferencesKeys.VIBRATION_ENABLED] ?: false,
            soundFeedbackEnabled = preferences[PreferencesKeys.SOUND_ENABLED] ?: false,
            keyboardTheme = preferences[PreferencesKeys.KEYBOARD_THEME] ?: "default",
            keyboardOpacity = preferences[PreferencesKeys.KEYBOARD_OPACITY] ?: 100
        )
    }
}
```

Updating preferences is non-blocking:
```kotlin
override suspend fun updateKeyboardOpacity(opacity: Int) {
    dataStore.edit { preferences ->
        preferences[PreferencesKeys.KEYBOARD_OPACITY] = opacity
    }
}
```\n
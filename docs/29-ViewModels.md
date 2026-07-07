# Chapter 29: ViewModels & State Holders

## Purpose & Theory
The **`ViewModel`** class stores and manages UI-related data so it survives configuration changes (like screen rotations).
Without a ViewModel, rotating the screen recreates the Activity, causing the app to lose user inputs or restart network requests.

---

## ViewModel Scope & Lifecycle
ViewModels remain in memory until the associated Activity finishes or the Fragment is detached:

```
Activity Created ---> ViewModel Created
     ||
Activity Rotated (Recreated) ---> ViewModel remains in memory! (Retained)
     ||
Activity Finished ---> ViewModel cleared (onCleared() invoked)
```

---

## Project Walkthrough: Settings Screen ViewModel
Let's trace [SettingsViewModel.kt](file:///run/media/brijesh/D/kotlin_projects/Dana/app/src/main/java/com/bm/dana/feature/settings/SettingsViewModel.kt):

```kotlin
@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    fun setHapticFeedbackEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateVibrationEnabled(enabled)
        }
    }
}
```
The Composable setting toggles call `setHapticFeedbackEnabled`, which launches a coroutine inside the ViewModel's scope to update our preferences on the disk.\n
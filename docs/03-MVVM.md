# Chapter 03: Model-View-ViewModel (MVVM) presentation pattern

## Purpose & Theory
The **MVVM (Model-View-ViewModel)** pattern separates state management and business flow from the layout rendering code:
1.  **View (Compose):** Renders UI based on state. Notifies ViewModel of events.
2.  **ViewModel (State Holder):** Exposes state streams and processes user input.
3.  **Model (Business Layer):** Repositories and local entities.

```
+------------+  UI Events   +---------------+  Requests   +-----------+
|    View    |------------->|   ViewModel   |------------>|   Model   |
| (Composables)             | (StateHolder) |             | (DataRepo)|
|            |<-------------|               |<------------|           |
+------------+  UI States   +---------------+  Responses  +-----------+
```

---

## Unidirectional Data Flow (UDF)
Dana enforces a strict **Unidirectional Data Flow (UDF)**:
*   **State flows DOWN:** The ViewModel creates a single State wrapper (`StateFlow<UiState>`) and emits it to Composables.
*   **Events flow UP:** Taps and scrolls trigger callbacks on the ViewModel.

---

## Code Walkthrough: History Screen MVVM Flow
Let's trace how the history screen implements this:

1.  **State Model ([HistoryUiState.kt](file:///run/media/brijesh/D/kotlin_projects/Dana/app/src/main/java/com/bm/dana/feature/history/HistoryViewModel.kt)):**
    ```kotlin
    data class HistoryUiState(
        val historyItems: List<SuggestionHistory> = emptyList(),
        val isLoading: Boolean = false,
        val errorMessage: String? = null
    )
    ```
2.  **ViewModel ([HistoryViewModel.kt](file:///run/media/brijesh/D/kotlin_projects/Dana/app/src/main/java/com/bm/dana/feature/history/HistoryViewModel.kt)):**
    ```kotlin
    @HiltViewModel
    class HistoryViewModel @Inject constructor(
        private val repository: SuggestionHistoryRepository
    ) : ViewModel() {
        private val _uiState = MutableStateFlow(HistoryUiState())
        val uiState = _uiState.asStateFlow()

        fun deleteHistoryItem(id: Long) {
            viewModelScope.launch {
                repository.deleteHistoryItem(id)
                loadHistory() // Refresh state
            }
        }
    }
    ```
3.  **View ([HistoryScreen.kt](file:///run/media/brijesh/D/kotlin_projects/Dana/app/src/main/java/com/bm/dana/feature/history/HistoryScreen.kt)):**
    ```kotlin
    @Composable
    fun HistoryScreen(viewModel: HistoryViewModel = hiltViewModel()) {
        val state by viewModel.uiState.collectAsStateWithLifecycle()
        // Render lists based on state.historyItems
    }
    ```

---

## Best Practices
*   Never pass Android framework classes (like `Context` or `View`) into ViewModels. This causes memory leaks if the ViewModel survives configuration changes.
*   Keep UI State data structures immutable (`val` instead of `var`).

---

## Exercises
*   Modify `HistoryViewModel` to support a filtering state, and check how it recomposes the history card list dynamically.\n
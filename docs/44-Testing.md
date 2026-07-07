# Chapter 44: Testing Suite Architecture

## Purpose & Theory
Testing ensures that modifications to the codebase do not break existing features.
In this project, we write:
*   **Unit Tests:** Verify individual business logic classes (like the Trie autocomplete engine) without Android framework dependencies.
*   **Instrumentation Tests:** Verify database queries (Room) or UI rendering on a physical device or emulator.

---

## Mocking Repositories in Tests
```kotlin
class FakeSuggestionHistoryRepository : SuggestionHistoryRepository {
    private val history = mutableListOf<SuggestionHistory>()
    override suspend fun insertHistoryItem(item: SuggestionHistory) {
        history.add(item)
    }
    override fun getAllHistoryFlow() = flow { emit(history) }
}
```
This fake repository can be fed into the `HistoryViewModel` to test it offline without needing a real database.\n
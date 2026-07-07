# Chapter 17: Kotlin Coroutines Architecture

## Purpose & Theory
In Java, running background tasks requires managing raw `Thread` pools or `AsyncTask` classes, which are complex and prone to memory leaks.
Kotlin **Coroutines** introduce **suspending functions**—lightweight, non-blocking operations that can be paused and resumed without blocking the UI thread.

---

## Dispatchers
*   **`Dispatchers.Main`:** Runs on the UI thread. Used for state modifications and UI updates.
*   **`Dispatchers.IO`:** Optimized for network requests, database transactions, and disk files reading.
*   **`Dispatchers.Default`:** Optimized for CPU-intensive work (like parsing huge JSON trees).

---

## Structured Concurrency
Dana uses `lifecycleScope` to bind coroutines to the lifecycle of the active keyboard window. If the user closes the keyboard, all active API requests are canceled automatically, saving network bandwidth and battery.

```kotlin
// Example cancellation inside handleKeyAction
is KeyType.Character -> {
    aiJob?.cancel() // Cancel previous loading suggestion if user keeps typing!
    inputConnection.commitText(keyAction.char, 1)
}
```\n
# Chapter 40: Battery & CPU Optimization

## Purpose & Theory
Virtual keyboards are active almost constantly as the user uses their device. If the keyboard consumes too much CPU or leaves network connections open in the background, it can significantly drain the device's battery.

---

## Battery Optimizations in Dana
*   **Structured Cancellation:** Active Gemini API calls are immediately canceled when the user closes the keyboard or starts typing a new word, avoiding redundant network tasks:
    ```kotlin
    is KeyType.Character -> {
        aiJob?.cancel() // Cancels the ongoing API task immediately
    }
    ```
*   **Avoiding Polling:** Dana uses push-based event streams (Kotlin `Flow`) instead of periodic polling to update states, keeping CPU usage to a minimum when idle.\n
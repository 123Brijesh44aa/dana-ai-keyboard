# Chapter 39: Memory Leak Optimization

## Purpose & Theory
A **memory leak** occurs when an application retains references to objects that are no longer needed, preventing the Garbage Collector (GC) from reclaiming their memory. Over time, memory leaks can cause the app to run out of memory and crash with an `OutOfMemoryError` (OOM).

---

## Common Memory Leaks in Android
*   **Retaining Activity Context:** Passing an Activity `Context` into static utility classes or singleton repositories keeps the entire activity hierarchy in memory even after it is closed.
*   *Solution:* Always use `context.applicationContext` inside repositories and singletons.
*   **Uncanceled Coroutines:** Launching a coroutine in a global scope (`GlobalScope`) that references UI elements can leak the views if the coroutine continues running in the background after the screen is dismissed.
*   *Solution:* Bind all coroutines to standard lifecycle scopes (`viewModelScope` or `lifecycleScope`).\n
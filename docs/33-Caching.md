# Chapter 33: Memory & Disk Caching System

## Purpose & Theory
Querying Gemini API for writing suggestions takes time and consumes API quota. If the user repeatedly types the same sentence (e.g. *"I has a question"*), calling the cloud service each time is redundant.
Dana implements an in-memory **LRU (Least Recently Used) Cache** with a **TTL (Time To Live)** expiry limit to solve this.

---

## LRU Cache with TTL Flow
1.  **Request:** Check if the prompt text exists in the cache map.
2.  **Hit:** If present, verify that the entry has not expired:
    ```kotlin
    val isExpired = System.currentTimeMillis() - cachedItem.timestamp > TTL_MS
    ```
    If valid, return the cached suggestion instantly.
3.  **Miss / Expired:** Query the Gemini API, save the new response in the cache, and remove the oldest entries if the cache exceeds its capacity.

---

## Implementation in Dana
The cache logic is encapsulated inside `GeminiProvider.kt`:

```kotlin
private val cache = Collections.synchronizedMap(LinkedHashMap<String, CacheEntry>(20, 0.75f, true))

// 'true' inside LinkedHashMap constructor configures access-order.
// Access-order automatically moves accessed items to the end of the map.
// The oldest accessed item remains at the head, making it easy to remove when capacity is exceeded.
```\n
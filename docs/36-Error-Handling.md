# Chapter 36: Error Handling Architecture

## Purpose & Theory
Mobile apps operate in unstable network environments. If a network request fails, the app must handle the error gracefully without freezing the UI or crashing the process.

---

## Categorized Error States
In Dana, network responses are wrapped in a `ProviderResult` sealed hierarchy:

```kotlin
sealed class ProviderResult {
    data class Success(val suggestions: List<String>) : ProviderResult()
    data class Failure(val type: ErrorType, val message: String) : ProviderResult()
}

enum class ErrorType {
    NETWORK_TIMEOUT,
    QUOTA_EXHAUSTED, // HTTP 429
    INVALID_API_KEY,
    SERVER_ERROR,
    UNKNOWN
}
```

This allows the presenter layer to display user-friendly error messages (e.g., *"Please check your internet connection"* on network timeout) instead of raw stack traces.\n
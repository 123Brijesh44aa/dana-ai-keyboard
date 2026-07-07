# Chapter 15: Gemini Model Fallback Strategy

## Purpose & Theory
Cloud services can fail due to network timeouts, server outages, or rate-limiting (HTTP 429 quota exhaustion).
A production-grade app must handle these gracefully. Dana implements a **Model Fallback Strategy**:
*   Primary Model: `gemini-2.5-flash` (fast, lightweight, cost-effective).
*   Fallback Model: `gemini-2.5-pro` (more complex, higher limits, fallback backup).

---

## Project Flow Chart
```
User Requests suggestion
         ||
         \/
Try calling "gemini-2.5-flash"
         ||
         +=======> Success => Display results
         ||
         +=======> Failure (Network timeout / Quota Limit)
                   ||
                   \/
         Try calling "gemini-2.5-pro"
                   ||
                   +=======> Success => Display results
                   ||
                   +=======> Failure => Display User-friendly Error Alert
```

---

## Implementation Walkthrough
The fallback logic is implemented inside `GeminiProvider.kt`:

```kotlin
suspend fun fetchSuggestion(prompt: String): ProviderResult {
    // 1. Try Flash model
    val flashResult = apiService.callModel("gemini-2.5-flash", prompt)
    if (flashResult is Success) return flashResult

    // 2. Fallback to Pro model on failure
    val proResult = apiService.callModel("gemini-2.5-pro", prompt)
    return proResult
}
```

This failover is transparent to the user, ensuring the suggestion bar continues working even during primary server glitches.\n
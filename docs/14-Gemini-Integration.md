# Chapter 14: Gemini API Core Integration

## Purpose & Architecture
The **Gemini API** is Google's cloud service for Large Language Models. In this project, we query Gemini to process user text and return style suggestions (Grammar checks, professional tone rewrites, casual formatting).

---

## Interfacing with Gemini
Let's examine how [GeminiApiService.kt](file:///run/media/brijesh/D/kotlin_projects/Dana/app/src/main/java/com/bm/dana/feature/ai/provider/GeminiApiService.kt) connects to the API:

```kotlin
interface GeminiApiService {
    @POST("v1beta/models/{model}:generateContent")
    suspend fun generateContent(
        @Path("model") model: String,
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}
```

---

## Data Models
We map the JSON request body using Kotlin Serialization:
```kotlin
@Serializable
data class GeminiRequest(val contents: List<Content>)

@Serializable
data class Content(val parts: List<Part>)

@Serializable
data class Part(val text: String)
```

This constructs the JSON payload structured as:
```json
{
  "contents": [
    {
      "parts": [
        {
          "text": "Your prompt text here"
        }
      ]
    }
  ]
}
```\n
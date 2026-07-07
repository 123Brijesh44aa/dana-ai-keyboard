# Chapter 25: Retrofit API Client

## Purpose & Theory
**Retrofit** is type-safe HTTP client builder for Android and Java. It abstracts the boilerplate code required to create, configure, and parse connection outputs.

---

## Retrofit Setup in Dana
The client is declared in [AppModule.kt](file:///run/media/brijesh/D/kotlin_projects/Dana/app/src/main/java/com/bm/dana/core/di/AppModule.kt):

```kotlin
@Provides
@Singleton
fun provideGeminiApiService(okHttpClient: OkHttpClient): GeminiApiService {
    val json = Json { ignoreUnknownKeys = true }
    return Retrofit.Builder()
        .baseUrl("https://generativelanguage.googleapis.com/")
        .client(okHttpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(GeminiApiService::class.java)
}
```

---

## Suspending Network Requests
Because Retrofit fully supports Kotlin coroutines, functions are defined with the `suspend` keyword:
```kotlin
suspend fun generateContent(...): GeminiResponse
```
This suspends execution asynchronously on a background worker thread and resumes once the HTTP socket transaction finishes, avoiding any blocks to the Android main thread.\n
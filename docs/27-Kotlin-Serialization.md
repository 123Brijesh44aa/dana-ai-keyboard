# Chapter 27: Kotlin Serialization

## Purpose & Theory
**Kotlin Serialization** is a compiler-plugin based JSON parser built by JetBrains. Unlike reflection-based parsers (like Gson), Kotlin Serialization generates parsing code at compile time, improving execution speed and reducing APK size.

---

## Mappings in the Gemini SDK API
To map response nodes from Gemini, models are annotated with `@Serializable`:

```kotlin
@Serializable
data class GeminiResponse(val candidates: List<Candidate>)

@Serializable
data class Candidate(val content: ResponseContent)

@Serializable
data class ResponseContent(val parts: List<ResponsePart>)

@Serializable
data class ResponsePart(val text: String)
```

---

## Compiler Safety
If a response contains a null value for a property not marked as nullable (e.g. `val text: String` instead of `val text: String?`), the parser throws a compile-safe validation error during deserialization, avoiding unexpected runtime crashes.\n
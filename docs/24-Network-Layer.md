# Chapter 24: Core Network Architecture

## Purpose & Theory
The Network layer manages the app's communications with remote services. 
In a mobile application, network requests must handle poor connectivity, offline states, and server timeouts without crashing or locking the UI.

---

## OkHttp, Retrofit, & API Service Flow
In Dana, we coordinate dependencies inside our DI Graph:
1.  **OkHttp:** The underlying client handling sockets, connections pooling, headers, and request logging.
2.  **Retrofit:** Converts Java/Kotlin interfaces into HTTP queries.
3.  **Gemini API Service:** The implementation endpoint.

```
       +-----------------------+
       |   GeminiProvider      |
       +-----------++----------+
                   || (Call fetchSuggestion)
                   \/
       +-----------++----------+
       |   GeminiApiService    | (Retrofit Interface)
       +-----------++----------+
                   ||
                   \/
       +-----------++----------+
       |     OkHttpClient      | (Intercepts, Logs, Executes Call)
       +-----------++----------+
                   ||
                   \/
       +-----------++----------+
       |     Google Servers    |
       +-----------------------+
```\n
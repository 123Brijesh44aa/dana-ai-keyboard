# Chapter 26: OkHttp Client & Interceptors

## Purpose & Theory
**OkHttp** is the underlying network execution engine. It manages connection pooling (minimizing latency), handles transparent GZIP compression, and recovers from common connection failures.

---

## Interceptors
Interceptors are powerful mechanisms that can monitor, modify, and retry outgoing requests and incoming responses.

```
Outgoing Request ---> [ Logger Interceptor ] ---> [ Header Interceptor ] ---> Remote Server
                                                                                    |
Incoming Response <-- [ Logger Interceptor ] <--------------------------------------+
```

---

## OkHttp Custom Setup in Dana
Our HTTP configuration is defined inside `AppModule.kt`:

```kotlin
@Provides
@Singleton
fun provideOkHttpClient(): OkHttpClient {
    return OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        })
        .build()
}
```
This logs request headers, query parameters, payloads, and response times in standard developer logcats.\n
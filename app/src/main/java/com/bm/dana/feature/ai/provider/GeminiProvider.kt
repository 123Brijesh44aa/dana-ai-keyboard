package com.bm.dana.feature.ai.provider

import com.bm.dana.core.domain.model.ProviderResult
import com.bm.dana.core.domain.model.ai.GeminiRequest
import com.bm.dana.core.domain.model.ai.GeminiResponse
import com.bm.dana.core.domain.repository.ApiKeyRepository
import com.bm.dana.core.domain.repository.SettingsRepository
import com.bm.dana.feature.ai.prompt.GeminiPromptBuilder
import com.bm.dana.feature.dev.DevToolsStats
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import timber.log.Timber
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GeminiProvider @Inject constructor(
    private val apiKeyRepository: ApiKeyRepository,
    private val settingsRepository: SettingsRepository,
    okHttpClient: OkHttpClient,
    private val json: Json
) {

    private val api: GeminiApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://generativelanguage.googleapis.com/")
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(GeminiApiService::class.java)
    }

    data class CacheEntry(
        val suggestions: List<String>,
        val modelUsed: String,
        val latencyMs: Long,
        val createdAt: Long
    )

    // Thread-safe query caching layer limiting cache to 20 requests and 5-min TTL
    private val queryCache = LinkedHashMap<String, CacheEntry>(20, 0.75f, true)
    private val cacheLock = Any()

    companion object {
        val GEMINI_MODELS = listOf(
            "gemini-2.5-flash",
            "gemini-3.5-flash",
            "gemini-3-flash",
            "gemini-3.1-flash-lite",
            "gemini-2.5-flash-lite",
            "gemini-2-flash",
            "gemini-2-flash-lite"
        )
        private const val COOLDOWN_DURATION_MS = 10 * 60 * 1000L // 10 minutes
        private const val CACHE_EXPIRY_MS = 5 * 60 * 1000L // 5 minutes
        private const val MAX_CACHE_SIZE = 20
    }

    // In-memory model cooldown tracking
    private val modelCooldowns = ConcurrentHashMap<String, Long>()

    fun clearCache() {
        synchronized(cacheLock) {
            queryCache.clear()
        }
    }

    fun getCacheSize(): Int {
        return synchronized(cacheLock) {
            queryCache.size
        }
    }

    suspend fun improveText(request: GeminiRequest): ProviderResult<GeminiResponse> {
        DevToolsStats.incrementRequestCount()

        val apiKey = apiKeyRepository.getGeminiApiKey()
        if (apiKey.isNullOrBlank()) {
            val exMsg = "Gemini API Key is missing"
            DevToolsStats.recordError(exMsg)
            return ProviderResult.Failure(Exception(exMsg))
        }

        val prefs = settingsRepository.getUserPreferences().first()
        val numSuggestions = prefs.numSuggestions

        // Query cache check
        val cacheKey = "${request.inputText.trim()}|${request.suggestionMode.name}|${prefs.language}"
        synchronized(cacheLock) {
            val cached = queryCache[cacheKey]
            if (cached != null) {
                if (System.currentTimeMillis() - cached.createdAt < CACHE_EXPIRY_MS) {
                    DevToolsStats.incrementCacheHitCount()
                    DevToolsStats.recordSuccess(cached.modelUsed, 0L)
                    Timber.i("Query resolved from cache memory instantly: %s", cacheKey)
                    return ProviderResult.Success(
                        GeminiResponse(
                            originalText = request.inputText,
                            improvedSuggestions = cached.suggestions,
                            latencyMs = 0L,
                            modelUsed = cached.modelUsed
                        )
                    )
                } else {
                    queryCache.remove(cacheKey)
                }
            }
        }

        val prompt = if (request.customInstruction != null) {
            GeminiPromptBuilder.buildCustomPrompt(
                text = request.inputText,
                instruction = request.customInstruction,
                language = prefs.language,
                numSuggestions = numSuggestions
            )
        } else {
            GeminiPromptBuilder.buildPrompt(
                text = request.inputText,
                mode = request.suggestionMode,
                tone = request.writingTone,
                language = prefs.language,
                numSuggestions = numSuggestions
            )
        }
        val apiRequest = GeminiApiRequest(
            contents = listOf(
                GeminiApiContent(
                    parts = listOf(GeminiApiPart(text = prompt))
                )
            )
        )

        val now = System.currentTimeMillis()
        var candidateModels = GEMINI_MODELS.filter { model ->
            val cooldownExpiry = modelCooldowns[model] ?: 0L
            now >= cooldownExpiry
        }
        if (candidateModels.isEmpty()) {
            candidateModels = GEMINI_MODELS
        }

        var lastException: Exception? = null
        var isFallback = false

        for (model in candidateModels) {
            if (isFallback) {
                DevToolsStats.incrementFallbackCount()
            }
            Timber.i("Selected model for generation: %s", model)
            val startTime = System.currentTimeMillis()
            try {
                val response = api.generateContent(model, apiKey, apiRequest)
                val output = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                if (!output.isNullOrBlank()) {
                    val latency = System.currentTimeMillis() - startTime
                    val suggestions = parseSuggestions(output, request.inputText, numSuggestions)
                    Timber.i("Successfully generated %d suggestions using model %s in %d ms", suggestions.size, model, latency)

                    // Write cache entry safely
                    synchronized(cacheLock) {
                        val nowTime = System.currentTimeMillis()
                        // Filter out stale cache entries
                        val it = queryCache.entries.iterator()
                        while (it.hasNext()) {
                            val entry = it.next()
                            if (nowTime - entry.value.createdAt >= CACHE_EXPIRY_MS) {
                                it.remove()
                            }
                        }
                        // Remove eldest to constrain size
                        if (queryCache.size >= MAX_CACHE_SIZE) {
                            val eldest = queryCache.keys.firstOrNull()
                            if (eldest != null) queryCache.remove(eldest)
                        }
                        queryCache[cacheKey] = CacheEntry(
                            suggestions = suggestions,
                            modelUsed = model,
                            latencyMs = latency,
                            createdAt = nowTime
                        )
                    }

                    DevToolsStats.recordSuccess(model, latency)
                    return ProviderResult.Success(
                        GeminiResponse(
                            originalText = request.inputText,
                            improvedSuggestions = suggestions,
                            latencyMs = latency,
                            modelUsed = model
                        )
                    )
                } else {
                    val ex = Exception("Empty response from model $model")
                    Timber.w("Model %s returned empty response. Fallback to next model.", model)
                    lastException = ex
                }
            } catch (e: retrofit2.HttpException) {
                val code = e.code()
                lastException = e
                val isRateLimit = (code == 429)
                Timber.w(e, "Model %s failed with HTTP %d. Rate limit: %b. Fallback to next model.", model, code, isRateLimit)
                
                if (isRateLimit || code >= 500) {
                    modelCooldowns[model] = System.currentTimeMillis() + COOLDOWN_DURATION_MS
                    Timber.w("Marked model %s on cooldown for 10 minutes.", model)
                }
            } catch (e: Exception) {
                Timber.w(e, "Model %s failed due to connection error. Fallback to next model.", model)
                lastException = e
            }
            isFallback = true
        }

        val finalEx = lastException ?: Exception("All Gemini models failed")
        DevToolsStats.recordError(finalEx.localizedMessage ?: "Unknown API Error")
        return ProviderResult.Failure(finalEx)
    }

    private fun parseSuggestions(
        output: String,
        originalText: String,
        numSuggestions: Int
    ): List<String> {
        val lines = output.lines().map { it.trim() }.filter { it.isNotEmpty() }
        val parsed = mutableListOf<String>()
        for (line in lines) {
            val match = Regex("""^\d+\.\s*(.*)""").find(line)
            if (match != null) {
                parsed.add(match.groupValues[1].trim())
            }
        }

        return when {
            parsed.size >= numSuggestions -> parsed.take(numSuggestions)
            parsed.size > 0 -> {
                val result = mutableListOf<String>()
                result.addAll(parsed)
                while (result.size < numSuggestions) {
                    result.add(parsed.first())
                }
                result
            }
            else -> {
                val cleanRaw = output.trim()
                List(numSuggestions) { cleanRaw }
            }
        }
    }

    suspend fun testConnectionWithKey(apiKey: String): ProviderResult<Unit> {
        val testRequest = GeminiApiRequest(
            contents = listOf(GeminiApiContent(parts = listOf(GeminiApiPart(text = "Hello"))))
        )

        val primaryModel = GEMINI_MODELS.first()
        return try {
            api.generateContent(primaryModel, apiKey, testRequest)
            ProviderResult.Success(Unit)
        } catch (e: retrofit2.HttpException) {
            val code = e.code()
            val errorMsg = when (code) {
                400, 401, 403 -> "Invalid Key"
                429 -> "Rate Limited"
                else -> "Unavailable (HTTP $code)"
            }
            ProviderResult.Failure(Exception(errorMsg))
        } catch (e: Exception) {
            ProviderResult.Failure(Exception("Unavailable"))
        }
    }
}

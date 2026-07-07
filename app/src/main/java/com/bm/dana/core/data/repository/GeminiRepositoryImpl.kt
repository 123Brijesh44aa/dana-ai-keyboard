package com.bm.dana.core.data.repository

import com.bm.dana.core.domain.model.ProviderResult
import com.bm.dana.core.domain.model.ai.GeminiRequest
import com.bm.dana.core.domain.model.ai.GeminiResponse
import com.bm.dana.core.domain.repository.GeminiRepository
import com.bm.dana.feature.ai.provider.GeminiProvider
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GeminiRepositoryImpl @Inject constructor(
    private val geminiProvider: GeminiProvider
) : GeminiRepository {
    override suspend fun getSuggestion(request: GeminiRequest): ProviderResult<GeminiResponse> {
        return geminiProvider.improveText(request)
    }

    override suspend fun testConnection(apiKey: String): ProviderResult<Unit> {
        return geminiProvider.testConnectionWithKey(apiKey)
    }
}

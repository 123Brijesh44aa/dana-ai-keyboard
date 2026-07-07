package com.bm.dana.core.domain.repository

import com.bm.dana.core.domain.model.ProviderResult
import com.bm.dana.core.domain.model.ai.GeminiRequest
import com.bm.dana.core.domain.model.ai.GeminiResponse

interface GeminiRepository {
    suspend fun getSuggestion(request: GeminiRequest): ProviderResult<GeminiResponse>
    suspend fun testConnection(apiKey: String): ProviderResult<Unit>
}

package com.bm.dana.feature.ai.provider

import kotlinx.serialization.Serializable
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

@Serializable
data class GeminiApiRequest(
    val contents: List<GeminiApiContent>
)

@Serializable
data class GeminiApiContent(
    val parts: List<GeminiApiPart>
)

@Serializable
data class GeminiApiPart(
    val text: String
)

@Serializable
data class GeminiApiResponse(
    val candidates: List<GeminiApiCandidate>? = null
)

@Serializable
data class GeminiApiCandidate(
    val content: GeminiApiContent? = null
)

interface GeminiApiService {
    @POST("v1beta/models/{model}:generateContent")
    suspend fun generateContent(
        @Path("model") model: String,
        @Query("key") apiKey: String,
        @Body request: GeminiApiRequest
    ): GeminiApiResponse
}

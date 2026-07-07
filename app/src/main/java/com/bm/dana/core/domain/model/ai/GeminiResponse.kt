package com.bm.dana.core.domain.model.ai

data class GeminiResponse(
    val originalText: String,
    val improvedSuggestions: List<String>,
    val latencyMs: Long,
    val modelUsed: String = "gemini-2.5-flash"
) {
    val improvedText: String
        get() = improvedSuggestions.firstOrNull() ?: ""
}

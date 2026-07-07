package com.bm.dana.core.domain.model

data class Suggestion(
    val originalText: String,
    val improvedText: String,
    val description: String,
    val mode: SuggestionMode,
    val type: SuggestionType,
    val confidence: Float = 1.0f
)

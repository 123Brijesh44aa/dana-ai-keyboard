package com.bm.dana.core.domain.model

data class SuggestionHistory(
    val id: Long,
    val originalText: String,
    val improvedText: String,
    val mode: String,
    val provider: String,
    val createdAt: Long,
    val isFavorite: Boolean = false
)

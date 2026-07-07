package com.bm.dana.core.domain.model.ai

import com.bm.dana.core.domain.model.SuggestionMode
import com.bm.dana.core.domain.model.WritingTone

data class GeminiRequest(
    val inputText: String,
    val suggestionMode: SuggestionMode,
    val language: String,
    val writingTone: WritingTone = WritingTone.DEFAULT,
    val customInstruction: String? = null
)

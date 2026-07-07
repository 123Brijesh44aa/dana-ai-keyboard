package com.bm.dana.feature.ai.prompt

import com.bm.dana.core.domain.model.SuggestionMode
import com.bm.dana.core.domain.model.WritingTone

object GeminiPromptBuilder {
    fun buildPrompt(
        text: String,
        mode: SuggestionMode,
        tone: WritingTone,
        language: String,
        numSuggestions: Int = 3
    ): String {
        val modeInstruction = when (mode) {
            SuggestionMode.GRAMMAR, SuggestionMode.GRAMMAR_CORRECTION, SuggestionMode.FIX_SPELLING, SuggestionMode.FIX_PUNCTUATION ->
                "Correct any grammar, spelling, or punctuation errors in the text, keeping the original wording as close as possible."
            SuggestionMode.IMPROVE_ENGLISH, SuggestionMode.ENGLISH_CORRECTION, SuggestionMode.IMPROVE_WRITING ->
                "Improve the English language quality, making it sound fluent, clear, and natural."
            SuggestionMode.REWRITE ->
                "Rewrite the text completely to improve flow and expression while preserving the original core meaning."
            SuggestionMode.FORMAL ->
                "Rewrite the text in a formal, respectful, and elegant tone suitable for official correspondence."
            SuggestionMode.PROFESSIONAL, SuggestionMode.BUSINESS ->
                "Rewrite the text in a highly professional, business-appropriate, and competent manner."
            SuggestionMode.FRIENDLY ->
                "Rewrite the text to sound warm, friendly, positive, and approachable."
            SuggestionMode.CASUAL ->
                "Rewrite the text in a casual, relaxed, and informal tone."
            SuggestionMode.ACADEMIC ->
                "Rewrite the text in an academic, scholarly, and objective tone, using appropriate syntax and terminology."
            SuggestionMode.SIMPLE_ENGLISH ->
                "Simplify the text so it is easy to understand, using basic vocabulary and straightforward sentence structures."
            SuggestionMode.NATURAL, SuggestionMode.MORE_NATURAL ->
                "Rewrite the text to sound natural, smooth, and conversational."
            SuggestionMode.CONFIDENT ->
                "Rewrite the text to sound assertive, confident, and direct, avoiding tentative language."
            SuggestionMode.POLITE ->
                "Rewrite the text to sound exceptionally polite, courteous, and diplomatic."
            SuggestionMode.CONCISE ->
                "Make the text brief and concise, eliminating fluff while retaining all information."
            SuggestionMode.SHORTER ->
                "Shorten the text significantly, capturing only the key message."
            SuggestionMode.LONGER ->
                "Elaborate on the text, adding relevant detail and context."
            SuggestionMode.EXPLAIN ->
                "Explain the meaning of the text clearly, or explain the topic mentioned in the text."
            SuggestionMode.SIMPLIFY ->
                "Simplify the logic and language of the text to make it extremely clear."
            SuggestionMode.CONTINUE_WRITING ->
                "Continue writing the next logical sentences based on the context of the provided text."
            SuggestionMode.AMERICAN_ENGLISH ->
                "Translate or adapt the text to standard American English expressions and spelling."
            SuggestionMode.BRITISH_ENGLISH ->
                "Translate or adapt the text to standard British English expressions and spelling."
        }

        val toneInstruction = when (tone) {
            WritingTone.FRIENDLY -> "Ensure the tone is warm and friendly."
            WritingTone.CASUAL -> "Ensure the tone is informal and relaxed."
            WritingTone.FORMAL -> "Ensure the tone is formal and polite."
            WritingTone.PROFESSIONAL -> "Ensure the tone is professional."
            else -> ""
        }

        // Add language dialect guidance
        val languageGuidance = when (language) {
            "en-GB" -> "Adhere strictly to standard British English spelling rules (e.g., color->colour, organize->organise) and idioms."
            "en-IN" -> "Use Indian English syntax, standard terminology, spelling, and expressions where appropriate."
            else -> "Adhere strictly to standard American English spelling rules (e.g., colour->color, organise->organize) and idioms."
        }

        return """
            You are an expert writing assistant.
            Task: $modeInstruction
            $toneInstruction
            Dialect: $languageGuidance
            
            Original Text: "$text"
            
            Provide exactly $numSuggestions different high-quality options/rewrites for the task.
            Format your response exactly like this:
            1. [First Option]
            2. [Second Option]
            3. [Third Option]
            
            Do NOT wrap options in quotes, do NOT include explanations, and do NOT include any introductory or concluding sentences. Only reply with the direct numbered options.
        """.trimIndent()
    }

    fun buildCustomPrompt(text: String, instruction: String, language: String, numSuggestions: Int = 3): String {
        val languageGuidance = when (language) {
            "en-GB" -> "Use standard British English spelling and idioms."
            "en-IN" -> "Use Indian English spelling and idioms."
            else -> "Use standard American English spelling and idioms."
        }

        return """
            You are an expert writing assistant.
            Custom Instruction: $instruction
            Dialect: $languageGuidance
            
            Original Text: "$text"
            
            Provide exactly $numSuggestions different high-quality options/rewrites matching the custom instruction.
            Format your response exactly like this:
            1. [First Option]
            2. [Second Option]
            3. [Third Option]
            
            Do NOT wrap options in quotes, do NOT include explanations, and do NOT include any introductory or concluding sentences. Only reply with the direct numbered options.
        """.trimIndent()
    }
}

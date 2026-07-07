package com.bm.dana.core.domain.model

enum class SuggestionMode(val displayName: String) {
    GRAMMAR("Grammar"),
    IMPROVE_ENGLISH("Improve English"),
    REWRITE("Rewrite"),
    FORMAL("Formal"),
    PROFESSIONAL("Professional"),
    FRIENDLY("Friendly"),
    CASUAL("Casual"),
    ACADEMIC("Academic"),
    BUSINESS("Business"),
    SIMPLE_ENGLISH("Simple English"),
    NATURAL("Natural"),
    CONFIDENT("Confident"),
    POLITE("Polite"),
    CONCISE("Concise"),
    SHORTER("Shorter"),
    LONGER("Longer"),
    EXPLAIN("Explain"),
    SIMPLIFY("Simplify"),
    CONTINUE_WRITING("Continue Writing"),

    // Existing modes for backwards compatibility
    GRAMMAR_CORRECTION("Grammar Correction"),
    ENGLISH_CORRECTION("English Correction"),
    IMPROVE_WRITING("Improve Writing"),
    MORE_NATURAL("More Natural"),
    AMERICAN_ENGLISH("American English"),
    BRITISH_ENGLISH("British English"),
    FIX_SPELLING("Fix Spelling"),
    FIX_PUNCTUATION("Fix Punctuation");

    companion object {
        fun fromString(value: String): SuggestionMode {
            return entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: GRAMMAR
        }
    }
}

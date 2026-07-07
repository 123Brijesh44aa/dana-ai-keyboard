package com.bm.dana.feature.keyboard.layout

import com.bm.dana.core.domain.model.SuggestionMode

sealed class KeyType {
    data class Character(val char: String) : KeyType()
    object Shift : KeyType()
    object Backspace : KeyType()
    object Space : KeyType()
    object Enter : KeyType()
    object ModeSwitch : KeyType() // ABC <-> 123/?
    object Settings : KeyType()
    object EmojiPlaceholder : KeyType()
    object LanguagePlaceholder : KeyType()
    object VoicePlaceholder : KeyType()
    object ClipboardPlaceholder : KeyType()
    object AiPlaceholder : KeyType()
    
    // AI suggestion actions
    data class TriggerSuggestion(val mode: SuggestionMode) : KeyType()
    data class ApplySuggestion(val original: String, val improved: String, val mode: SuggestionMode) : KeyType()
    object DismissSuggestion : KeyType()
    data class RegenerateSuggestion(val mode: SuggestionMode) : KeyType()
    object ToggleAiMode : KeyType()
    
    // Phase 4 action keys
    object Undo : KeyType()
    object Redo : KeyType()
    data class SelectSuggestionIndex(val index: Int) : KeyType()
    object ToggleTonesPanel : KeyType()
    data class LocalSuggestion(val text: String) : KeyType()
}

object KeyboardLayout {
    val qwertyRows = listOf(
        listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"),
        listOf("a", "s", "d", "f", "g", "h", "j", "k", "l"),
        listOf("z", "x", "c", "v", "b", "n", "m")
    )

    val symbolRows = listOf(
        listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0"),
        listOf("@", "#", "$", "%", "&", "*", "-", "+", "=", "_"),
        listOf("(", ")", "\"", "'", ":", ";", "/", "\\", "?", "!")
    )
}

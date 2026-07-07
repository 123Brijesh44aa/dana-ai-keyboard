package com.bm.dana.feature.keyboard.state

import com.bm.dana.core.domain.model.SuggestionMode

enum class ShiftState {
    LOWERCASE,
    SHIFTED,
    CAPS_LOCK
}

data class KeyboardUiState(
    val keyboardHeight: String = "normal", // "compact", "normal", "large"
    val isSymbolMode: Boolean = false,
    val shiftState: ShiftState = ShiftState.LOWERCASE,
    val keyPreviewEnabled: Boolean = true,
    val keyboardTheme: String = "default",
    
    // AI suggestions state
    val showAiPanel: Boolean = false,
    val aiInputText: String = "",
    val aiResponseText: String = "",
    val aiIsLoading: Boolean = false,
    val aiError: String? = null,
    val aiLatencyMs: Long = 0L,
    val aiMode: SuggestionMode? = null,
    val aiModelName: String = "",
    
    // Phase 4 enhancements
    val aiSuggestions: List<String> = emptyList(),
    val activeSuggestionIndex: Int = 0,
    val selectionActive: Boolean = false,
    val showTonesPanel: Boolean = false,

    // Phase 5 theme variables
    val accentColor: String = "#6750A4",
    val keyCornerRadiusDp: Int = 6,
    val keyElevationDp: Int = 1,
    val keyFontSizeSp: Int = 18,
    
    // Keyboard Transparency / Opacity (30 to 100)
    val keyboardOpacity: Int = 100,

    // Feedback configurations
    val soundFeedbackEnabled: Boolean = false,
    val vibrationFeedbackEnabled: Boolean = false,
    
    // Emoji & Clipboard Keyboard Panels
    val showEmojiPanel: Boolean = false,
    val showClipboardPanel: Boolean = false,
    
    // Copied Clipboard Pins List
    val clipboardItems: List<String> = emptyList(),
    
    // Offline Auto-complete predictions
    val localSuggestions: List<String> = emptyList()
)

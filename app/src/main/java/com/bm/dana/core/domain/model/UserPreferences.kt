package com.bm.dana.core.domain.model

data class UserPreferences(
    val themeMode: String, // "system", "light", "dark"
    val dynamicColorsEnabled: Boolean,
    val language: String, // "en-US", "en-GB", etc.
    val suggestionHistoryEnabled: Boolean,
    val autoSuggestionsEnabled: Boolean,
    val keyboardTheme: String, // "default", "material_dark", "material_light", "gradient"
    val suggestionStyle: String, // "inline", "toolbar", "popup"
    val keyPreviewEnabled: Boolean,
    val soundFeedbackEnabled: Boolean,
    val vibrationFeedbackEnabled: Boolean,
    val keyboardHeight: String, // "compact", "normal", "large"
    val autoCapitalizationEnabled: Boolean,
    
    // Phase 4 settings
    val autoSuggestDelayMs: Int = 700,
    val defaultWritingMode: String = "Grammar",
    val numSuggestions: Int = 3,
    val historyLimit: Int = 100,

    // Phase 5 customizable themes
    val accentColor: String = "#6750A4",
    val keyCornerRadiusDp: Int = 6,
    val keyElevationDp: Int = 1,
    val keyFontSizeSp: Int = 18,
    
    // Keyboard Transparency / Opacity (30 to 100)
    val keyboardOpacity: Int = 100
)

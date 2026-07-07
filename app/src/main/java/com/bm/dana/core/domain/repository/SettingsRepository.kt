package com.bm.dana.core.domain.repository

import com.bm.dana.core.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun getUserPreferences(): Flow<UserPreferences>
    suspend fun updateThemeMode(themeMode: String)
    suspend fun updateDynamicColorsEnabled(enabled: Boolean)
    suspend fun updateLanguage(language: String)
    suspend fun updateSuggestionHistoryEnabled(enabled: Boolean)
    suspend fun updateAutoSuggestionsEnabled(enabled: Boolean)
    suspend fun updateKeyboardTheme(theme: String)
    suspend fun updateSuggestionStyle(style: String)
    suspend fun updateKeyPreviewEnabled(enabled: Boolean)
    suspend fun updateSoundFeedbackEnabled(enabled: Boolean)
    suspend fun updateVibrationFeedbackEnabled(enabled: Boolean)
    suspend fun updateKeyboardHeight(height: String)
    suspend fun updateAutoCapitalizationEnabled(enabled: Boolean)
    
    // Phase 4 additions
    suspend fun updateAutoSuggestDelayMs(delayMs: Int)
    suspend fun updateDefaultWritingMode(mode: String)
    suspend fun updateNumSuggestions(num: Int)
    suspend fun updateHistoryLimit(limit: Int)

    // Phase 5 additions
    suspend fun updateAccentColor(color: String)
    suspend fun updateKeyCornerRadiusDp(radius: Int)
    suspend fun updateKeyElevationDp(elevation: Int)
    suspend fun updateKeyFontSizeSp(fontSize: Int)
    
    // Transparency Settings
    suspend fun updateKeyboardOpacity(opacity: Int)
}

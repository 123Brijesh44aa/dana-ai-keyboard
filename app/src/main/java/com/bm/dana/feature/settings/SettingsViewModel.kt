package com.bm.dana.feature.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bm.dana.core.domain.model.UserPreferences
import com.bm.dana.core.domain.repository.SettingsRepository
import com.bm.dana.core.domain.repository.SuggestionHistoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: SettingsRepository,
    private val historyRepository: SuggestionHistoryRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    val userPreferences: StateFlow<UserPreferences> = repository.getUserPreferences()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserPreferences(
                themeMode = "system",
                dynamicColorsEnabled = true,
                language = "en-US",
                suggestionHistoryEnabled = true,
                autoSuggestionsEnabled = false,
                keyboardTheme = "default",
                suggestionStyle = "inline",
                keyPreviewEnabled = true,
                soundFeedbackEnabled = false,
                vibrationFeedbackEnabled = false,
                keyboardHeight = "normal",
                autoCapitalizationEnabled = true,
                autoSuggestDelayMs = 700,
                defaultWritingMode = "Grammar",
                numSuggestions = 3,
                historyLimit = 100,
                accentColor = "#6750A4",
                keyCornerRadiusDp = 6,
                keyElevationDp = 1,
                keyFontSizeSp = 18,
                keyboardOpacity = 100
            )
        )

    fun setThemeMode(mode: String) {
        viewModelScope.launch { repository.updateThemeMode(mode) }
    }

    fun setDynamicColorsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.updateDynamicColorsEnabled(enabled) }
    }

    fun setLanguage(language: String) {
        viewModelScope.launch { repository.updateLanguage(language) }
    }

    fun setSuggestionHistoryEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.updateSuggestionHistoryEnabled(enabled) }
    }

    fun setAutoSuggestionsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.updateAutoSuggestionsEnabled(enabled) }
    }

    fun setKeyboardTheme(theme: String) {
        viewModelScope.launch { repository.updateKeyboardTheme(theme) }
    }

    fun setSuggestionStyle(style: String) {
        viewModelScope.launch { repository.updateSuggestionStyle(style) }
    }

    fun setKeyPreviewEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.updateKeyPreviewEnabled(enabled) }
    }

    fun setSoundFeedbackEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.updateSoundFeedbackEnabled(enabled) }
    }

    fun setVibrationFeedbackEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.updateVibrationFeedbackEnabled(enabled) }
    }

    fun setKeyboardHeight(height: String) {
        viewModelScope.launch { repository.updateKeyboardHeight(height) }
    }

    fun setAutoCapitalizationEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.updateAutoCapitalizationEnabled(enabled) }
    }

    fun setAutoSuggestDelayMs(delayMs: Int) {
        viewModelScope.launch { repository.updateAutoSuggestDelayMs(delayMs) }
    }

    fun setDefaultWritingMode(mode: String) {
        viewModelScope.launch { repository.updateDefaultWritingMode(mode) }
    }

    fun setNumSuggestions(num: Int) {
        viewModelScope.launch { repository.updateNumSuggestions(num) }
    }

    fun setHistoryLimit(limit: Int) {
        viewModelScope.launch { repository.updateHistoryLimit(limit) }
    }

    fun setAccentColor(color: String) {
        viewModelScope.launch { repository.updateAccentColor(color) }
    }

    fun setKeyCornerRadiusDp(radius: Int) {
        viewModelScope.launch { repository.updateKeyCornerRadiusDp(radius) }
    }

    fun setKeyElevationDp(elevation: Int) {
        viewModelScope.launch { repository.updateKeyElevationDp(elevation) }
    }

    fun setKeyFontSizeSp(fontSize: Int) {
        viewModelScope.launch { repository.updateKeyFontSizeSp(fontSize) }
    }

    fun setKeyboardOpacity(opacity: Int) {
        viewModelScope.launch { repository.updateKeyboardOpacity(opacity) }
    }

    fun clearCache() {
        viewModelScope.launch {
            try {
                context.cacheDir.deleteRecursively()
            } catch (e: Exception) {
                // Ignore failure
            }
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            historyRepository.clearHistory()
        }
    }
}

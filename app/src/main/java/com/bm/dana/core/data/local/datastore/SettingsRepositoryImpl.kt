package com.bm.dana.core.data.local.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.bm.dana.core.domain.model.UserPreferences
import com.bm.dana.core.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : SettingsRepository {

    private object PreferencesKeys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DYNAMIC_COLORS_ENABLED = booleanPreferencesKey("dynamic_colors_enabled")
        val LANGUAGE = stringPreferencesKey("language")
        val SUGGESTION_HISTORY_ENABLED = booleanPreferencesKey("suggestion_history_enabled")
        val AUTO_SUGGESTIONS_ENABLED = booleanPreferencesKey("auto_suggestions_enabled")
        val KEYBOARD_THEME = stringPreferencesKey("keyboard_theme")
        val SUGGESTION_STYLE = stringPreferencesKey("suggestion_style")
        val KEY_PREVIEW_ENABLED = booleanPreferencesKey("key_preview_enabled")
        val SOUND_FEEDBACK_ENABLED = booleanPreferencesKey("sound_feedback_enabled")
        val VIBRATION_FEEDBACK_ENABLED = booleanPreferencesKey("vibration_feedback_enabled")
        val KEYBOARD_HEIGHT = stringPreferencesKey("keyboard_height")
        val AUTO_CAPITALIZATION_ENABLED = booleanPreferencesKey("auto_capitalization_enabled")
        
        // Phase 4 Keys
        val AUTO_SUGGEST_DELAY_MS = intPreferencesKey("auto_suggest_delay_ms")
        val DEFAULT_WRITING_MODE = stringPreferencesKey("default_writing_mode")
        val NUM_SUGGESTIONS = intPreferencesKey("num_suggestions")
        val HISTORY_LIMIT = intPreferencesKey("history_limit")

        // Phase 5 Keys
        val ACCENT_COLOR = stringPreferencesKey("accent_color")
        val KEY_CORNER_RADIUS_DP = intPreferencesKey("key_corner_radius_dp")
        val KEY_ELEVATION_DP = intPreferencesKey("key_elevation_dp")
        val KEY_FONT_SIZE_SP = intPreferencesKey("key_font_size_sp")
        
        // Opacity
        val KEYBOARD_OPACITY = intPreferencesKey("keyboard_opacity")
    }

    override fun getUserPreferences(): Flow<UserPreferences> {
        return dataStore.data
            .catch { exception ->
                if (exception is IOException) {
                    emit(emptyPreferences())
                } else {
                    throw exception
                }
            }
            .map { preferences ->
                UserPreferences(
                    themeMode = preferences[PreferencesKeys.THEME_MODE] ?: "system",
                    dynamicColorsEnabled = preferences[PreferencesKeys.DYNAMIC_COLORS_ENABLED] ?: true,
                    language = preferences[PreferencesKeys.LANGUAGE] ?: "en-US",
                    suggestionHistoryEnabled = preferences[PreferencesKeys.SUGGESTION_HISTORY_ENABLED] ?: true,
                    autoSuggestionsEnabled = preferences[PreferencesKeys.AUTO_SUGGESTIONS_ENABLED] ?: true,
                    keyboardTheme = preferences[PreferencesKeys.KEYBOARD_THEME] ?: "default",
                    suggestionStyle = preferences[PreferencesKeys.SUGGESTION_STYLE] ?: "inline",
                    keyPreviewEnabled = preferences[PreferencesKeys.KEY_PREVIEW_ENABLED] ?: true,
                    soundFeedbackEnabled = preferences[PreferencesKeys.SOUND_FEEDBACK_ENABLED] ?: false,
                    vibrationFeedbackEnabled = preferences[PreferencesKeys.VIBRATION_FEEDBACK_ENABLED] ?: false,
                    keyboardHeight = preferences[PreferencesKeys.KEYBOARD_HEIGHT] ?: "normal",
                    autoCapitalizationEnabled = preferences[PreferencesKeys.AUTO_CAPITALIZATION_ENABLED] ?: true,
                    
                    // Phase 4 parameters mapping
                    autoSuggestDelayMs = preferences[PreferencesKeys.AUTO_SUGGEST_DELAY_MS] ?: 700,
                    defaultWritingMode = preferences[PreferencesKeys.DEFAULT_WRITING_MODE] ?: "Grammar",
                    numSuggestions = preferences[PreferencesKeys.NUM_SUGGESTIONS] ?: 3,
                    historyLimit = preferences[PreferencesKeys.HISTORY_LIMIT] ?: 100,

                    // Phase 5 parameters mapping
                    accentColor = preferences[PreferencesKeys.ACCENT_COLOR] ?: "#6750A4",
                    keyCornerRadiusDp = preferences[PreferencesKeys.KEY_CORNER_RADIUS_DP] ?: 6,
                    keyElevationDp = preferences[PreferencesKeys.KEY_ELEVATION_DP] ?: 1,
                    keyFontSizeSp = preferences[PreferencesKeys.KEY_FONT_SIZE_SP] ?: 18,
                    keyboardOpacity = preferences[PreferencesKeys.KEYBOARD_OPACITY] ?: 100
                )
            }
    }

    override suspend fun updateThemeMode(themeMode: String) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.THEME_MODE] = themeMode
        }
    }

    override suspend fun updateDynamicColorsEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.DYNAMIC_COLORS_ENABLED] = enabled
        }
    }

    override suspend fun updateLanguage(language: String) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.LANGUAGE] = language
        }
    }

    override suspend fun updateSuggestionHistoryEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.SUGGESTION_HISTORY_ENABLED] = enabled
        }
    }

    override suspend fun updateAutoSuggestionsEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.AUTO_SUGGESTIONS_ENABLED] = enabled
        }
    }

    override suspend fun updateKeyboardTheme(theme: String) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.KEYBOARD_THEME] = theme
        }
    }

    override suspend fun updateSuggestionStyle(style: String) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.SUGGESTION_STYLE] = style
        }
    }

    override suspend fun updateKeyPreviewEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.KEY_PREVIEW_ENABLED] = enabled
        }
    }

    override suspend fun updateSoundFeedbackEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.SOUND_FEEDBACK_ENABLED] = enabled
        }
    }

    override suspend fun updateVibrationFeedbackEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.VIBRATION_FEEDBACK_ENABLED] = enabled
        }
    }

    override suspend fun updateKeyboardHeight(height: String) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.KEYBOARD_HEIGHT] = height
        }
    }

    override suspend fun updateAutoCapitalizationEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.AUTO_CAPITALIZATION_ENABLED] = enabled
        }
    }

    override suspend fun updateAutoSuggestDelayMs(delayMs: Int) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.AUTO_SUGGEST_DELAY_MS] = delayMs
        }
    }

    override suspend fun updateDefaultWritingMode(mode: String) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.DEFAULT_WRITING_MODE] = mode
        }
    }

    override suspend fun updateNumSuggestions(num: Int) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.NUM_SUGGESTIONS] = num
        }
    }

    override suspend fun updateHistoryLimit(limit: Int) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.HISTORY_LIMIT] = limit
        }
    }

    override suspend fun updateAccentColor(color: String) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.ACCENT_COLOR] = color
        }
    }

    override suspend fun updateKeyCornerRadiusDp(radius: Int) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.KEY_CORNER_RADIUS_DP] = radius
        }
    }

    override suspend fun updateKeyElevationDp(elevation: Int) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.KEY_ELEVATION_DP] = elevation
        }
    }

    override suspend fun updateKeyFontSizeSp(fontSize: Int) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.KEY_FONT_SIZE_SP] = fontSize
        }
    }

    override suspend fun updateKeyboardOpacity(opacity: Int) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.KEYBOARD_OPACITY] = opacity
        }
    }
}

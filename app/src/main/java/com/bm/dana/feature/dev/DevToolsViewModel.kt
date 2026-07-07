package com.bm.dana.feature.dev

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bm.dana.core.domain.model.UserPreferences
import com.bm.dana.core.domain.repository.SettingsRepository
import com.bm.dana.core.domain.repository.SuggestionHistoryRepository
import com.bm.dana.feature.ai.provider.GeminiProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@HiltViewModel
class DevToolsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val historyRepository: SuggestionHistoryRepository,
    private val geminiProvider: GeminiProvider,
    @ApplicationContext private val context: Context
) : ViewModel() {

    val userPreferences: StateFlow<UserPreferences> = settingsRepository.getUserPreferences()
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
                historyLimit = 100
            )
        )

    fun getDatabaseSize(): Long {
        return try {
            val dbFile = context.getDatabasePath("dana_database")
            if (dbFile.exists()) dbFile.length() else 0L
        } catch (e: Exception) {
            0L
        }
    }

    fun getMemoryUsage(): Long {
        return try {
            val runtime = Runtime.getRuntime()
            (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024)
        } catch (e: Exception) {
            0L
        }
    }

    fun getCacheSize(): Int {
        return geminiProvider.getCacheSize()
    }

    fun clearCache() {
        geminiProvider.clearCache()
    }

    fun clearHistory() {
        viewModelScope.launch {
            historyRepository.clearHistory()
        }
    }

    fun generateDiagnosticsLog(): String {
        val prefs = userPreferences.value
        return """
            --- DANA AI KEYBOARD DIAGNOSTICS LOG ---
            Timestamp: ${System.currentTimeMillis()}
            
            [SYSTEM STATS]
            Memory Used: ${getMemoryUsage()} MB
            Database File Size: ${getDatabaseSize()} bytes
            Cache Entry Count: ${getCacheSize()}
            
            [RUNTIME STATS]
            Total Requests: ${DevToolsStats.requestCount}
            Fallback Switches: ${DevToolsStats.fallbackCount}
            Cache Query Hits: ${DevToolsStats.cacheHitCount}
            Success Requests: ${DevToolsStats.successCount}
            Average Latency: ${DevToolsStats.getAverageResponseTime()} ms
            Last Model Used: ${DevToolsStats.lastModelUsed}
            Last Error: ${DevToolsStats.lastError ?: "None"}
            
            [PREFERENCES CONFIG]
            Theme Mode: ${prefs.themeMode}
            Dynamic Colors: ${prefs.dynamicColorsEnabled}
            Keyboard Theme: ${prefs.keyboardTheme}
            Keyboard Height: ${prefs.keyboardHeight}
            Language: ${prefs.language}
            Default Writing Mode: ${prefs.defaultWritingMode}
            Number of Suggestions: ${prefs.numSuggestions}
            History Limit: ${prefs.historyLimit}
            Accent Color: ${prefs.accentColor}
            Key Corners: ${prefs.keyCornerRadiusDp} dp
            Key Elevation: ${prefs.keyElevationDp} dp
            Key Font Size: ${prefs.keyFontSizeSp} sp
            ----------------------------------------
        """.trimIndent()
    }
}

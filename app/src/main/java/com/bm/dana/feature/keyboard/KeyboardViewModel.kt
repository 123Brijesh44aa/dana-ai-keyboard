package com.bm.dana.feature.keyboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bm.dana.core.domain.model.Suggestion
import com.bm.dana.core.domain.model.SuggestionHistory
import com.bm.dana.core.domain.model.SuggestionMode
import com.bm.dana.core.domain.model.ProviderResult
import com.bm.dana.core.domain.repository.SettingsRepository
import com.bm.dana.core.domain.repository.SuggestionHistoryRepository
import com.bm.dana.core.domain.model.ai.GeminiRequest
import com.bm.dana.core.domain.model.WritingTone
import com.bm.dana.core.domain.model.SuggestionType
import com.bm.dana.core.domain.repository.GeminiRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class KeyboardUiState(
    val isAutoSuggestionsEnabled: Boolean = true,
    val inputText: String = "",
    val activeSuggestion: Suggestion? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class KeyboardViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val historyRepository: SuggestionHistoryRepository,
    private val geminiRepository: GeminiRepository
) : ViewModel() {

    private val _inputText = MutableStateFlow("")
    val inputText = _inputText.asStateFlow()

    private val _activeSuggestion = MutableStateFlow<Suggestion?>(null)
    val activeSuggestion = _activeSuggestion.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage = _errorMessage.asStateFlow()

    val uiState: StateFlow<KeyboardUiState> = combine(
        settingsRepository.getUserPreferences(),
        _inputText,
        _activeSuggestion,
        _isLoading,
        _errorMessage
    ) { prefs, text, suggestion, loading, error ->
        KeyboardUiState(
            isAutoSuggestionsEnabled = prefs.autoSuggestionsEnabled,
            inputText = text,
            activeSuggestion = suggestion,
            isLoading = loading,
            errorMessage = error
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = KeyboardUiState()
    )

    fun onInputTextChange(text: String) {
        _inputText.value = text
        if (text.isEmpty()) {
            _activeSuggestion.value = null
        }
    }

    fun generateSuggestion() {
        val text = _inputText.value
        if (text.isBlank()) return

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            _activeSuggestion.value = null

            // Simulate slight delay to show loading placeholders
            kotlinx.coroutines.delay(600)

            val request = GeminiRequest(
                inputText = text,
                suggestionMode = SuggestionMode.GRAMMAR,
                language = "en-US",
                writingTone = WritingTone.DEFAULT
            )

            when (val result = geminiRepository.getSuggestion(request)) {
                is ProviderResult.Success -> {
                    val response = result.data
                    _activeSuggestion.value = Suggestion(
                        originalText = response.originalText,
                        improvedText = response.improvedText,
                        description = "Corrected grammar & punctuation",
                        mode = SuggestionMode.GRAMMAR,
                        type = SuggestionType.GRAMMAR
                    )
                }
                is ProviderResult.Failure -> {
                    _errorMessage.value = result.exception.message ?: "Failed to generate suggestions"
                }
            }
            _isLoading.value = false
        }
    }

    fun applySuggestion() {
        val suggestion = _activeSuggestion.value ?: return
        viewModelScope.launch {
            _inputText.value = suggestion.improvedText
            
            historyRepository.insertHistory(
                SuggestionHistory(
                    id = 0,
                    originalText = suggestion.originalText,
                    improvedText = suggestion.improvedText,
                    mode = suggestion.mode.name,
                    provider = "gemini-2.5-flash",
                    createdAt = System.currentTimeMillis()
                )
            )
            _activeSuggestion.value = null
        }
    }

    fun dismissSuggestion() {
        _activeSuggestion.value = null
    }
}

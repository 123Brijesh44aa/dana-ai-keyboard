package com.bm.dana.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bm.dana.core.domain.repository.SettingsRepository
import com.bm.dana.core.domain.repository.SuggestionHistoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class HomeUiState(
    val isKeyboardEnabled: Boolean = false,
    val historyCount: Int = 0
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    settingsRepository: SettingsRepository,
    historyRepository: SuggestionHistoryRepository
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        settingsRepository.getUserPreferences(),
        historyRepository.getHistory()
    ) { prefs, history ->
        HomeUiState(
            isKeyboardEnabled = prefs.autoSuggestionsEnabled, // Simulate active keyboard based on setting
            historyCount = history.size
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState()
    )
}

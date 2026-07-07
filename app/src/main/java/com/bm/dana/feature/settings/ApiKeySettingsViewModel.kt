package com.bm.dana.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bm.dana.core.domain.model.ProviderResult
import com.bm.dana.core.domain.repository.ApiKeyRepository
import com.bm.dana.core.domain.repository.GeminiRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ApiKeySettingsViewModel @Inject constructor(
    private val apiKeyRepository: ApiKeyRepository,
    private val geminiRepository: GeminiRepository
) : ViewModel() {

    private val _status = MutableStateFlow("Missing Key")
    val status: StateFlow<String> = _status.asStateFlow()

    init {
        refreshStatus()
    }

    fun getApiKey(): String {
        return apiKeyRepository.getGeminiApiKey() ?: ""
    }

    fun saveApiKey(key: String) {
        apiKeyRepository.saveGeminiApiKey(key)
        refreshStatus()
    }

    fun clearApiKey() {
        apiKeyRepository.clearGeminiApiKey()
        refreshStatus()
    }

    fun refreshStatus() {
        val key = apiKeyRepository.getGeminiApiKey()
        _status.value = if (key.isNullOrBlank()) "Missing Key" else "Configured"
    }

    fun testConnection() {
        val key = apiKeyRepository.getGeminiApiKey()
        if (key.isNullOrBlank()) {
            _status.value = "Missing Key"
            return
        }
        _status.value = "Testing..."
        viewModelScope.launch {
            when (val result = geminiRepository.testConnection(key)) {
                is ProviderResult.Success -> {
                    _status.value = "Connected"
                }
                is ProviderResult.Failure -> {
                    val msg = result.exception.localizedMessage ?: "Invalid Key"
                    _status.value = if (msg.contains("400") || msg.contains("401") || msg.contains("403") || msg.contains("Invalid Key")) {
                        "Invalid Key"
                    } else {
                        "Invalid Key"
                    }
                }
            }
        }
    }
}

package com.bm.dana.core.data.repository

import com.bm.dana.core.data.local.security.SecureStorageManager
import com.bm.dana.core.domain.repository.ApiKeyRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ApiKeyRepositoryImpl @Inject constructor(
    private val secureStorageManager: SecureStorageManager
) : ApiKeyRepository {
    override fun getGeminiApiKey(): String? {
        return secureStorageManager.getKey("GOOGLE_GEMINI")
    }

    override fun saveGeminiApiKey(key: String) {
        secureStorageManager.saveKey("GOOGLE_GEMINI", key)
    }

    override fun clearGeminiApiKey() {
        secureStorageManager.clearKey("GOOGLE_GEMINI")
    }
}

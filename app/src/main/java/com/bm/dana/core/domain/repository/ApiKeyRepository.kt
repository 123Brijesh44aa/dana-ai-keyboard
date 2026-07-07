package com.bm.dana.core.domain.repository

interface ApiKeyRepository {
    fun getGeminiApiKey(): String?
    fun saveGeminiApiKey(key: String)
    fun clearGeminiApiKey()
}

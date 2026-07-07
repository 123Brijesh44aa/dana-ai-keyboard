package com.bm.dana.core.data.local.security

import android.content.Context
import android.content.SharedPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SecureStorageManager @Inject constructor(
    @ApplicationContext context: Context,
    private val keyStoreManager: EncryptedKeyStoreManager
) {
    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences("secure_keys_pref", Context.MODE_PRIVATE)

    fun saveKey(alias: String, key: String) {
        try {
            val encrypted = keyStoreManager.encrypt(key)
            sharedPreferences.edit().putString(alias, encrypted).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getKey(alias: String): String? {
        val encrypted = sharedPreferences.getString(alias, null) ?: return null
        return try {
            keyStoreManager.decrypt(encrypted)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun clearKey(alias: String) {
        sharedPreferences.edit().remove(alias).apply()
    }
}

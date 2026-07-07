package com.bm.dana

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.graphics.Color
import com.bm.dana.core.domain.repository.SettingsRepository
import com.bm.dana.ui.navigation.MainScreen
import com.bm.dana.ui.theme.DanaTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var settingsRepository: SettingsRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val prefsState = settingsRepository.getUserPreferences().collectAsState(initial = null)
            val prefs = prefsState.value
            val darkTheme = when (prefs?.themeMode) {
                "dark" -> true
                "light" -> false
                else -> isSystemInDarkTheme()
            }
            val dynamicColor = prefs?.dynamicColorsEnabled ?: true

            val customAccent = prefs?.accentColor?.let {
                try {
                    Color(android.graphics.Color.parseColor(it))
                } catch (e: Exception) {
                    null
                }
            }

            DanaTheme(
                darkTheme = darkTheme,
                dynamicColor = dynamicColor && customAccent == null,
                accentColor = customAccent
            ) {
                MainScreen()
            }
        }
    }
}
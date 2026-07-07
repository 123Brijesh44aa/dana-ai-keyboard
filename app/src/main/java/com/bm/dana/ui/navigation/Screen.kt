package com.bm.dana.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(
    val route: String,
    val title: String,
    val icon: ImageVector? = null
) {
    object Home : Screen("home", "Home", Icons.Default.Home)
    object History : Screen("history", "History", Icons.AutoMirrored.Filled.List)
    object Settings : Screen("settings", "Settings", Icons.Default.Settings)
    object About : Screen("about", "About", Icons.Default.Info)
    object Keyboard : Screen("keyboard", "Keyboard Status")
    object Clipboard : Screen("clipboard", "Clipboard Manager")
    object GeminiSettings : Screen("gemini_settings", "Gemini API Settings")
    object DevTools : Screen("dev_tools", "Developer Settings")

    companion object {
        val bottomNavItems: List<Screen>
            get() = listOf(Home, History, Settings, About)
    }
}

package com.bm.dana.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.bm.dana.feature.about.AboutScreen
import com.bm.dana.feature.history.HistoryScreen
import com.bm.dana.feature.history.HistoryViewModel
import com.bm.dana.feature.home.HomeScreen
import com.bm.dana.feature.home.HomeViewModel
import com.bm.dana.feature.keyboard.KeyboardScreen
import com.bm.dana.feature.keyboard.KeyboardViewModel
import com.bm.dana.feature.settings.SettingsScreen
import com.bm.dana.feature.settings.SettingsViewModel
import com.bm.dana.feature.clipboard.ClipboardScreen
import com.bm.dana.feature.settings.ApiKeySettingsScreen
import com.bm.dana.feature.settings.ApiKeySettingsViewModel
import com.bm.dana.feature.dev.DevToolsScreen
import com.bm.dana.feature.dev.DevToolsViewModel

@Composable
fun NavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        modifier = modifier
    ) {
        composable(Screen.Home.route) {
            val viewModel = hiltViewModel<HomeViewModel>()
            HomeScreen(
                viewModel = viewModel,
                onNavigateToKeyboard = { navController.navigate(Screen.Keyboard.route) },
                onNavigateToHistory = { navController.navigate(Screen.History.route) },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                onNavigateToAbout = { navController.navigate(Screen.About.route) }
            )
        }
        
        composable(Screen.History.route) {
            val viewModel = hiltViewModel<HistoryViewModel>()
            HistoryScreen(viewModel = viewModel)
        }
        
        composable(Screen.Settings.route) {
            val viewModel = hiltViewModel<SettingsViewModel>()
            SettingsScreen(
                viewModel = viewModel,
                onNavigateToClipboard = { navController.navigate(Screen.Clipboard.route) },
                onNavigateToApiKeys = { navController.navigate(Screen.GeminiSettings.route) },
                onNavigateToDevTools = { navController.navigate(Screen.DevTools.route) }
            )
        }
        
        composable(Screen.About.route) {
            AboutScreen(
                onNavigateToDevTools = { navController.navigate(Screen.DevTools.route) }
            )
        }
        
        composable(Screen.Keyboard.route) {
            val viewModel = hiltViewModel<KeyboardViewModel>()
            KeyboardScreen(
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.Clipboard.route) {
            ClipboardScreen(
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.GeminiSettings.route) {
            val viewModel = hiltViewModel<ApiKeySettingsViewModel>()
            ApiKeySettingsScreen(
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.DevTools.route) {
            val viewModel = hiltViewModel<DevToolsViewModel>()
            DevToolsScreen(
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}

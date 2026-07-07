package com.bm.dana.feature.settings

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bm.dana.core.domain.model.UserPreferences

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onNavigateToClipboard: () -> Unit,
    onNavigateToApiKeys: () -> Unit,
    onNavigateToDevTools: () -> Unit,
    modifier: Modifier = Modifier
) {
    val prefs by viewModel.userPreferences.collectAsState()
    val context = LocalContext.current

    var searchQuery by remember { mutableStateOf("") }
    
    var showThemeDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showKeyboardThemeDialog by remember { mutableStateOf(false) }
    var showStyleDialog by remember { mutableStateOf(false) }
    var showHeightDialog by remember { mutableStateOf(false) }
    
    var showDelayDialog by remember { mutableStateOf(false) }
    var showDefaultModeDialog by remember { mutableStateOf(false) }
    var showNumSuggestionsDialog by remember { mutableStateOf(false) }
    var showLimitDialog by remember { mutableStateOf(false) }

    // Phase 5 dialogs
    var showAccentDialog by remember { mutableStateOf(false) }
    var showCornerDialog by remember { mutableStateOf(false) }
    var showElevationDialog by remember { mutableStateOf(false) }
    var showFontSizeDialog by remember { mutableStateOf(false) }

    val query = searchQuery.trim().lowercase()
    fun matches(title: String, subtitle: String): Boolean {
        if (query.isEmpty()) return true
        return title.lowercase().contains(query) || subtitle.lowercase().contains(query)
    }

    Scaffold(
        topBar = {
            Column(modifier = Modifier.background(MaterialTheme.colorScheme.background)) {
                TopAppBar(
                    title = { Text(text = "Settings", fontWeight = FontWeight.Bold) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground
                    )
                )
                // Settings Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search settings...") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
            }
        },
        modifier = modifier
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            // Group 1: General Settings
            val generalItems = listOf(
                Triple("Theme Mode", when (prefs.themeMode) {
                    "light" -> "Light Mode"
                    "dark" -> "Dark Mode"
                    else -> "System Default"
                }) { showThemeDialog = true },
                Triple("Suggestion Language", when (prefs.language) {
                    "en-GB" -> "English (British)"
                    "en-IN" -> "English (Indian)"
                    else -> "English (American)"
                }) { showLanguageDialog = true }
            ).filter { matches(it.first, it.second) }

            if (generalItems.isNotEmpty()) {
                SectionHeader(title = "General Settings", subtitle = "App language and system layouts")
                generalItems.forEach { (title, sub, onClick) ->
                    SettingItem(title = title, subtitle = sub, onClick = onClick)
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
            }

            // Group 2: Keyboard Customization Settings
            val keyboardCustomizationItems = listOf(
                Triple("Keyboard Theme", when (prefs.keyboardTheme) {
                    "material_dark" -> "Material Dark"
                    "material_light" -> "Material Light"
                    "gradient" -> "Dynamic Gradient"
                    "forest" -> "Forest Emerald"
                    "sunset" -> "Warm Sunset"
                    "cyberpunk" -> "Neon Cyberpunk"
                    else -> "Default Slate"
                }) { showKeyboardThemeDialog = true },
                Triple("Keyboard Height", when (prefs.keyboardHeight) {
                    "compact" -> "Compact Layout"
                    "large" -> "Large Keys Layout"
                    else -> "Normal Keys Layout"
                }) { showHeightDialog = true },
                Triple("Accent Color", "Active theme highlight: ${prefs.accentColor}") { showAccentDialog = true },
                Triple("Key Corner Radius", "Button curvature: ${prefs.keyCornerRadiusDp} dp") { showCornerDialog = true },
                Triple("Key Elevation", "Depth shadow elevation: ${prefs.keyElevationDp} dp") { showElevationDialog = true },
                Triple("Key Font Size", "Character label font size: ${prefs.keyFontSizeSp} sp") { showFontSizeDialog = true }
            ).filter { matches(it.first, it.second) }

            val showOpacitySlider = matches("Keyboard Opacity", "transparency opacity level")

            if (keyboardCustomizationItems.isNotEmpty() || showOpacitySlider) {
                SectionHeader(title = "Keyboard Appearance", subtitle = "Customize keyboard shapes, accent colors, and opacity")
                keyboardCustomizationItems.forEach { (title, sub, onClick) ->
                    SettingItem(title = title, subtitle = sub, onClick = onClick)
                }
                if (showOpacitySlider) {
                    SliderSetting(
                        title = "Keyboard Opacity",
                        value = prefs.keyboardOpacity.toFloat(),
                        valueRange = 30f..100f,
                        onValueChange = { viewModel.setKeyboardOpacity(it.toInt()) },
                        valueDisplay = "${prefs.keyboardOpacity}%"
                    )
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
            }

            // Group 3: Keyboard Actions & Preferences
            val keyboardActionItems = mutableListOf<@Composable () -> Unit>()

            if (matches("Key Popups", "Show character preview bubble on keypress")) {
                keyboardActionItems.add {
                    ToggleSetting(
                        title = "Key Popups",
                        subtitle = "Show character preview bubble on keypress",
                        checked = prefs.keyPreviewEnabled,
                        onCheckedChange = { viewModel.setKeyPreviewEnabled(it) }
                    )
                }
            }
            if (matches("Auto Capitalization", "Capitalize first word of sentences")) {
                keyboardActionItems.add {
                    ToggleSetting(
                        title = "Auto Capitalization",
                        subtitle = "Capitalize first word of sentences",
                        checked = prefs.autoCapitalizationEnabled,
                        onCheckedChange = { viewModel.setAutoCapitalizationEnabled(it) }
                    )
                }
            }
            if (matches("Audio Feedback", "Play click sound on key press")) {
                keyboardActionItems.add {
                    ToggleSetting(
                        title = "Audio Feedback",
                        subtitle = "Play click sound on key press",
                        checked = prefs.soundFeedbackEnabled,
                        onCheckedChange = { viewModel.setSoundFeedbackEnabled(it) }
                    )
                }
            }
            if (matches("Haptic Vibration", "Vibrate device on key press")) {
                keyboardActionItems.add {
                    ToggleSetting(
                        title = "Haptic Vibration",
                        subtitle = "Vibrate device on key press",
                        checked = prefs.vibrationFeedbackEnabled,
                        onCheckedChange = { viewModel.setVibrationFeedbackEnabled(it) }
                    )
                }
            }
            val clipboardMatch = matches("Clipboard Manager", "View and clear copied clipboard items")
            if (clipboardMatch) {
                keyboardActionItems.add {
                    SettingItem(
                        title = "Clipboard Manager",
                        subtitle = "View and clear copied clipboard items",
                        onClick = onNavigateToClipboard
                    )
                }
            }

            if (keyboardActionItems.isNotEmpty()) {
                SectionHeader(title = "Keyboard Behavior", subtitle = "Control sounds, vibration, and previews")
                keyboardActionItems.forEach { it() }
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
            }

            // Group 4: AI Settings
            val aiItems = listOf(
                Triple("Default Writing Mode", prefs.defaultWritingMode) { showDefaultModeDialog = true },
                Triple("Number of Suggestions", "${prefs.numSuggestions} Suggestions") { showNumSuggestionsDialog = true },
                Triple("Gemini API Key", "Configure Google Gemini model credentials") { onNavigateToApiKeys() }
            ).filter { matches(it.first, it.second) }

            if (aiItems.isNotEmpty()) {
                SectionHeader(title = "AI Model Preferences", subtitle = "Define suggestions generation and api credentials")
                aiItems.forEach { (title, sub, onClick) ->
                    SettingItem(title = title, subtitle = sub, onClick = onClick)
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
            }

            // Group 5: History & Data Management
            val historySettingsItems = mutableListOf<@Composable () -> Unit>()
            if (matches("History limit", "${prefs.historyLimit} items stored")) {
                historySettingsItems.add {
                    SettingItem(
                        title = "History Limit",
                        subtitle = "${prefs.historyLimit} items stored",
                        onClick = { showLimitDialog = true }
                    )
                }
            }
            if (matches("Enable Suggestion History", "Keep local database of generated inputs")) {
                historySettingsItems.add {
                    ToggleSetting(
                        title = "Enable Suggestion History",
                        subtitle = "Keep local database of generated inputs",
                        checked = prefs.suggestionHistoryEnabled,
                        onCheckedChange = { viewModel.setSuggestionHistoryEnabled(it) }
                    )
                }
            }
            if (matches("Clear cache", "Free up temp database and query cache memory")) {
                historySettingsItems.add {
                    SettingItem(
                        title = "Clear Cache",
                        subtitle = "Free up temp database and query cache memory",
                        onClick = {
                            viewModel.clearCache()
                            Toast.makeText(context, "Memory query caches successfully cleared", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
            if (matches("Clear history", "Permanently purge all suggestion logs")) {
                historySettingsItems.add {
                    SettingItem(
                        title = "Clear History",
                        subtitle = "Permanently purge all suggestion logs",
                        onClick = {
                            viewModel.clearHistory()
                            Toast.makeText(context, "Suggestion database logs successfully purged", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }

            if (historySettingsItems.isNotEmpty()) {
                SectionHeader(title = "History & Data", subtitle = "Control local DB settings, caching and limits")
                historySettingsItems.forEach { it() }
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
            }

            // Group 6: Developer Tools Settings
            val devMatch = matches("Developer Settings", "Hidden panel showing runtime model, cache, database metrics")
            if (devMatch) {
                SectionHeader(title = "Developer Controls", subtitle = "Access runtime performance diagnostics panel")
                SettingItem(
                    title = "Developer Settings",
                    subtitle = "Hidden panel showing runtime model, cache, database metrics",
                    onClick = onNavigateToDevTools
                )
            }
        }
    }

    // Standard pickers dialog implementation
    if (showThemeDialog) {
        val modes = listOf("system" to "System Default", "light" to "Light Mode", "dark" to "Dark Mode")
        SelectionDialog(
            title = "Select Theme Mode",
            options = modes,
            selectedValue = prefs.themeMode,
            onValueSelected = {
                viewModel.setThemeMode(it)
                showThemeDialog = false
            },
            onDismiss = { showThemeDialog = false }
        )
    }

    if (showLanguageDialog) {
        val languages = listOf(
            "en-US" to "English (American)",
            "en-GB" to "English (British)",
            "en-IN" to "English (Indian)"
        )
        SelectionDialog(
            title = "Select Language",
            options = languages,
            selectedValue = prefs.language,
            onValueSelected = {
                viewModel.setLanguage(it)
                showLanguageDialog = false
            },
            onDismiss = { showLanguageDialog = false }
        )
    }

    if (showKeyboardThemeDialog) {
        val themes = listOf(
            "default" to "Default Slate",
            "material_dark" to "Material Dark",
            "material_light" to "Material Light",
            "gradient" to "Dynamic Gradient",
            "forest" to "Forest Emerald",
            "sunset" to "Warm Sunset",
            "cyberpunk" to "Neon Cyberpunk"
        )
        SelectionDialog(
            title = "Select Keyboard Theme",
            options = themes,
            selectedValue = prefs.keyboardTheme,
            onValueSelected = {
                viewModel.setKeyboardTheme(it)
                showKeyboardThemeDialog = false
            },
            onDismiss = { showKeyboardThemeDialog = false }
        )
    }

    if (showStyleDialog) {
        val styles = listOf("toolbar" to "Toolbar Bar", "inline" to "Inline Text", "popup" to "Popup Overlay")
        SelectionDialog(
            title = "Select Suggestion Style",
            options = styles,
            selectedValue = prefs.suggestionStyle,
            onValueSelected = {
                viewModel.setSuggestionStyle(it)
                showStyleDialog = false
            },
            onDismiss = { showStyleDialog = false }
        )
    }

    if (showHeightDialog) {
        val heights = listOf("compact" to "Compact", "normal" to "Normal", "large" to "Large")
        SelectionDialog(
            title = "Select Keyboard Height",
            options = heights,
            selectedValue = prefs.keyboardHeight,
            onValueSelected = {
                viewModel.setKeyboardHeight(it)
                showHeightDialog = false
            },
            onDismiss = { showHeightDialog = false }
        )
    }

    if (showDelayDialog) {
        val delays = listOf(
            "300" to "Fast (300 ms)",
            "500" to "Medium (500 ms)",
            "700" to "Balanced (700 ms)",
            "1000" to "Slow (1000 ms)",
            "1500" to "Aggressive (1500 ms)"
        )
        SelectionDialog(
            title = "Auto-Suggest Delay",
            options = delays,
            selectedValue = prefs.autoSuggestDelayMs.toString(),
            onValueSelected = {
                viewModel.setAutoSuggestDelayMs(it.toInt())
                showDelayDialog = false
            },
            onDismiss = { showDelayDialog = false }
        )
    }

    if (showDefaultModeDialog) {
        val modes = listOf(
            "GRAMMAR" to "Grammar Correction",
            "IMPROVE_ENGLISH" to "Improve English",
            "REWRITE" to "Rewrite",
            "FORMAL" to "Formal Writing",
            "PROFESSIONAL" to "Professional",
            "FRIENDLY" to "Friendly Chat",
            "CASUAL" to "Casual Dialogue"
        )
        SelectionDialog(
            title = "Default Writing Mode",
            options = modes,
            selectedValue = prefs.defaultWritingMode,
            onValueSelected = {
                viewModel.setDefaultWritingMode(it)
                showDefaultModeDialog = false
            },
            onDismiss = { showDefaultModeDialog = false }
        )
    }

    if (showNumSuggestionsDialog) {
        val nums = listOf(
            "1" to "1 Suggestion",
            "2" to "2 Suggestions",
            "3" to "3 Suggestions",
            "4" to "4 Suggestions",
            "5" to "5 Suggestions",
            "6" to "6 Suggestions"
        )
        SelectionDialog(
            title = "Number of suggestions",
            options = nums,
            selectedValue = prefs.numSuggestions.toString(),
            onValueSelected = {
                viewModel.setNumSuggestions(it.toInt())
                showNumSuggestionsDialog = false
            },
            onDismiss = { showNumSuggestionsDialog = false }
        )
    }

    if (showLimitDialog) {
        val limits = listOf(
            "20" to "20 items",
            "50" to "50 items",
            "100" to "100 items",
            "200" to "200 items",
            "500" to "500 items"
        )
        SelectionDialog(
            title = "History Storage Limit",
            options = limits,
            selectedValue = prefs.historyLimit.toString(),
            onValueSelected = {
                viewModel.setHistoryLimit(it.toInt())
                showLimitDialog = false
            },
            onDismiss = { showLimitDialog = false }
        )
    }

    // Phase 5 Theme Dialog Pickers
    if (showAccentDialog) {
        val colors = listOf(
            "#6750A4" to "Material Purple",
            "#4CAF50" to "Emerald Green",
            "#2196F3" to "Ocean Blue",
            "#F44336" to "Spicy Red",
            "#FF9800" to "Sunset Orange",
            "#009688" to "Teal Mint",
            "#E91E63" to "Hot Pink"
        )
        AlertDialog(
            onDismissRequest = { showAccentDialog = false },
            title = { Text("Select Accent Color") },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    colors.forEach { (hex, label) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.setAccentColor(hex)
                                    showAccentDialog = false
                                }
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(Color(android.graphics.Color.parseColor(hex)))
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(text = label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                            RadioButton(
                                selected = prefs.accentColor == hex,
                                onClick = {
                                    viewModel.setAccentColor(hex)
                                    showAccentDialog = false
                                }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAccentDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showCornerDialog) {
        val radii = listOf(
            "0" to "Square (0 dp)",
            "4" to "Standard (4 dp)",
            "6" to "Balanced (6 dp)",
            "8" to "Smooth (8 dp)",
            "12" to "Curvy (12 dp)",
            "16" to "Extra Curvy (16 dp)"
        )
        SelectionDialog(
            title = "Key Corner Radius",
            options = radii,
            selectedValue = prefs.keyCornerRadiusDp.toString(),
            onValueSelected = {
                viewModel.setKeyCornerRadiusDp(it.toInt())
                showCornerDialog = false
            },
            onDismiss = { showCornerDialog = false }
        )
    }

    if (showElevationDialog) {
        val elevations = listOf(
            "0" to "Flat (0 dp)",
            "1" to "Low (1 dp)",
            "2" to "Medium (2 dp)",
            "4" to "Elevated (4 dp)",
            "6" to "High (6 dp)"
        )
        SelectionDialog(
            title = "Key Elevation Depth",
            options = elevations,
            selectedValue = prefs.keyElevationDp.toString(),
            onValueSelected = {
                viewModel.setKeyElevationDp(it.toInt())
                showElevationDialog = false
            },
            onDismiss = { showElevationDialog = false }
        )
    }

    if (showFontSizeDialog) {
        val fontSizes = listOf(
            "14" to "Small (14 sp)",
            "16" to "Compact (16 sp)",
            "18" to "Normal (18 sp)",
            "20" to "Medium (20 sp)",
            "22" to "Large (22 sp)",
            "24" to "Extra Large (24 sp)"
        )
        SelectionDialog(
            title = "Key Label Font Size",
            options = fontSizes,
            selectedValue = prefs.keyFontSizeSp.toString(),
            onValueSelected = {
                viewModel.setKeyFontSizeSp(it.toInt())
                showFontSizeDialog = false
            },
            onDismiss = { showFontSizeDialog = false }
        )
    }
}

@Composable
fun SectionHeader(title: String, subtitle: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun SettingItem(title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun ToggleSetting(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
fun SliderSetting(
    title: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    valueDisplay: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = valueDisplay,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Slider(
            value = value,
            valueRange = valueRange,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun SelectionDialog(
    title: String,
    options: List<Pair<String, String>>,
    selectedValue: String,
    onValueSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                options.forEach { (value, label) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onValueSelected(value) }
                            .padding(vertical = 12.dp, horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = value == selectedValue,
                            onClick = { onValueSelected(value) }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = label, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

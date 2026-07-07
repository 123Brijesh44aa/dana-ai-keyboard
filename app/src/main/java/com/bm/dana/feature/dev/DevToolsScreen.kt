package com.bm.dana.feature.dev

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bm.dana.feature.settings.SectionHeader
import com.bm.dana.feature.settings.SettingItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DevToolsScreen(
    viewModel: DevToolsViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val prefs by viewModel.userPreferences.collectAsState()
    val context = LocalContext.current

    var dbSize by remember { mutableStateOf(0L) }
    var memoryUsage by remember { mutableStateOf(0L) }
    var cacheSize by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        dbSize = viewModel.getDatabaseSize()
        memoryUsage = viewModel.getMemoryUsage()
        cacheSize = viewModel.getCacheSize()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Developer Diagnostics", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        modifier = modifier
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // Section 1: Performance Diagnostics
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "System Diagnostics Metrics",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    DiagnosticsRow(label = "Memory Allocated (Used)", value = "$memoryUsage MB")
                    DiagnosticsRow(label = "Database File Size", value = "$dbSize bytes")
                    DiagnosticsRow(label = "LRU In-Memory Cache Size", value = "$cacheSize / 20 entries")
                }
            }

            // Section 2: Runtime API Statistics
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Gemini API Performance Stats",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    DiagnosticsRow(label = "Total Requests Count", value = "${DevToolsStats.requestCount}")
                    DiagnosticsRow(label = "Success Completions", value = "${DevToolsStats.successCount}")
                    DiagnosticsRow(label = "Average Response Latency", value = "${DevToolsStats.getAverageResponseTime()} ms")
                    DiagnosticsRow(label = "Cache Query Hits", value = "${DevToolsStats.cacheHitCount}")
                    DiagnosticsRow(label = "Model Fallback Switches", value = "${DevToolsStats.fallbackCount}")
                    DiagnosticsRow(label = "Last Working Model", value = DevToolsStats.lastModelUsed.ifEmpty { "None" })
                    DiagnosticsRow(label = "Last Logged API Error", value = DevToolsStats.lastError ?: "None")
                }
            }

            // Section 3: DataStore Values Preview
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "DataStore Preferences Preview",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    DiagnosticsRow(label = "Accent Color Theme", value = prefs.accentColor)
                    DiagnosticsRow(label = "Key Corner Curvature", value = "${prefs.keyCornerRadiusDp} dp")
                    DiagnosticsRow(label = "Key Elevation Depth", value = "${prefs.keyElevationDp} dp")
                    DiagnosticsRow(label = "Key Text Font Size", value = "${prefs.keyFontSizeSp} sp")
                    DiagnosticsRow(label = "Default Writing Mode", value = prefs.defaultWritingMode)
                    DiagnosticsRow(label = "Suggestion Style Mode", value = prefs.suggestionStyle)
                }
            }

            // Section 4: Diagnostics Actions
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        viewModel.clearCache()
                        cacheSize = viewModel.getCacheSize()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Clear Query Cache")
                }

                Button(
                    onClick = {
                        viewModel.clearHistory()
                        dbSize = viewModel.getDatabaseSize()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Clear Suggestion Database")
                }

                FilledTonalButton(
                    onClick = {
                        val logText = viewModel.generateDiagnosticsLog()
                        val sendIntent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, logText)
                            type = "text/plain"
                        }
                        val shareIntent = Intent.createChooser(sendIntent, "Export Diagnostics Log")
                        shareIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        context.startActivity(shareIntent)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Export & Share Diagnostics Log")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun DiagnosticsRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
    }
}

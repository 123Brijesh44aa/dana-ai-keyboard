package com.bm.dana.feature.history

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bm.dana.common.components.EmptyState
import com.bm.dana.core.domain.model.SuggestionHistory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    viewModel: HistoryViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    var showSortMenu by remember { mutableStateOf(false) }
    var showExportMenu by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }

    val hasSelection = uiState.selectedIds.isNotEmpty()

    Scaffold(
        topBar = {
            if (hasSelection) {
                // Multi-select Action Bar
                TopAppBar(
                    title = { Text(text = "${uiState.selectedIds.size} Selected", fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = { viewModel.clearSelection() }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Clear selection")
                        }
                    },
                    actions = {
                        IconButton(onClick = { showExportMenu = true }) {
                            Icon(imageVector = Icons.Default.Share, contentDescription = "Share selected items")
                        }
                        IconButton(onClick = { viewModel.deleteSelectedItems() }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete selected items",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            } else {
                // Normal Action Bar
                TopAppBar(
                    title = { Text(text = "History Logs", fontWeight = FontWeight.Bold) },
                    actions = {
                        if (uiState.items.isNotEmpty() || uiState.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { showSortMenu = true }) {
                                Icon(imageVector = Icons.Default.MoreVert, contentDescription = "Sorting options")
                            }
                            IconButton(onClick = { showClearConfirm = true }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Clear all history logs",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground
                    )
                )
            }
        },
        modifier = modifier
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Search Input Field
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = { viewModel.setSearchQuery(it) },
                label = { Text("Search logs") },
                placeholder = { Text("Search original or improved text...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.setSearchQuery("") }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Clear search text")
                        }
                    }
                }
            )

            // Filtering Chips Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = !uiState.showFavoritesOnly,
                    onClick = { if (uiState.showFavoritesOnly) viewModel.toggleFavoritesOnly() },
                    label = { Text("All Logs") }
                )
                FilterChip(
                    selected = uiState.showFavoritesOnly,
                    onClick = { if (!uiState.showFavoritesOnly) viewModel.toggleFavoritesOnly() },
                    label = { Text("Favorites") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // History List
            if (uiState.items.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyState(
                        title = if (uiState.searchQuery.isNotEmpty() || uiState.showFavoritesOnly) "No Match Found" else "No Logs Compiled",
                        description = if (uiState.searchQuery.isNotEmpty() || uiState.showFavoritesOnly)
                            "Try modifying your filter parameters or search queries."
                            else "Your generated suggestions history will automatically compile here.",
                        icon = Icons.Default.Info
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.items, key = { it.id }) { item ->
                        val isSelected = uiState.selectedIds.contains(item.id)
                        HistoryItemCard(
                            item = item,
                            isSelected = isSelected,
                            onToggleSelect = { viewModel.toggleSelection(item.id) },
                            onToggleFavorite = { viewModel.toggleFavorite(item.id, item.isFavorite) },
                            onDelete = { viewModel.deleteHistoryItem(item.id) }
                        )
                    }
                }
            }
        }

        // Sorting Option Menu
        if (showSortMenu) {
            AlertDialog(
                onDismissRequest = { showSortMenu = false },
                title = { Text("Sort Logs By") },
                text = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        val options = listOf(
                            SortOption.DATE_DESC to "Date (Newest first)",
                            SortOption.DATE_ASC to "Date (Oldest first)",
                            SortOption.LENGTH_DESC to "Length (Longest first)",
                            SortOption.MODE to "Writing Mode"
                        )
                        options.forEach { (option, label) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.setSortBy(option)
                                        showSortMenu = false
                                    }
                                    .padding(vertical = 12.dp, horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = uiState.sortBy == option,
                                    onClick = {
                                        viewModel.setSortBy(option)
                                        showSortMenu = false
                                    }
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = label, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                },
                confirmButton = {}
            )
        }

        // Share / Export dialog
        if (showExportMenu) {
            val selectedLogs = uiState.items.filter { uiState.selectedIds.contains(it.id) }
            val targetLogs = if (selectedLogs.isNotEmpty()) selectedLogs else uiState.items

            AlertDialog(
                onDismissRequest = { showExportMenu = false },
                title = { Text("Export Selection") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Export format for ${targetLogs.size} logs:")
                        Button(
                            onClick = {
                                shareHistory(context, targetLogs, false)
                                showExportMenu = false
                                viewModel.clearSelection()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Export as Plain Text (TXT)")
                        }
                        Button(
                            onClick = {
                                shareHistory(context, targetLogs, true)
                                showExportMenu = false
                                viewModel.clearSelection()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Export as Markdown (MD)")
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showExportMenu = false }) {
                        Text("Cancel")
                    }
                }
            )
        }

        // Clear confirm dialog
        if (showClearConfirm) {
            AlertDialog(
                onDismissRequest = { showClearConfirm = false },
                title = { Text("Clear All History Logs?") },
                text = { Text("This will permanently purge all history data logs from the database. This action cannot be undone.") },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.clearHistory()
                            showClearConfirm = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Clear All")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showClearConfirm = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

private fun shareHistory(context: Context, items: List<SuggestionHistory>, isMarkdown: Boolean) {
    if (items.isEmpty()) return
    val text = if (isMarkdown) {
        items.joinToString("\n\n") { item ->
            "### Suggestion Log - ${Date(item.createdAt)}\n* **Mode**: ${item.mode}\n* **Model**: ${item.provider}\n* **Original**: `${item.originalText}`\n* **Improved**: `${item.improvedText}`"
        }
    } else {
        items.joinToString("\n\n") { item ->
            "Date: ${Date(item.createdAt)}\nMode: ${item.mode}\nModel: ${item.provider}\nOriginal: ${item.originalText}\nImproved: ${item.improvedText}"
        }
    }

    val sendIntent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_TEXT, text)
        type = "text/plain"
    }
    val shareIntent = Intent.createChooser(sendIntent, "Export History Log")
    shareIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(shareIntent)
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HistoryItemCard(
    item: SuggestionHistory,
    isSelected: Boolean,
    onToggleSelect: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dateFormatter = remember { SimpleDateFormat("MMM dd, yyyy - hh:mm a", Locale.getDefault()) }
    val formattedDate = dateFormatter.format(Date(item.createdAt))

    val borderStroke = if (isSelected) {
        CardDefaults.outlinedCardBorder(enabled = true).copy(
            brush = Brush.linearGradient(
                colors = listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.tertiary)
            )
        )
    } else {
        null
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onToggleSelect,
                onLongClick = onToggleSelect
            ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 2.dp),
        border = borderStroke,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = item.mode.replace("_", " "),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Favorite Toggle button
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            imageVector = if (item.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = if (item.isFavorite) "Remove from favorites" else "Add to favorites",
                            tint = if (item.isFavorite) Color.Red else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete item",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                }
            }

            // Original Card (Grey background style)
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Original Input",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = item.originalText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Improved Result Card (Primary background tint)
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Improved Result",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = item.improvedText,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Via ${item.provider}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = formattedDate,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

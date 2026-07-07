package com.bm.dana.feature.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bm.dana.core.domain.model.SuggestionHistory
import com.bm.dana.core.domain.repository.SuggestionHistoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class SortOption {
    DATE_DESC,
    DATE_ASC,
    LENGTH_DESC,
    MODE
}

data class HistoryUiState(
    val items: List<SuggestionHistory> = emptyList(),
    val searchQuery: String = "",
    val sortBy: SortOption = SortOption.DATE_DESC,
    val showFavoritesOnly: Boolean = false,
    val selectedIds: Set<Long> = emptySet()
)

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val repository: SuggestionHistoryRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _sortBy = MutableStateFlow(SortOption.DATE_DESC)
    private val _showFavoritesOnly = MutableStateFlow(false)
    private val _selectedIds = MutableStateFlow(emptySet<Long>())

    val uiState: StateFlow<HistoryUiState> = combine(
        repository.getHistory(),
        _searchQuery,
        _sortBy,
        _showFavoritesOnly,
        _selectedIds
    ) { list, query, sort, favsOnly, selected ->
        var filtered = list

        if (query.isNotBlank()) {
            val q = query.trim().lowercase()
            filtered = filtered.filter {
                it.originalText.lowercase().contains(q) || it.improvedText.lowercase().contains(q)
            }
        }

        if (favsOnly) {
            filtered = filtered.filter { it.isFavorite }
        }

        filtered = when (sort) {
            SortOption.DATE_DESC -> filtered.sortedByDescending { it.createdAt }
            SortOption.DATE_ASC -> filtered.sortedBy { it.createdAt }
            SortOption.LENGTH_DESC -> filtered.sortedByDescending { it.improvedText.length }
            SortOption.MODE -> filtered.sortedBy { it.mode }
        }

        HistoryUiState(
            items = filtered,
            searchQuery = query,
            sortBy = sort,
            showFavoritesOnly = favsOnly,
            selectedIds = selected
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HistoryUiState()
    )

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSortBy(option: SortOption) {
        _sortBy.value = option
    }

    fun toggleFavoritesOnly() {
        _showFavoritesOnly.value = !_showFavoritesOnly.value
    }

    fun toggleSelection(id: Long) {
        val current = _selectedIds.value
        _selectedIds.value = if (current.contains(id)) {
            current - id
        } else {
            current + id
        }
    }

    fun clearSelection() {
        _selectedIds.value = emptySet()
    }

    fun toggleFavorite(id: Long, currentStatus: Boolean) {
        viewModelScope.launch {
            repository.updateFavoriteStatus(id, !currentStatus)
        }
    }

    fun deleteHistoryItem(id: Long) {
        viewModelScope.launch {
            repository.deleteHistoryItem(id)
            // Clean selection set
            val selected = _selectedIds.value
            if (selected.contains(id)) {
                _selectedIds.value = selected - id
            }
        }
    }

    fun deleteSelectedItems() {
        val ids = _selectedIds.value.toList()
        if (ids.isEmpty()) return
        viewModelScope.launch {
            repository.deleteHistoryItems(ids)
            _selectedIds.value = emptySet()
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
            _selectedIds.value = emptySet()
        }
    }
}

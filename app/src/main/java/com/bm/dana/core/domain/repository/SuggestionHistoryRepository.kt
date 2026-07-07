package com.bm.dana.core.domain.repository

import com.bm.dana.core.domain.model.SuggestionHistory
import kotlinx.coroutines.flow.Flow

interface SuggestionHistoryRepository {
    fun getHistory(): Flow<List<SuggestionHistory>>
    suspend fun insertHistory(item: SuggestionHistory)
    suspend fun clearHistory()
    suspend fun deleteHistoryItem(id: Long)
    suspend fun deleteHistoryItems(ids: List<Long>)
    suspend fun updateFavoriteStatus(id: Long, isFavorite: Boolean)
}

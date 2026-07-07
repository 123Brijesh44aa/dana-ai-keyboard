package com.bm.dana.core.data.repository

import com.bm.dana.core.data.local.db.dao.SuggestionHistoryDao
import com.bm.dana.core.data.local.db.entity.SuggestionHistoryEntity
import com.bm.dana.core.domain.model.SuggestionHistory
import com.bm.dana.core.domain.repository.SuggestionHistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SuggestionHistoryRepositoryImpl @Inject constructor(
    private val dao: SuggestionHistoryDao
) : SuggestionHistoryRepository {

    override fun getHistory(): Flow<List<SuggestionHistory>> {
        return dao.getHistoryFlow().map { entities ->
            entities.map { entity ->
                SuggestionHistory(
                    id = entity.id,
                    originalText = entity.originalText,
                    improvedText = entity.improvedText,
                    mode = entity.mode,
                    provider = entity.provider,
                    createdAt = entity.createdAt,
                    isFavorite = entity.isFavorite
                )
            }
        }
    }

    override suspend fun insertHistory(item: SuggestionHistory) {
        dao.insertHistory(
            SuggestionHistoryEntity(
                originalText = item.originalText,
                improvedText = item.improvedText,
                mode = item.mode,
                provider = item.provider,
                createdAt = item.createdAt,
                isFavorite = item.isFavorite
            )
        )
    }

    override suspend fun clearHistory() {
        dao.clearHistory()
    }

    override suspend fun deleteHistoryItem(id: Long) {
        dao.deleteHistoryItem(id)
    }

    override suspend fun deleteHistoryItems(ids: List<Long>) {
        dao.deleteHistoryItems(ids)
    }

    override suspend fun updateFavoriteStatus(id: Long, isFavorite: Boolean) {
        dao.updateFavoriteStatus(id, isFavorite)
    }
}

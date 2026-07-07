package com.bm.dana.core.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.bm.dana.core.data.local.db.entity.SuggestionHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SuggestionHistoryDao {
    @Query("SELECT * FROM suggestion_history ORDER BY createdAt DESC")
    fun getHistoryFlow(): Flow<List<SuggestionHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(entity: SuggestionHistoryEntity)

    @Query("DELETE FROM suggestion_history WHERE id = :id")
    suspend fun deleteHistoryItem(id: Long)

    @Query("DELETE FROM suggestion_history WHERE id IN (:ids)")
    suspend fun deleteHistoryItems(ids: List<Long>)

    @Query("UPDATE suggestion_history SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavoriteStatus(id: Long, isFavorite: Boolean)

    @Query("DELETE FROM suggestion_history")
    suspend fun clearHistory()
}

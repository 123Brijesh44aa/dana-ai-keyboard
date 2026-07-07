package com.bm.dana.core.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.bm.dana.core.data.local.db.dao.SuggestionHistoryDao
import com.bm.dana.core.data.local.db.entity.SuggestionHistoryEntity

@Database(
    entities = [
        SuggestionHistoryEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class DanaDatabase : RoomDatabase() {
    abstract fun suggestionHistoryDao(): SuggestionHistoryDao
}

package com.bm.dana.core.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "suggestion_history")
data class SuggestionHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val originalText: String,
    val improvedText: String,
    val mode: String,
    val provider: String,
    val createdAt: Long,
    val isFavorite: Boolean = false
)

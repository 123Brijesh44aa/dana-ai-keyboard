# Chapter 34: History Logs System

## Purpose & Theory
Storing suggestion history allows users to review previously optimized text offline.
Dana integrates a persistent history system that records:
*   Original text.
*   Suggestions returned by the model.
*   Writing tone utilized (Casual, Academic, Professional, Grammar).
*   Bookmarked/Favorite status.

---

## Room Schema Walkthrough
Our history schema is declared in `SuggestionHistoryEntity.kt`:

```kotlin
@Entity(tableName = "suggestion_history")
data class SuggestionHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    @ColumnInfo(name = "original_text") val originalText: String,
    @ColumnInfo(name = "improved_text") val improvedText: String,
    val timestamp: Long,
    @ColumnInfo(name = "is_favorite", defaultValue = "0") val isFavorite: Boolean = false
)
```

DAO queries in [SuggestionHistoryDao.kt](file:///run/media/brijesh/D/kotlin_projects/Dana/app/src/main/java/com/bm/dana/core/data/local/db/dao/SuggestionHistoryDao.kt) expose these records as reactive flows, allowing the Compose UI to update automatically:
```kotlin
@Query("SELECT * FROM suggestion_history WHERE is_favorite = 1")
fun getFavoritesFlow(): Flow<List<SuggestionHistoryEntity>>
```\n
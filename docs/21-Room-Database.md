# Chapter 21: Room Local Database

## Purpose & Theory
**Room** is Google’s official Object Relational Mapping (ORM) library for SQLite. It provides compile-time checks for SQL queries, database migrations validation, and direct support for async returns (like Kotlin Coroutines `suspend` and `Flow`).

---

## Room Components in Dana

### 1. Database Entity
Represents the database table structure: [SuggestionHistoryEntity.kt](file:///run/media/brijesh/D/kotlin_projects/Dana/app/src/main/java/com/bm/dana/core/data/local/db/entity/SuggestionHistoryEntity.kt).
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

### 2. DAO (Data Access Object)
Declares database operation methods: [SuggestionHistoryDao.kt](file:///run/media/brijesh/D/kotlin_projects/Dana/app/src/main/java/com/bm/dana/core/data/local/db/dao/SuggestionHistoryDao.kt).
```kotlin
@Dao
interface SuggestionHistoryDao {
    @Query("SELECT * FROM suggestion_history ORDER BY timestamp DESC")
    fun getAllHistoryFlow(): Flow<List<SuggestionHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistoryItem(item: SuggestionHistoryEntity)
}
```

---

## Database Version Migrations
When database tables change structure (e.g., adding `isFavorite` boolean flag), you must increase the version number inside `DanaDatabase.kt`:
```kotlin
@Database(entities = [SuggestionHistoryEntity::class], version = 4, exportSchema = false)
abstract class DanaDatabase : RoomDatabase() { ... }
```
If you change schemas without updating the version, the app crashes at startup with `IllegalStateException: Room cannot verify the data integrity. Looks like you've changed schema but forgot to update the version number.`\n
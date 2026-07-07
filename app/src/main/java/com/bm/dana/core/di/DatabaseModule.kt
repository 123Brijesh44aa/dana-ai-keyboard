package com.bm.dana.core.di

import android.content.Context
import androidx.room.Room
import com.bm.dana.core.data.local.db.DanaDatabase
import com.bm.dana.core.data.local.db.dao.SuggestionHistoryDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDanaDatabase(
        @ApplicationContext context: Context
    ): DanaDatabase {
        return Room.databaseBuilder(
            context,
            DanaDatabase::class.java,
            "dana_database"
        ).fallbackToDestructiveMigration(dropAllTables = true).build()
    }

    @Provides
    @Singleton
    fun provideSuggestionHistoryDao(
        database: DanaDatabase
    ): SuggestionHistoryDao {
        return database.suggestionHistoryDao()
    }
}

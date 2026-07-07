package com.bm.dana.core.di

import com.bm.dana.core.domain.repository.ApiKeyRepository
import com.bm.dana.core.data.repository.ApiKeyRepositoryImpl
import com.bm.dana.core.data.local.datastore.SettingsRepositoryImpl
import com.bm.dana.core.data.repository.SuggestionHistoryRepositoryImpl
import com.bm.dana.core.domain.repository.SettingsRepository
import com.bm.dana.core.domain.repository.SuggestionHistoryRepository
import com.bm.dana.core.domain.repository.GeminiRepository
import com.bm.dana.core.data.repository.GeminiRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(
        impl: SettingsRepositoryImpl
    ): SettingsRepository

    @Binds
    @Singleton
    abstract fun bindSuggestionHistoryRepository(
        impl: SuggestionHistoryRepositoryImpl
    ): SuggestionHistoryRepository

    @Binds
    @Singleton
    abstract fun bindApiKeyRepository(
        impl: ApiKeyRepositoryImpl
    ): ApiKeyRepository

    @Binds
    @Singleton
    abstract fun bindGeminiRepository(
        impl: GeminiRepositoryImpl
    ): GeminiRepository
}

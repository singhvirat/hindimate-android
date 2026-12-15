package com.hindimate.di

import com.hindimate.data.repository.TransliterationRepositoryImpl
import com.hindimate.data.transliteration.AssetLexiconDataSource
import com.hindimate.data.transliteration.LexiconDataSource
import com.hindimate.data.transliteration.OfflineHindiTransliterationProvider
import com.hindimate.domain.repository.TransliterationProvider
import com.hindimate.domain.repository.TransliterationRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class TransliterationModule {

    @Binds
    @Singleton
    abstract fun bindLexiconDataSource(
        impl: AssetLexiconDataSource
    ): LexiconDataSource

    @Binds
    @Singleton
    abstract fun bindTransliterationProvider(
        impl: OfflineHindiTransliterationProvider
    ): TransliterationProvider

    @Binds
    @Singleton
    abstract fun bindTransliterationRepository(
        impl: TransliterationRepositoryImpl
    ): TransliterationRepository
}

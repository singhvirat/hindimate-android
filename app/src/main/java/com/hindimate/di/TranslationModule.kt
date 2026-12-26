package com.hindimate.di

import com.hindimate.core.network.AndroidNetworkMonitor
import com.hindimate.core.network.NetworkMonitor
import com.hindimate.data.repository.TranslationRepositoryImpl
import com.hindimate.data.translation.MlKitLanguageDetectionProvider
import com.hindimate.data.translation.MlKitTranslationProvider
import com.hindimate.data.translation.OfflineModelController
import com.hindimate.domain.repository.LanguageDetectionProvider
import com.hindimate.domain.repository.TranslationProvider
import com.hindimate.domain.repository.TranslationRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class TranslationModule {

    @Binds
    @Singleton
    abstract fun bindNetworkMonitor(impl: AndroidNetworkMonitor): NetworkMonitor

    @Binds
    @Singleton
    abstract fun bindTranslationProvider(impl: MlKitTranslationProvider): TranslationProvider

    @Binds
    @Singleton
    abstract fun bindOfflineModelController(impl: MlKitTranslationProvider): OfflineModelController

    @Binds
    @Singleton
    abstract fun bindLanguageDetectionProvider(
        impl: MlKitLanguageDetectionProvider
    ): LanguageDetectionProvider

    @Binds
    @Singleton
    abstract fun bindTranslationRepository(
        impl: TranslationRepositoryImpl
    ): TranslationRepository
}

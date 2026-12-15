package com.hindimate.di

import com.hindimate.core.common.AppDispatchers
import com.hindimate.core.common.DefaultAppDispatchers
import com.hindimate.core.preferences.AppPreferencesRepository
import com.hindimate.data.preferences.DataStoreAppPreferencesRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class CoreModule {

    @Binds
    @Singleton
    abstract fun bindAppDispatchers(impl: DefaultAppDispatchers): AppDispatchers

    @Binds
    @Singleton
    abstract fun bindAppPreferencesRepository(
        impl: DataStoreAppPreferencesRepository
    ): AppPreferencesRepository
}

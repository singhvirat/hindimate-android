package com.hindimate.di

import com.hindimate.data.billing.DefaultEntitlementRepository
import com.hindimate.data.writing.OfflineWritingAssistantProvider
import com.hindimate.domain.repository.EntitlementRepository
import com.hindimate.domain.repository.WritingAssistantProvider
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class MonetizationModule {

    @Binds
    @Singleton
    abstract fun bindEntitlementRepository(
        impl: DefaultEntitlementRepository
    ): EntitlementRepository

    @Binds
    @Singleton
    abstract fun bindWritingAssistantProvider(
        impl: OfflineWritingAssistantProvider
    ): WritingAssistantProvider
}

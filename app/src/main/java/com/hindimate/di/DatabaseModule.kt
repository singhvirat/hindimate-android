package com.hindimate.di

import android.content.Context
import androidx.room.Room
import com.hindimate.core.database.HindiMateDatabase
import com.hindimate.core.database.TranslationHistoryDao
import com.hindimate.data.repository.HistoryRepositoryImpl
import com.hindimate.domain.repository.HistoryRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DatabaseModule {

    @Binds
    @Singleton
    abstract fun bindHistoryRepository(impl: HistoryRepositoryImpl): HistoryRepository

    companion object {
        @Provides
        @Singleton
        fun provideHindiMateDatabase(
            @ApplicationContext context: Context
        ): HindiMateDatabase {
            return Room.databaseBuilder(
                context,
                HindiMateDatabase::class.java,
                HindiMateDatabase.DATABASE_NAME
            )
                .addMigrations(*HindiMateDatabase.ALL_MIGRATIONS)
                .build()
        }

        @Provides
        fun provideTranslationHistoryDao(database: HindiMateDatabase): TranslationHistoryDao {
            return database.translationHistoryDao()
        }
    }
}

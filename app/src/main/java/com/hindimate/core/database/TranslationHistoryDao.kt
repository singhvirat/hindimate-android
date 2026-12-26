package com.hindimate.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TranslationHistoryDao {

    @Query("SELECT * FROM translation_history ORDER BY created_at DESC")
    fun observeAll(): Flow<List<TranslationHistoryEntity>>

    @Query(
        """
        SELECT * FROM translation_history
        WHERE source_text LIKE '%' || :query || '%'
           OR translated_text LIKE '%' || :query || '%'
        ORDER BY created_at DESC
        """
    )
    fun search(query: String): Flow<List<TranslationHistoryEntity>>

    @Query("SELECT * FROM translation_history ORDER BY created_at DESC LIMIT :limit")
    fun observeRecent(limit: Int): Flow<List<TranslationHistoryEntity>>

    @Query("SELECT COUNT(*) FROM translation_history")
    fun observeCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: TranslationHistoryEntity): Long

    @Query("DELETE FROM translation_history WHERE id = :id")
    suspend fun deleteById(id: Long): Int

    @Query("DELETE FROM translation_history")
    suspend fun clearAll(): Int
}

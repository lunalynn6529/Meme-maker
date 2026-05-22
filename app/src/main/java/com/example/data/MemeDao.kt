package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MemeDao {
    @Query("SELECT * FROM meme_drafts ORDER BY timestamp DESC")
    fun getAllDrafts(): Flow<List<MemeDraft>>

    @Query("SELECT * FROM meme_drafts WHERE id = :id LIMIT 1")
    fun getDraftById(id: Int): Flow<MemeDraft?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDraft(draft: MemeDraft): Long

    @Delete
    suspend fun deleteDraft(draft: MemeDraft)
}

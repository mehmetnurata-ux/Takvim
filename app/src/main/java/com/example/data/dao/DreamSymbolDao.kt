package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.entity.DreamSymbolOverrideEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DreamSymbolDao {
    @Query("SELECT * FROM dream_symbol_overrides ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<DreamSymbolOverrideEntity>>

    @Query("SELECT * FROM dream_symbol_overrides ORDER BY updatedAt DESC")
    suspend fun getAll(): List<DreamSymbolOverrideEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: DreamSymbolOverrideEntity)

    @Query("DELETE FROM dream_symbol_overrides WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM dream_symbol_overrides")
    suspend fun deleteAll()
}

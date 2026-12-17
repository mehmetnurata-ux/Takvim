package com.example.data.dao

import androidx.room.*
import com.example.data.entity.CustomZikirEntity

@Dao
interface CustomZikirDao {
    @Query("SELECT * FROM custom_zikirs")
    suspend fun getAllCustomZikirs(): List<CustomZikirEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomZikir(zikir: CustomZikirEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllCustomZikirs(zikirs: List<CustomZikirEntity>)

    @Query("DELETE FROM custom_zikirs WHERE id = :id")
    suspend fun deleteCustomZikirById(id: String)

    @Query("DELETE FROM custom_zikirs WHERE categoryId = :categoryId")
    suspend fun deleteCustomZikirsByCategoryId(categoryId: String)

    @Query("DELETE FROM custom_zikirs")
    suspend fun deleteAllCustomZikirs()
}

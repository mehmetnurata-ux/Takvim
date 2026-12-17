package com.example.data.dao

import androidx.room.*
import com.example.data.entity.ZikirUserDataEntity

@Dao
interface ZikirUserDataDao {
    @Query("SELECT * FROM zikir_user_data")
    suspend fun getAll(): List<ZikirUserDataEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(data: ZikirUserDataEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(dataList: List<ZikirUserDataEntity>)

    @Query("DELETE FROM zikir_user_data WHERE cardNumber = :cardNumber")
    suspend fun deleteByCardNumber(cardNumber: Int)

    @Query("DELETE FROM zikir_user_data")
    suspend fun deleteAll()
}

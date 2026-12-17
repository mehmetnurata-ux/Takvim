package com.example.data.dao

import androidx.room.*
import com.example.data.entity.UserAnnotationEntity

@Dao
interface UserAnnotationDao {
    @Query("SELECT * FROM user_annotations")
    suspend fun getAll(): List<UserAnnotationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(annotations: List<UserAnnotationEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(annotation: UserAnnotationEntity)

    @Query("DELETE FROM user_annotations")
    suspend fun deleteAll()

    @Delete
    suspend fun delete(annotation: UserAnnotationEntity)
}

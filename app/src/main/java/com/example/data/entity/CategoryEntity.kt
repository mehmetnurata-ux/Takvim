package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val type: String, // "records" or "memorization"
    val coverImageUri: String?,
    val coverImageUri169: String? = null,
    val innerTitle: String? = null,
    val orderIndex: Int = 0,
    val parentCategoryId: String? = null
)

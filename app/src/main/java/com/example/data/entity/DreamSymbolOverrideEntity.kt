package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "dream_symbol_overrides")
data class DreamSymbolOverrideEntity(
    @PrimaryKey val id: String,
    val name: String,
    val categoryId: String,
    val aliasesCsv: String,
    val generalMeaning: String,
    val reflectionQuestion: String,
    val personalMeaning: String,
    val isCustom: Boolean,
    val isFavorite: Boolean,
    val updatedAt: Long
)

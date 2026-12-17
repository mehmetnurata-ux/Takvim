package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "custom_zikirs")
data class CustomZikirEntity(
    @PrimaryKey val id: String,
    val categoryId: String,
    val title: String,
    val cardSubtitle: String = "",
    val customNumber: String?,
    val arabicReading1: String,
    val arabicReading2: String,
    val turkishTranslation: String,
    val virtuesAndSecrets: String,
    val coverImageUri: String?,
    val coverImageUri169: String? = null,
    val visualNoteImageUris: String, // Joined by ","
    val userNote: String,
    val selectedArabicTextColor: String,
    val createdAt: Long
)

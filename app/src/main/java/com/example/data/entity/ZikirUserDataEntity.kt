package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "zikir_user_data")
data class ZikirUserDataEntity(
    @PrimaryKey val cardNumber: Int,
    val title: String?,
    val cardSubtitle: String? = null,
    val arabicReading1: String,
    val arabicReading2: String,
    val turkishTranslation: String,
    val virtuesAndSecrets: String,
    val userNote: String,
    val coverImageUri: String?,
    val coverImageUri169: String? = null,
    val visualNoteImageUris: String // Joined by ","
)

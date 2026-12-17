package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_annotations")
data class UserAnnotationEntity(
    @PrimaryKey val id: String,
    val verseId: String,
    val start: Int,
    val end: Int,
    val isBold: Boolean,
    val isItalic: Boolean,
    val isUnderline: Boolean,
    val colorHex: String?,
    val note: String?
)

package com.scanmaster.core.database.entity

import androidx.room.Entity
import androidx.room.Fts4

@Fts4(contentEntity = OcrTextEntity::class)
@Entity(tableName = "ocr_text_fts")
data class OcrFtsEntity(
    val extractedText: String,
)

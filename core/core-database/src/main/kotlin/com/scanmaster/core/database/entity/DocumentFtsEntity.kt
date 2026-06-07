package com.scanmaster.core.database.entity

import androidx.room.Entity
import androidx.room.Fts4

@Fts4(contentEntity = DocumentEntity::class)
@Entity(tableName = "documents_fts")
data class DocumentFtsEntity(
    val title: String,
    val tags: String,
)

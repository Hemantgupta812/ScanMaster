package com.scanmaster.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "documents")
data class DocumentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val thumbnailPath: String?,
    val pdfPath: String?,
    val pageCount: Int,
    val createdAt: Long,
    val updatedAt: Long,
    val fileSize: Long,
    val tags: String = "",
)

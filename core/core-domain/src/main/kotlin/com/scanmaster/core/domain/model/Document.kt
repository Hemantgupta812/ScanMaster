package com.scanmaster.core.domain.model

data class Document(
    val id: Long = 0,
    val title: String,
    val thumbnailPath: String?,
    val pdfPath: String?,
    val pageCount: Int,
    val createdAt: Long,
    val updatedAt: Long,
    val fileSize: Long,
    val tags: List<String> = emptyList(),
)

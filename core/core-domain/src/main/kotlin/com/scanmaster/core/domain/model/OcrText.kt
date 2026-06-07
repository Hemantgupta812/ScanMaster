package com.scanmaster.core.domain.model

data class OcrText(
    val id: Long = 0,
    val documentId: Long,
    val extractedText: String,
    val createdAt: Long,
)

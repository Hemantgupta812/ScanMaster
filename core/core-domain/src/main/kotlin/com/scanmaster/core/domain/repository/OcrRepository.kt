package com.scanmaster.core.domain.repository

import com.scanmaster.core.domain.model.OcrText
import kotlinx.coroutines.flow.Flow

interface OcrRepository {
    fun observeOcrText(documentId: Long): Flow<OcrText?>

    suspend fun saveOcrText(documentId: Long, text: String)

    suspend fun getOcrText(documentId: Long): OcrText?
}

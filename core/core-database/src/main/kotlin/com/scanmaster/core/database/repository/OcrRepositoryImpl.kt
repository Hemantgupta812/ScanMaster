package com.scanmaster.core.database.repository

import com.scanmaster.core.common.DispatchersProvider
import com.scanmaster.core.database.dao.OcrDao
import com.scanmaster.core.database.entity.OcrTextEntity
import com.scanmaster.core.database.mapper.toDomain
import com.scanmaster.core.domain.model.OcrText
import com.scanmaster.core.domain.repository.OcrRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OcrRepositoryImpl @Inject constructor(
    private val ocrDao: OcrDao,
    private val dispatchers: DispatchersProvider,
) : OcrRepository {

    override fun observeOcrText(documentId: Long): Flow<OcrText?> =
        ocrDao.observeByDocument(documentId).map { it?.toDomain() }.flowOn(dispatchers.io)

    override suspend fun saveOcrText(documentId: Long, text: String) {
        withContext(dispatchers.io) {
            ocrDao.insert(
                OcrTextEntity(
                    documentId = documentId,
                    extractedText = text,
                    createdAt = System.currentTimeMillis(),
                ),
            )
        }
    }

    override suspend fun getOcrText(documentId: Long): OcrText? = withContext(dispatchers.io) {
        ocrDao.getByDocument(documentId)?.toDomain()
    }
}

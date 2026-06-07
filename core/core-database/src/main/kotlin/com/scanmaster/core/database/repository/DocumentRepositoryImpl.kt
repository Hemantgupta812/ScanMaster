package com.scanmaster.core.database.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.scanmaster.core.common.DispatchersProvider
import com.scanmaster.core.database.dao.DocumentDao
import com.scanmaster.core.database.dao.PageDao
import com.scanmaster.core.database.mapper.toDomain
import com.scanmaster.core.database.mapper.toEntity
import com.scanmaster.core.domain.model.Document
import com.scanmaster.core.domain.model.DocumentCategory
import com.scanmaster.core.domain.model.DocumentSortOrder
import com.scanmaster.core.domain.model.DocumentStats
import com.scanmaster.core.domain.model.Page
import com.scanmaster.core.domain.repository.DocumentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DocumentRepositoryImpl @Inject constructor(
    private val documentDao: DocumentDao,
    private val pageDao: PageDao,
    private val dispatchers: DispatchersProvider,
) : DocumentRepository {

    override fun observeDocuments(
        category: DocumentCategory,
        sortOrder: DocumentSortOrder,
    ): Flow<PagingData<Document>> {
        val source = when (category) {
            DocumentCategory.ALL -> documentDao.pagingAll()
            DocumentCategory.PDFS -> documentDao.pagingPdfs()
            DocumentCategory.IMAGES -> documentDao.pagingImages()
            DocumentCategory.RECENT -> documentDao.pagingAll()
        }
        return Pager(
            config = PagingConfig(pageSize = 20, enablePlaceholders = false),
            pagingSourceFactory = { source },
        ).flow
            .map { paging -> paging.map { it.toDomain() } }
            .flowOn(dispatchers.io)
    }

    override fun observeRecentDocuments(limit: Int): Flow<List<Document>> =
        documentDao.observeRecent(limit).map { list -> list.map { it.toDomain() } }
            .flowOn(dispatchers.io)

    override fun observeDocument(id: Long): Flow<Document?> =
        documentDao.observeById(id).map { it?.toDomain() }.flowOn(dispatchers.io)

    override fun observePages(documentId: Long): Flow<List<Page>> =
        pageDao.observeByDocument(documentId).map { list -> list.map { it.toDomain() } }
            .flowOn(dispatchers.io)

    override fun observeStats(): Flow<DocumentStats> = combine(
        documentDao.observeDocumentCount(),
        documentDao.observeTotalPageCount(),
        documentDao.observeTotalFileSize(),
    ) { count, pages, size ->
        DocumentStats(count, pages, size)
    }.flowOn(dispatchers.io)

    override suspend fun getDocument(id: Long): Document? = withContext(dispatchers.io) {
        documentDao.getById(id)?.toDomain()
    }

    override suspend fun createDocument(title: String, pages: List<Page>): Long =
        withContext(dispatchers.io) {
            val now = System.currentTimeMillis()
            val docId = documentDao.insert(
                Document(
                    title = title,
                    thumbnailPath = pages.firstOrNull()?.imagePath,
                    pdfPath = null,
                    pageCount = pages.size,
                    createdAt = now,
                    updatedAt = now,
                    fileSize = 0,
                ).toEntity(),
            )
            pageDao.insertAll(pages.map { it.copy(documentId = docId).toEntity() })
            docId
        }

    override suspend fun updateDocument(document: Document) = withContext(dispatchers.io) {
        documentDao.update(document.toEntity())
    }

    override suspend fun renameDocument(id: Long, newTitle: String) {
        withContext(dispatchers.io) {
            documentDao.getById(id)?.let { entity ->
                documentDao.update(entity.copy(title = newTitle, updatedAt = System.currentTimeMillis()))
            }
        }
    }

    override suspend fun deleteDocument(id: Long) = withContext(dispatchers.io) {
        documentDao.deleteById(id)
    }

    override suspend fun duplicateDocument(id: Long): Long = withContext(dispatchers.io) {
        val original = documentDao.getById(id) ?: return@withContext -1L
        val pages = pageDao.getByDocument(id)
        val now = System.currentTimeMillis()
        val newId = documentDao.insert(
            original.copy(
                id = 0,
                title = "${original.title} (Copy)",
                createdAt = now,
                updatedAt = now,
            ),
        )
        pageDao.insertAll(
            pages.map { page ->
                page.copy(id = 0, documentId = newId)
            },
        )
        newId
    }

    override suspend fun updatePage(page: Page) = withContext(dispatchers.io) {
        pageDao.update(page.toEntity())
    }

    override suspend fun deletePage(pageId: Long) = withContext(dispatchers.io) {
        pageDao.deleteById(pageId)
    }
}

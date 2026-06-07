package com.scanmaster.core.domain.repository

import androidx.paging.PagingData
import com.scanmaster.core.domain.model.Document
import com.scanmaster.core.domain.model.DocumentCategory
import com.scanmaster.core.domain.model.DocumentSortOrder
import com.scanmaster.core.domain.model.DocumentStats
import com.scanmaster.core.domain.model.Page
import kotlinx.coroutines.flow.Flow

interface DocumentRepository {
    fun observeDocuments(
        category: DocumentCategory = DocumentCategory.ALL,
        sortOrder: DocumentSortOrder = DocumentSortOrder.DATE_DESC,
    ): Flow<PagingData<Document>>

    fun observeRecentDocuments(limit: Int = 10): Flow<List<Document>>

    fun observeDocument(id: Long): Flow<Document?>

    fun observePages(documentId: Long): Flow<List<Page>>

    fun observeStats(): Flow<DocumentStats>

    suspend fun getDocument(id: Long): Document?

    suspend fun createDocument(title: String, pages: List<Page>): Long

    suspend fun updateDocument(document: Document)

    suspend fun renameDocument(id: Long, newTitle: String)

    suspend fun deleteDocument(id: Long)

    suspend fun duplicateDocument(id: Long): Long

    suspend fun updatePage(page: Page)

    suspend fun deletePage(pageId: Long)
}

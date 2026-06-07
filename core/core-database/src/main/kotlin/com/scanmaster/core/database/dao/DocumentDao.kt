package com.scanmaster.core.database.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.scanmaster.core.database.entity.DocumentEntity
import com.scanmaster.core.database.entity.PageEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DocumentDao {

    @Query("SELECT * FROM documents ORDER BY updatedAt DESC")
    fun pagingAll(): PagingSource<Int, DocumentEntity>

    @Query("SELECT * FROM documents WHERE pdfPath IS NOT NULL ORDER BY updatedAt DESC")
    fun pagingPdfs(): PagingSource<Int, DocumentEntity>

    @Query("SELECT * FROM documents WHERE pdfPath IS NULL ORDER BY updatedAt DESC")
    fun pagingImages(): PagingSource<Int, DocumentEntity>

    @Query("SELECT * FROM documents ORDER BY updatedAt DESC LIMIT :limit")
    fun observeRecent(limit: Int): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents WHERE id = :id")
    fun observeById(id: Long): Flow<DocumentEntity?>

    @Query("SELECT * FROM documents WHERE id = :id")
    suspend fun getById(id: Long): DocumentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(document: DocumentEntity): Long

    @Update
    suspend fun update(document: DocumentEntity)

    @Query("DELETE FROM documents WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT COUNT(*) FROM documents")
    fun observeDocumentCount(): Flow<Int>

    @Query("SELECT COALESCE(SUM(fileSize), 0) FROM documents")
    fun observeTotalFileSize(): Flow<Long>

    @Query("SELECT COALESCE(SUM(pageCount), 0) FROM documents")
    fun observeTotalPageCount(): Flow<Int>

    @Query(
        """
        SELECT d.* FROM documents d
        INNER JOIN documents_fts fts ON d.rowid = fts.rowid
        WHERE documents_fts MATCH :query
        UNION
        SELECT d.* FROM documents d
        INNER JOIN ocr_text o ON d.id = o.documentId
        INNER JOIN ocr_text_fts ofs ON o.rowid = ofs.rowid
        WHERE ocr_text_fts MATCH :query
        ORDER BY d.updatedAt DESC
        """,
    )
    fun search(query: String): Flow<List<DocumentEntity>>
}

@Dao
interface PageDao {

    @Query("SELECT * FROM pages WHERE documentId = :documentId ORDER BY pageOrder ASC")
    fun observeByDocument(documentId: Long): Flow<List<PageEntity>>

    @Query("SELECT * FROM pages WHERE documentId = :documentId ORDER BY pageOrder ASC")
    suspend fun getByDocument(documentId: Long): List<PageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(page: PageEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(pages: List<PageEntity>)

    @Update
    suspend fun update(page: PageEntity)

    @Query("DELETE FROM pages WHERE id = :id")
    suspend fun deleteById(id: Long)
}

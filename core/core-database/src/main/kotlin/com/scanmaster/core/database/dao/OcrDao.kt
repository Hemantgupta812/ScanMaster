package com.scanmaster.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.scanmaster.core.database.entity.OcrTextEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface OcrDao {

    @Query("SELECT * FROM ocr_text WHERE documentId = :documentId")
    fun observeByDocument(documentId: Long): Flow<OcrTextEntity?>

    @Query("SELECT * FROM ocr_text WHERE documentId = :documentId")
    suspend fun getByDocument(documentId: Long): OcrTextEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(ocr: OcrTextEntity): Long
}

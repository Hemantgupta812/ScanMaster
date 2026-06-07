package com.scanmaster.app

import com.scanmaster.core.database.entity.DocumentEntity
import com.scanmaster.core.database.mapper.toDomain
import com.scanmaster.core.database.mapper.toEntity
import com.scanmaster.core.domain.model.Document
import org.junit.Assert.assertEquals
import org.junit.Test

class DocumentMapperTest {

    @Test
    fun `maps document entity to domain and back`() {
        val entity = DocumentEntity(
            id = 1,
            title = "Invoice",
            thumbnailPath = "/thumb.jpg",
            pdfPath = "/doc.pdf",
            pageCount = 2,
            createdAt = 1000,
            updatedAt = 2000,
            fileSize = 4096,
            tags = "work,finance",
        )
        val domain = entity.toDomain()
        assertEquals(listOf("work", "finance"), domain.tags)
        assertEquals(entity.title, domain.toEntity().title)
    }
}

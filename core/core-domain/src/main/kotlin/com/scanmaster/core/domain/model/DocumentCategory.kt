package com.scanmaster.core.domain.model

enum class DocumentCategory {
    ALL,
    PDFS,
    IMAGES,
    RECENT,
}

enum class DocumentSortOrder {
    DATE_DESC,
    DATE_ASC,
    NAME_ASC,
    NAME_DESC,
    SIZE_DESC,
}

data class DocumentStats(
    val totalDocuments: Int,
    val totalPages: Int,
    val totalStorageBytes: Long,
)

package com.scanmaster.core.domain.repository

import com.scanmaster.core.domain.model.Document
import kotlinx.coroutines.flow.Flow

interface SearchRepository {
    fun search(query: String): Flow<List<Document>>
}

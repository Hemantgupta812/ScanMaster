package com.scanmaster.core.database.repository

import com.scanmaster.core.common.DispatchersProvider
import com.scanmaster.core.database.dao.DocumentDao
import com.scanmaster.core.database.mapper.toDomain
import com.scanmaster.core.domain.model.Document
import com.scanmaster.core.domain.repository.SearchRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SearchRepositoryImpl @Inject constructor(
    private val documentDao: DocumentDao,
    private val dispatchers: DispatchersProvider,
) : SearchRepository {

    override fun search(query: String): Flow<List<Document>> {
        val ftsQuery = query.trim()
            .split("\\s+".toRegex())
            .filter { it.isNotBlank() }
            .joinToString(" ") { "$it*" }
        return documentDao.search(ftsQuery)
            .map { entities -> entities.map { it.toDomain() } }
            .flowOn(dispatchers.io)
    }
}

package com.scanmaster.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.scanmaster.core.domain.model.Document
import com.scanmaster.core.domain.model.DocumentStats
import com.scanmaster.core.domain.repository.DocumentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val searchQuery: String = "",
    val isGridView: Boolean = true,
    val stats: DocumentStats = DocumentStats(0, 0, 0),
    val recentDocuments: List<Document> = emptyList(),
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val documentRepository: DocumentRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    val documents = documentRepository.observeDocuments()
        .cachedIn(viewModelScope)

    val recentDocuments = documentRepository.observeRecentDocuments(6)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val stats = documentRepository.observeStats()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DocumentStats(0, 0, 0))

    init {
        viewModelScope.launch {
            recentDocuments.collect { docs ->
                _uiState.update { it.copy(recentDocuments = docs) }
            }
        }
        viewModelScope.launch {
            stats.collect { s -> _uiState.update { it.copy(stats = s) } }
        }
    }

    fun deleteDocument(id: Long) {
        viewModelScope.launch { documentRepository.deleteDocument(id) }
    }

    fun renameDocument(id: Long, newTitle: String) {
        val title = newTitle.trim()
        if (title.isBlank()) return
        viewModelScope.launch { documentRepository.renameDocument(id, title) }
    }
}

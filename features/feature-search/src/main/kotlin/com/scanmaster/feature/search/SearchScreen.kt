package com.scanmaster.feature.search

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.scanmaster.core.domain.model.Document
import com.scanmaster.core.domain.repository.SearchRepository
import com.scanmaster.core.ui.components.DocumentCard
import com.scanmaster.core.ui.components.ScanMasterSearchBar
import com.scanmaster.core.ui.components.ScanMasterTopBar
import dagger.hilt.android.lifecycle.HiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchRepository: SearchRepository,
) : ViewModel() {
    private val _results = MutableStateFlow<List<Document>>(emptyList())
    val results: StateFlow<List<Document>> = _results.asStateFlow()

    fun search(query: String) {
        viewModelScope.launch {
            searchRepository.search(query).collect { _results.value = it }
        }
    }
}

@Composable
fun SearchScreen(
    initialQuery: String = "",
    onDocumentClick: (Long) -> Unit,
    onBack: () -> Unit,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    var query by remember { mutableStateOf(initialQuery) }
    val results by viewModel.results.collectAsStateWithLifecycle()

    LaunchedEffect(initialQuery) {
        if (initialQuery.isNotBlank()) viewModel.search(initialQuery)
    }

    Scaffold(
        topBar = { ScanMasterTopBar("Search", showBack = true, onBack = onBack) },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            item {
                ScanMasterSearchBar(
                    query = query,
                    onQueryChange = {
                        query = it
                        if (it.length >= 2) viewModel.search(it)
                    },
                    placeholder = "Search title, OCR, tags…",
                )
            }
            items(results, key = { it.id }) { doc ->
                DocumentCard(document = doc, onClick = { onDocumentClick(doc.id) })
            }
        }
    }
}

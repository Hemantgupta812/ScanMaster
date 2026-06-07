package com.scanmaster.feature.files

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.scanmaster.core.domain.repository.DocumentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class FilesViewModel @Inject constructor(
    documentRepository: DocumentRepository,
) : ViewModel() {
    val documents = documentRepository.observeDocuments()
        .cachedIn(viewModelScope)
}

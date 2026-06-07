package com.scanmaster.feature.pdf

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.scanmaster.core.designsystem.theme.ScanMasterTeal
import com.scanmaster.core.domain.model.Document
import com.scanmaster.core.domain.repository.DocumentRepository
import com.scanmaster.core.ui.components.ScanMasterTopBar
import com.scanmaster.core.utils.pdf.PdfGenerator
import com.scanmaster.core.utils.pdf.PdfPageRenderer
import dagger.hilt.android.lifecycle.HiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.scanmaster.core.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

data class PdfUiState(
    val pdfPath: String? = null,
    val documentTitle: String = "",
    val pageCount: Int = 0,
    val fileSizeKb: Long = 0,
    val isGenerating: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class PdfViewModel @Inject constructor(
    private val documentRepository: DocumentRepository,
    private val settingsRepository: SettingsRepository,
    private val pdfGenerator: PdfGenerator,
    val pdfPageRenderer: PdfPageRenderer,
) : ViewModel() {
    private val _state = MutableStateFlow(PdfUiState())
    val state: StateFlow<PdfUiState> = _state.asStateFlow()

    fun generate(documentId: Long) {
        viewModelScope.launch {
            _state.value = PdfUiState(isGenerating = true)
            try {
                val pages = documentRepository.observePages(documentId).first()
                val settings = settingsRepository.observeSettings().first()
                val paths = pages.map { it.imagePath }
                val doc = documentRepository.getDocument(documentId)
                if (paths.isEmpty()) {
                    _state.value = PdfUiState(error = "No pages found", isGenerating = false)
                    return@launch
                }
                val safeName = (doc?.title ?: "document_$documentId")
                    .replace(Regex("[^a-zA-Z0-9._-]"), "_")
                val path = pdfGenerator.generatePdf(
                    imagePaths = paths,
                    fileName = safeName,
                    compression = settings.compressionLevel,
                )
                val fileSize = File(path).length()
                documentRepository.updateDocument(
                    (doc ?: Document(
                        id = documentId,
                        title = safeName,
                        thumbnailPath = null,
                        pdfPath = path,
                        pageCount = paths.size,
                        createdAt = System.currentTimeMillis(),
                        updatedAt = System.currentTimeMillis(),
                        fileSize = fileSize,
                    )).copy(
                        pdfPath = path,
                        updatedAt = System.currentTimeMillis(),
                        fileSize = fileSize,
                        pageCount = paths.size,
                    ),
                )
                _state.value = PdfUiState(
                    pdfPath = path,
                    documentTitle = doc?.title ?: safeName,
                    pageCount = paths.size,
                    fileSizeKb = fileSize / 1024,
                    isGenerating = false,
                )
            } catch (e: Exception) {
                _state.value = PdfUiState(error = e.message, isGenerating = false)
            }
        }
    }
}

@Composable
fun PdfPreviewScreen(
    documentId: Long,
    onBack: () -> Unit,
    onDone: () -> Unit,
    viewModel: PdfViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(documentId) { viewModel.generate(documentId) }

    Scaffold(
        topBar = { ScanMasterTopBar("PDF Ready", showBack = true, onBack = onBack) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            when {
                state.isGenerating -> {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        CircularProgressIndicator(
                            color = ScanMasterTeal,
                            modifier = Modifier.size(40.dp),
                            strokeWidth = 3.dp,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Creating PDF…", color = MaterialTheme.colorScheme.onSurface)
                    }
                }
                state.error != null -> {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            "Error: ${state.error}",
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
                state.pdfPath != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                    ) {
                        Text(
                            state.documentTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = ScanMasterTeal,
                        )
                        Text(
                            "${state.pageCount} page(s) · ${state.fileSizeKb} KB",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    PdfDocumentViewer(
                        pdfPath = state.pdfPath!!,
                        pageCount = state.pageCount,
                        pdfPageRenderer = viewModel.pdfPageRenderer,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                    )
                }
            }

            if (state.pdfPath != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 24.dp, vertical = 12.dp),
                ) {
                    Button(
                        onClick = {
                            val path = state.pdfPath ?: return@Button
                            val uri = FileProvider.getUriForFile(
                                context,
                                "${context.packageName}.fileprovider",
                                File(path),
                            )
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "application/pdf"
                                putExtra(Intent.EXTRA_STREAM, uri)
                                putExtra(Intent.EXTRA_SUBJECT, state.documentTitle)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share PDF"))
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = ScanMasterTeal),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, tint = Color.White)
                        Text("Share PDF", color = Color.White, modifier = Modifier.padding(start = 8.dp))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onDone,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text("Done", color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }
    }
}

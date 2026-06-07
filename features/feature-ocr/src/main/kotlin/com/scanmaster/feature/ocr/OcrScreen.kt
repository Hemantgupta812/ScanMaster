package com.scanmaster.feature.ocr

import android.graphics.BitmapFactory
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.scanmaster.core.domain.repository.OcrRepository
import com.scanmaster.core.ui.components.ScanMasterTopBar
import dagger.hilt.android.lifecycle.HiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import kotlin.coroutines.resume

@HiltViewModel
class OcrViewModel @Inject constructor(
    private val ocrRepository: OcrRepository,
) : ViewModel() {
    fun save(documentId: Long, text: String) {
        viewModelScope.launch { ocrRepository.saveOcrText(documentId, text) }
    }
}

@Composable
fun OcrScreen(
    documentId: Long,
    imagePath: String,
    onBack: () -> Unit,
    viewModel: OcrViewModel = hiltViewModel(),
) {
    var text by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(true) }
    val recognizer = remember { TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS) }

    LaunchedEffect(imagePath) {
        loading = true
        val bitmap = BitmapFactory.decodeFile(imagePath)
        if (bitmap != null) {
            val image = InputImage.fromBitmap(bitmap, 0)
            val result = suspendCancellableCoroutine<com.google.mlkit.vision.text.Text?> { cont ->
                recognizer.process(image)
                    .addOnSuccessListener { cont.resume(it) }
                    .addOnFailureListener { cont.resume(null) }
            } ?: return@LaunchedEffect
            text = result.text
            viewModel.save(documentId, text)
        }
        loading = false
    }

    Scaffold(
        topBar = { ScanMasterTopBar("OCR", showBack = true, onBack = onBack) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
        ) {
            if (loading) {
                CircularProgressIndicator()
            } else {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    label = { Text("Extracted text") },
                )
                Button(
                    onClick = { viewModel.save(documentId, text) },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                ) {
                    Text("Save to document")
                }
            }
        }
    }
}

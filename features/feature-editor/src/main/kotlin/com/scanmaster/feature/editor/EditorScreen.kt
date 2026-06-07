package com.scanmaster.feature.editor

import android.graphics.BitmapFactory
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.RotateLeft
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.scanmaster.core.designsystem.theme.ScanMasterEditorBackground
import com.scanmaster.core.designsystem.theme.ScanMasterTeal
import com.scanmaster.core.domain.model.FilterType
import dagger.hilt.android.lifecycle.HiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.scanmaster.core.utils.opencv.ImageFilterProcessor
import com.scanmaster.core.utils.storage.StorageManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class EditorUiState(
    val previewPath: String = "",
    val isProcessing: Boolean = false,
)

data class FilterOption(val type: FilterType, val label: String)

private val editorFilters = listOf(
    FilterOption(FilterType.ORIGINAL, "Original"),
    FilterOption(FilterType.MAGIC_COLOR, "Enhance"),
    FilterOption(FilterType.BLACK_AND_WHITE, "B & W"),
    FilterOption(FilterType.GRAYSCALE, "Gray"),
)

@HiltViewModel
class EditorViewModel @Inject constructor(
    private val filterProcessor: ImageFilterProcessor,
    private val storageManager: StorageManager,
) : ViewModel() {
    private val _state = MutableStateFlow(EditorUiState())
    val state: StateFlow<EditorUiState> = _state.asStateFlow()
    private var sourcePath: String = ""

    fun load(path: String) {
        sourcePath = path
        _state.value = EditorUiState(previewPath = path)
    }

    fun apply(filter: FilterType) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isProcessing = true)
            val output = withContext(Dispatchers.Default) {
                val bitmap = BitmapFactory.decodeFile(sourcePath) ?: return@withContext sourcePath
                val filtered = filterProcessor.applyFilter(bitmap, filter)
                storageManager.saveBitmap(filtered)
            }
            sourcePath = output
            _state.value = EditorUiState(previewPath = output, isProcessing = false)
        }
    }

    fun rotateLeft() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isProcessing = true)
            val path = _state.value.previewPath.ifBlank { sourcePath }
            val output = withContext(Dispatchers.Default) {
                val bitmap = BitmapFactory.decodeFile(path) ?: return@withContext path
                val rotated = filterProcessor.rotate(bitmap, -90)
                storageManager.saveBitmap(rotated)
            }
            sourcePath = output
            _state.value = EditorUiState(previewPath = output, isProcessing = false)
        }
    }

    fun currentOutputPath(): String = _state.value.previewPath.ifBlank { sourcePath }
}

@Composable
fun EditorScreen(
    imagePaths: List<String>,
    documentTitle: String,
    onTitleChange: (String) -> Unit,
    currentPageIndex: Int,
    onPageChange: (Int) -> Unit,
    isSavingPdf: Boolean,
    onCrop: () -> Unit,
    onSavePdf: (String) -> Unit,
    onBack: () -> Unit,
    viewModel: EditorViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var selectedFilter by remember { mutableIntStateOf(0) }
    var title by remember(documentTitle) { mutableStateOf(documentTitle) }
    val currentPath = imagePaths.getOrElse(currentPageIndex) { "" }
    val isBusy = state.isProcessing || isSavingPdf
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        disabledTextColor = Color.White.copy(alpha = 0.6f),
        focusedBorderColor = ScanMasterTeal,
        unfocusedBorderColor = Color(0xFF888888),
        focusedLabelColor = ScanMasterTeal,
        unfocusedLabelColor = Color(0xFFBBBBBB),
        cursorColor = ScanMasterTeal,
        focusedContainerColor = Color(0xFF2A2A2A),
        unfocusedContainerColor = Color(0xFF2A2A2A),
    )

    LaunchedEffect(currentPath) {
        if (currentPath.isNotBlank()) viewModel.load(currentPath)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScanMasterEditorBackground),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack, enabled = !isBusy) {
                Icon(Icons.Default.Close, contentDescription = "Back", tint = Color.White)
            }
            Text(
                text = "Edit & Save PDF",
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
            )
        }

        OutlinedTextField(
            value = title,
            onValueChange = {
                title = it
                onTitleChange(it)
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            singleLine = true,
            enabled = !isBusy,
            label = { Text("PDF name") },
            placeholder = { Text("Enter PDF file name") },
            colors = fieldColors,
            shape = RoundedCornerShape(12.dp),
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            AsyncImage(
                model = state.previewPath.ifBlank { currentPath },
                contentDescription = "Document preview",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit,
            )
            if (state.isProcessing) {
                CircularProgressIndicator(
                    modifier = Modifier.size(36.dp),
                    color = ScanMasterTeal,
                    strokeWidth = 3.dp,
                )
            }
        }

        if (imagePaths.size > 1) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = { if (currentPageIndex > 0) onPageChange(currentPageIndex - 1) },
                    enabled = currentPageIndex > 0 && !isBusy,
                ) {
                    Text("<", color = Color.White)
                }
                Text(
                    "Page ${currentPageIndex + 1} / ${imagePaths.size}",
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                IconButton(
                    onClick = { if (currentPageIndex < imagePaths.lastIndex) onPageChange(currentPageIndex + 1) },
                    enabled = currentPageIndex < imagePaths.lastIndex && !isBusy,
                ) {
                    Text(">", color = Color.White)
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(vertical = 8.dp, horizontal = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            editorFilters.forEachIndexed { index, filter ->
                val selected = selectedFilter == index
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(enabled = !isBusy) {
                            selectedFilter = index
                            viewModel.apply(filter.type)
                        }
                        .then(
                            if (selected) Modifier.border(2.dp, ScanMasterTeal, RoundedCornerShape(8.dp))
                            else Modifier,
                        ),
                    color = if (selected) ScanMasterTeal else Color(0xFF333333),
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text(
                        filter.label,
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                }
            }
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),
            color = Color(0xFF1A1A1A),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                EditorTool(
                    icon = Icons.AutoMirrored.Filled.RotateLeft,
                    label = "Rotate",
                    enabled = !isBusy,
                    onClick = { viewModel.rotateLeft() },
                )
                EditorTool(
                    icon = Icons.Default.Crop,
                    label = "Crop",
                    enabled = !isBusy,
                    onClick = onCrop,
                )
                Button(
                    onClick = { onSavePdf(viewModel.currentOutputPath()) },
                    enabled = !isBusy && currentPath.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = ScanMasterTeal),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.padding(start = 8.dp),
                ) {
                    if (isSavingPdf) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = Color.White,
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Icon(
                            Icons.Default.PictureAsPdf,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Text(
                        if (isSavingPdf) "Saving…" else "Save PDF",
                        color = Color.White,
                        modifier = Modifier.padding(start = 6.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun EditorTool(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 4.dp),
    ) {
        Icon(
            icon,
            contentDescription = label,
            tint = if (enabled) Color.White else Color.Gray,
            modifier = Modifier.size(28.dp),
        )
        Text(
            label,
            color = if (enabled) Color(0xFFBBBBBB) else Color.Gray,
            style = MaterialTheme.typography.labelSmall,
        )
    }
}

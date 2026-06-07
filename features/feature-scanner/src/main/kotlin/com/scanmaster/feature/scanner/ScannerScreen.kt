package com.scanmaster.feature.scanner

import android.graphics.PointF
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.scanmaster.core.designsystem.theme.ScanMasterCameraBackground
import com.scanmaster.core.designsystem.theme.ScanMasterTeal
import com.scanmaster.core.utils.image.ImageOrientationUtils
import com.scanmaster.core.utils.opencv.DocumentEdgeDetector
import com.scanmaster.core.utils.storage.StorageManager
import dagger.hilt.android.lifecycle.HiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class ScannerUiState(
    val imagePath: String = "",
    val isProcessing: Boolean = false,
)

@HiltViewModel
class ScannerViewModel @Inject constructor(
    private val edgeDetector: DocumentEdgeDetector,
    private val storageManager: StorageManager,
) : ViewModel() {
    private val _state = MutableStateFlow(ScannerUiState())
    val state: StateFlow<ScannerUiState> = _state.asStateFlow()

    fun setSource(path: String) {
        _state.value = ScannerUiState(imagePath = path)
    }

    fun applyManualCrop(
        corners: List<PointF>,
        onResult: (String) -> Unit,
    ) {
        val path = _state.value.imagePath
        if (path.isBlank() || corners.size != 4) {
            onResult(path)
            return
        }
        viewModelScope.launch {
            _state.value = _state.value.copy(isProcessing = true)
            val result = withContext(Dispatchers.Default) {
                val bitmap = ImageOrientationUtils.decodeOrientedBitmap(path) ?: return@withContext path
                val cropped = edgeDetector.perspectiveCrop(bitmap, corners)
                storageManager.saveBitmap(cropped)
            }
            _state.value = _state.value.copy(isProcessing = false)
            onResult(result)
        }
    }
}

@Composable
fun ScannerScreen(
    imagePath: String,
    onContinue: (String) -> Unit,
    onBack: () -> Unit,
    viewModel: ScannerViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var corners by remember { mutableStateOf<List<PointF>>(emptyList()) }
    var resetToken by remember { mutableIntStateOf(0) }

    LaunchedEffect(imagePath) { viewModel.setSource(imagePath) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ScanMasterCameraBackground),
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.align(Alignment.TopStart).padding(8.dp),
        ) {
            Icon(Icons.Default.Close, contentDescription = "Back", tint = Color.White)
        }

        Text(
            text = "Drag corners to crop",
            color = Color.White,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 56.dp),
        )

        if (state.imagePath.isNotBlank()) {
            ManualCropView(
                imagePath = state.imagePath,
                resetToken = resetToken,
                onCornersReady = { corners = it },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 80.dp, bottom = 120.dp),
            )
        }

        if (state.isProcessing) {
            CircularProgressIndicator(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(36.dp),
                color = ScanMasterTeal,
                strokeWidth = 3.dp,
            )
        }

        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding(),
            color = Color(0xFF1A1A1A),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                OutlinedButton(
                    onClick = { resetToken++ },
                    enabled = !state.isProcessing,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, tint = Color.White)
                    Text("Reset", color = Color.White, modifier = Modifier.padding(start = 6.dp))
                }
                Button(
                    onClick = {
                        if (corners.size == 4) {
                            viewModel.applyManualCrop(corners, onContinue)
                        } else {
                            onContinue(state.imagePath)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    enabled = !state.isProcessing && corners.size == 4,
                    colors = ButtonDefaults.buttonColors(containerColor = ScanMasterTeal),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text("Next", color = Color.White)
                }
            }
        }
    }
}

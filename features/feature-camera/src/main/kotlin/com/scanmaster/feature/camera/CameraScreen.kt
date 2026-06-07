package com.scanmaster.feature.camera

import android.Manifest
import android.content.pm.PackageManager
import android.view.Surface
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.core.UseCaseGroup
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.scanmaster.core.designsystem.theme.ScanMasterCameraBackground
import com.scanmaster.core.designsystem.theme.ScanMasterTeal
import com.scanmaster.core.utils.image.ImageOrientationUtils
import java.io.File
import java.util.concurrent.Executors

@Composable
fun CameraScreen(
    capturedPages: List<String>,
    isBatchMode: Boolean,
    onBatchModeChange: (Boolean) -> Unit,
    onImageCaptured: (String) -> Unit,
    onComplete: () -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val mainExecutor = remember(context) { ContextCompat.getMainExecutor(context) }
    val lifecycleOwner = LocalLifecycleOwner.current
    val batchModeState = rememberUpdatedState(isBatchMode)
    val onCapturedState = rememberUpdatedState(onImageCaptured)
    val onCompleteState = rememberUpdatedState(onComplete)

    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted -> hasPermission = granted }

    LaunchedEffect(Unit) {
        if (!hasPermission) permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    var flashOn by remember { mutableStateOf(false) }
    var isCapturing by remember { mutableStateOf(false) }
    var isCameraReady by remember { mutableStateOf(false) }
    var layoutGeneration by remember { mutableIntStateOf(0) }
    var lastBoundWidth by remember { mutableIntStateOf(0) }
    var lastBoundHeight by remember { mutableIntStateOf(0) }

    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }
    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .build()
    }
    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            cameraExecutor.shutdown()
            try {
                ProcessCameraProvider.getInstance(context).get().unbindAll()
            } catch (_: Exception) {
            }
        }
    }

    LaunchedEffect(flashOn) {
        imageCapture.flashMode = if (flashOn) {
            ImageCapture.FLASH_MODE_ON
        } else {
            ImageCapture.FLASH_MODE_OFF
        }
    }

    DisposableEffect(hasPermission, previewView) {
        if (!hasPermission) return@DisposableEffect onDispose {}
        val listener = android.view.View.OnLayoutChangeListener { view, _, _, _, _, oldLeft, oldTop, oldRight, oldBottom ->
            val w = view.width
            val h = view.height
            val oldW = oldRight - oldLeft
            val oldH = oldBottom - oldTop
            if (w > 0 && h > 0 && (w != oldW || h != oldH)) {
                layoutGeneration++
            }
        }
        previewView.addOnLayoutChangeListener(listener)
        previewView.post {
            if (previewView.width > 0 && previewView.height > 0) layoutGeneration++
        }
        onDispose { previewView.removeOnLayoutChangeListener(listener) }
    }

    LaunchedEffect(hasPermission, layoutGeneration) {
        if (!hasPermission || previewView.width == 0 || previewView.height == 0) return@LaunchedEffect
        if (
            previewView.width == lastBoundWidth &&
            previewView.height == lastBoundHeight &&
            isCameraReady
        ) {
            return@LaunchedEffect
        }
        val viewPort = previewView.viewPort ?: return@LaunchedEffect
        val cameraProvider = ProcessCameraProvider.getInstance(context).get()
        val preview = Preview.Builder().build().also {
            it.surfaceProvider = previewView.surfaceProvider
        }
        val rotation = previewView.display?.rotation ?: Surface.ROTATION_0
        imageCapture.targetRotation = rotation
        preview.targetRotation = rotation
        try {
            cameraProvider.unbindAll()
            val useCaseGroup = UseCaseGroup.Builder()
                .setViewPort(viewPort)
                .addUseCase(preview)
                .addUseCase(imageCapture)
                .build()
            val camera = cameraProvider.bindToLifecycle(
                lifecycleOwner,
                CameraSelector.DEFAULT_BACK_CAMERA,
                useCaseGroup,
            )
            camera.cameraControl.setLinearZoom(0f)
            lastBoundWidth = previewView.width
            lastBoundHeight = previewView.height
            isCameraReady = true
        } catch (_: Exception) {
            isCameraReady = false
        }
    }

    fun capturePhoto() {
        if (isCapturing || !isCameraReady) return
        isCapturing = true
        val photoFile = File(context.cacheDir, "scan_${System.currentTimeMillis()}.jpg")
        val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()
        imageCapture.takePicture(
            outputOptions,
            cameraExecutor,
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    val normalized = ImageOrientationUtils.normalizeJpegFile(photoFile.absolutePath)
                    mainExecutor.execute {
                        isCapturing = false
                        onCapturedState.value(normalized)
                        if (!batchModeState.value) {
                            onCompleteState.value()
                        }
                    }
                }

                override fun onError(exception: ImageCaptureException) {
                    mainExecutor.execute { isCapturing = false }
                }
            },
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScanMasterCameraBackground),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.45f))
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
            }
            IconButton(onClick = { flashOn = !flashOn }) {
                Icon(
                    if (flashOn) Icons.Default.FlashOn else Icons.Default.FlashOff,
                    contentDescription = "Flash",
                    tint = Color.White,
                )
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color.Black),
        ) {
            if (hasPermission) {
                AndroidView(
                    factory = { previewView },
                    modifier = Modifier.fillMaxSize(),
                )
            }

            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.dp),
                shape = RoundedCornerShape(24.dp),
                color = Color(0xCC333333),
            ) {
                Row(modifier = Modifier.padding(4.dp)) {
                    ModeChip("Single", !isBatchMode) { onBatchModeChange(false) }
                    ModeChip("Batch", isBatchMode) { onBatchModeChange(true) }
                }
            }

            if (isBatchMode && capturedPages.isNotEmpty()) {
                BadgedBox(
                    badge = { Badge { Text(capturedPages.size.toString()) } },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 16.dp, bottom = 56.dp),
                ) {
                    AsyncImage(
                        model = capturedPages.last(),
                        contentDescription = "Last capture",
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop,
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .background(Color(0xFF1A1A1A))
                .padding(top = 12.dp, bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = if (isBatchMode) "Batch Scan — ${capturedPages.size} page(s)" else "Single Scan",
                color = ScanMasterTeal,
                modifier = Modifier.padding(bottom = 16.dp),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Spacer(modifier = Modifier.size(48.dp))
                Surface(
                    modifier = Modifier
                        .size(72.dp)
                        .clickable(
                            enabled = !isCapturing && isCameraReady,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = ::capturePhoto,
                        ),
                    shape = CircleShape,
                    color = if (isCapturing || !isCameraReady) Color.LightGray else Color.White,
                    border = androidx.compose.foundation.BorderStroke(4.dp, ScanMasterTeal),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.CameraAlt,
                            contentDescription = "Capture",
                            tint = ScanMasterTeal,
                            modifier = Modifier.size(32.dp),
                        )
                    }
                }
                if (isBatchMode && capturedPages.isNotEmpty()) {
                    Button(
                        onClick = onComplete,
                        colors = ButtonDefaults.buttonColors(containerColor = ScanMasterTeal),
                    ) {
                        Text("Done (${capturedPages.size})")
                    }
                } else {
                    Spacer(modifier = Modifier.size(48.dp))
                }
            }
            if (isBatchMode) {
                Text(
                    text = "Capture multiple pages, then tap Done",
                    color = Color.Gray,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun ModeChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = if (selected) Color(0xFF555555) else Color.Transparent,
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else Color.Gray,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
        )
    }
}

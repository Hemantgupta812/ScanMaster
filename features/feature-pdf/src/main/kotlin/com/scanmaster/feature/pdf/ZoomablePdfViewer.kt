package com.scanmaster.feature.pdf

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Image
import com.scanmaster.core.designsystem.theme.ScanMasterTeal
import com.scanmaster.core.utils.pdf.PdfPageRenderer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun PdfDocumentViewer(
    pdfPath: String,
    pageCount: Int,
    pdfPageRenderer: PdfPageRenderer,
    modifier: Modifier = Modifier,
) {
    val screenWidthPx = with(LocalDensity.current) {
        LocalConfiguration.current.screenWidthDp.dp.roundToPx()
    }

    LazyColumn(
        modifier = modifier,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            horizontal = 12.dp,
            vertical = 8.dp,
        ),
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp),
    ) {
        itemsIndexed(List(pageCount) { it }) { index, _ ->
            PdfPageItem(
                pdfPath = pdfPath,
                pageIndex = index,
                pageCount = pageCount,
                targetWidthPx = screenWidthPx,
                pdfPageRenderer = pdfPageRenderer,
            )
        }
    }
}

@Composable
private fun PdfPageItem(
    pdfPath: String,
    pageIndex: Int,
    pageCount: Int,
    targetWidthPx: Int,
    pdfPageRenderer: PdfPageRenderer,
) {
    var bitmap by remember(pdfPath, pageIndex) { mutableStateOf<Bitmap?>(null) }
    var isLoading by remember(pdfPath, pageIndex) { mutableStateOf(true) }

    LaunchedEffect(pdfPath, pageIndex, targetWidthPx) {
        isLoading = true
        bitmap = withContext(Dispatchers.IO) {
            pdfPageRenderer.renderPage(pdfPath, pageIndex, targetWidthPx)
        }
        isLoading = false
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        tonalElevation = 2.dp,
    ) {
        ColumnWithPageLabel(pageIndex, pageCount) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    isLoading -> {
                        CircularProgressIndicator(
                            modifier = Modifier.padding(32.dp),
                            color = ScanMasterTeal,
                            strokeWidth = 2.dp,
                        )
                    }
                    bitmap != null -> {
                        ZoomablePage(bitmap = bitmap!!)
                    }
                }
            }
        }
    }
}

@Composable
private fun ColumnWithPageLabel(
    pageIndex: Int,
    pageCount: Int,
    content: @Composable () -> Unit,
) {
    androidx.compose.foundation.layout.Column {
        Text(
            text = "Page ${pageIndex + 1} of $pageCount",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        )
        content()
    }
}

@Composable
private fun ZoomablePage(bitmap: Bitmap) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    val transformState = rememberTransformableState { zoomChange, panChange, _ ->
        val newScale = (scale * zoomChange).coerceIn(1f, 5f)
        if (newScale <= 1.01f) {
            scale = 1f
            offset = Offset.Zero
        } else {
            scale = newScale
            offset += panChange
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = {
                        if (scale > 1.05f) {
                            scale = 1f
                            offset = Offset.Zero
                        } else {
                            scale = 2.5f
                        }
                    },
                )
            }
            .transformable(state = transformState)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                translationX = offset.x
                translationY = offset.y
            },
        contentAlignment = Alignment.Center,
    ) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = "PDF page",
            modifier = Modifier.fillMaxWidth(),
            contentScale = ContentScale.FillWidth,
        )
    }
}

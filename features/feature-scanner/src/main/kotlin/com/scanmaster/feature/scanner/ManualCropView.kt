package com.scanmaster.feature.scanner

import android.graphics.PointF
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import coil.compose.AsyncImage
import com.scanmaster.core.designsystem.theme.ScanMasterTeal
import com.scanmaster.core.utils.image.ImageOrientationUtils
import kotlin.math.min

internal data class CropHandle(
    val index: Int,
    val bitmapX: Float,
    val bitmapY: Float,
)

@Composable
internal fun ManualCropView(
    imagePath: String,
    resetToken: Int,
    onCornersReady: (List<PointF>) -> Unit,
    modifier: Modifier = Modifier,
) {
    var imageSize by remember { mutableStateOf(IntSize.Zero) }
    var containerSize by remember { mutableStateOf(IntSize.Zero) }
    val handles = remember { mutableStateListOf<CropHandle>() }
    var activeHandle by remember { mutableIntStateOf(-1) }

    LaunchedEffect(imagePath, resetToken) {
        val bitmap = ImageOrientationUtils.decodeOrientedBitmap(imagePath) ?: return@LaunchedEffect
        imageSize = IntSize(bitmap.width, bitmap.height)
        val initial = defaultHandles(bitmap.width, bitmap.height)
        handles.clear()
        handles.addAll(initial)
        onCornersReady(initial.map { PointF(it.bitmapX, it.bitmapY) })
        bitmap.recycle()
    }

    val imageRect = remember(containerSize, imageSize) {
        computeFitRect(
            containerWidth = containerSize.width.toFloat(),
            containerHeight = containerSize.height.toFloat(),
            imageWidth = imageSize.width.toFloat(),
            imageHeight = imageSize.height.toFloat(),
        )
    }

    fun publishCorners(list: SnapshotStateList<CropHandle>) {
        if (list.size == 4) {
            onCornersReady(list.map { PointF(it.bitmapX, it.bitmapY) })
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { containerSize = it },
    ) {
        if (imagePath.isNotBlank()) {
            AsyncImage(
                model = imagePath,
                contentDescription = "Crop image",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit,
            )
        }

        if (handles.size == 4 && imageSize.width > 0 && containerSize.width > 0) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(imagePath, resetToken, imageSize, containerSize) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val rect = computeFitRect(
                                containerWidth = size.width.toFloat(),
                                containerHeight = size.height.toFloat(),
                                imageWidth = imageSize.width.toFloat(),
                                imageHeight = imageSize.height.toFloat(),
                            )
                            val hit = findNearestHandle(down.position, handles, rect, imageSize)
                                ?: return@awaitEachGesture
                            activeHandle = hit
                            down.consume()

                            do {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                if (!change.pressed) break

                                val delta = change.positionChange()
                                if (delta != Offset.Zero) {
                                    val dx = (delta.x / rect.width) * imageSize.width
                                    val dy = (delta.y / rect.height) * imageSize.height
                                    val index = handles.indexOfFirst { it.index == hit }
                                    if (index >= 0) {
                                        val current = handles[index]
                                        handles[index] = current.copy(
                                            bitmapX = (current.bitmapX + dx)
                                                .coerceIn(0f, imageSize.width.toFloat()),
                                            bitmapY = (current.bitmapY + dy)
                                                .coerceIn(0f, imageSize.height.toFloat()),
                                        )
                                    }
                                    change.consume()
                                }
                            } while (event.changes.any { it.pressed })

                            activeHandle = -1
                            publishCorners(handles)
                        }
                    },
            ) {
                val points = handles.map { bitmapToScreen(it.bitmapX, it.bitmapY, imageRect, imageSize) }
                val path = Path().apply {
                    moveTo(points[0].x, points[0].y)
                    lineTo(points[1].x, points[1].y)
                    lineTo(points[2].x, points[2].y)
                    lineTo(points[3].x, points[3].y)
                    close()
                }
                drawPath(path, color = ScanMasterTeal.copy(alpha = 0.25f))
                drawPath(path, color = ScanMasterTeal, style = Stroke(width = 3f))
                points.forEach { point ->
                    val radius = if (activeHandle >= 0) 22f else 18f
                    drawCircle(color = Color.White, radius = radius, center = point)
                    drawCircle(color = ScanMasterTeal, radius = radius - 4f, center = point)
                }
            }
        }
    }
}

private fun defaultHandles(width: Int, height: Int): List<CropHandle> {
    val marginX = width * 0.08f
    val marginY = height * 0.08f
    return listOf(
        CropHandle(0, marginX, marginY),
        CropHandle(1, width - marginX, marginY),
        CropHandle(2, width - marginX, height - marginY),
        CropHandle(3, marginX, height - marginY),
    )
}

private fun computeFitRect(
    containerWidth: Float,
    containerHeight: Float,
    imageWidth: Float,
    imageHeight: Float,
): Rect {
    if (containerWidth <= 0f || containerHeight <= 0f || imageWidth <= 0f || imageHeight <= 0f) {
        return Rect.Zero
    }
    val scale = min(containerWidth / imageWidth, containerHeight / imageHeight)
    val width = imageWidth * scale
    val height = imageHeight * scale
    val left = (containerWidth - width) / 2f
    val top = (containerHeight - height) / 2f
    return Rect(left, top, left + width, top + height)
}

private fun bitmapToScreen(
    bitmapX: Float,
    bitmapY: Float,
    imageRect: Rect,
    imageSize: IntSize,
): Offset {
    if (imageSize.width == 0 || imageSize.height == 0) return Offset.Zero
    val x = imageRect.left + (bitmapX / imageSize.width) * imageRect.width
    val y = imageRect.top + (bitmapY / imageSize.height) * imageRect.height
    return Offset(x, y)
}

private fun findNearestHandle(
    touch: Offset,
    handles: List<CropHandle>,
    imageRect: Rect,
    imageSize: IntSize,
): Int? {
    val threshold = 72f
    return handles
        .map { handle ->
            val screen = bitmapToScreen(handle.bitmapX, handle.bitmapY, imageRect, imageSize)
            handle.index to (touch - screen).getDistance()
        }
        .filter { it.second <= threshold }
        .minByOrNull { it.second }
        ?.first
}

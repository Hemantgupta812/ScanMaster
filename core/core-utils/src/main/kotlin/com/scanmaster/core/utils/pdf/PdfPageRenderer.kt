package com.scanmaster.core.utils.pdf

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.roundToInt

@Singleton
class PdfPageRenderer @Inject constructor() {

    fun getPageCount(pdfPath: String): Int {
        if (!File(pdfPath).exists()) return 0
        return openRenderer(pdfPath).use { it.pageCount }
    }

    fun renderPage(pdfPath: String, pageIndex: Int, targetWidthPx: Int): Bitmap? {
        val file = File(pdfPath)
        if (!file.exists() || pageIndex < 0) return null
        return openRenderer(pdfPath).use { renderer ->
            if (pageIndex >= renderer.pageCount) return null
            renderer.openPage(pageIndex).use { page ->
                val scale = targetWidthPx.toFloat() / page.width.toFloat()
                val width = targetWidthPx.coerceAtLeast(1)
                val height = (page.height * scale).roundToInt().coerceAtLeast(1)
                val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                bitmap.eraseColor(Color.WHITE)
                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                bitmap
            }
        }
    }

    private fun openRenderer(pdfPath: String): PdfRenderer {
        val descriptor = ParcelFileDescriptor.open(
            File(pdfPath),
            ParcelFileDescriptor.MODE_READ_ONLY,
        )
        return PdfRenderer(descriptor)
    }
}

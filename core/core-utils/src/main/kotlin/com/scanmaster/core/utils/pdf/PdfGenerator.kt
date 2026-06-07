package com.scanmaster.core.utils.pdf

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.pdf.PdfDocument
import com.scanmaster.core.domain.model.CompressionLevel
import com.scanmaster.core.utils.storage.StorageManager
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PdfGenerator @Inject constructor(
    private val storageManager: StorageManager,
) {

    fun generatePdf(
        imagePaths: List<String>,
        fileName: String,
        compression: CompressionLevel = CompressionLevel.MEDIUM,
    ): String {
        val quality = when (compression) {
            CompressionLevel.LOW -> 60
            CompressionLevel.MEDIUM -> 80
            CompressionLevel.HIGH -> 95
        }

        val pdfFile = File(storageManager.pdfsDir, "$fileName.pdf")
        val document = PdfDocument()

        imagePaths.forEachIndexed { index, path ->
            val bitmap = BitmapFactory.decodeFile(path) ?: return@forEachIndexed
            val pageInfo = PdfDocument.PageInfo.Builder(bitmap.width, bitmap.height, index + 1).create()
            val page = document.startPage(pageInfo)
            page.canvas.drawBitmap(bitmap, 0f, 0f, null)
            document.finishPage(page)
            bitmap.recycle()
        }

        FileOutputStream(pdfFile).use { out ->
            document.writeTo(out)
        }
        document.close()
        return pdfFile.absolutePath
    }

    fun estimateFileSize(pageCount: Int, compression: CompressionLevel): Long {
        val perPage = when (compression) {
            CompressionLevel.LOW -> 150_000L
            CompressionLevel.MEDIUM -> 350_000L
            CompressionLevel.HIGH -> 700_000L
        }
        return pageCount * perPage
    }
}

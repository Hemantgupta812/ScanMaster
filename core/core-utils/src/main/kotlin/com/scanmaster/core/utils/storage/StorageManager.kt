package com.scanmaster.core.utils.storage

import android.content.Context
import android.graphics.Bitmap
import android.os.Environment
import com.scanmaster.core.common.ScanMasterConstants
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StorageManager @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val mediaRoot: File
        get() = File(
            context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS),
            ScanMasterConstants.MEDIA_ROOT,
        ).also { it.mkdirs() }

    val documentsDir: File get() = subDir(ScanMasterConstants.FOLDER_DOCUMENTS)
    val imagesDir: File get() = subDir(ScanMasterConstants.FOLDER_IMAGES)
    val pdfsDir: File get() = subDir(ScanMasterConstants.FOLDER_PDFS)
    val thumbnailsDir: File get() = subDir(ScanMasterConstants.FOLDER_THUMBNAILS)
    val backupsDir: File get() = subDir(ScanMasterConstants.FOLDER_BACKUPS)

    private fun subDir(name: String): File =
        File(mediaRoot, name).also { it.mkdirs() }

    fun saveBitmap(bitmap: Bitmap, folder: File = imagesDir, quality: Int = 90): String {
        val file = File(folder, "${UUID.randomUUID()}.jpg")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
        }
        return file.absolutePath
    }

    fun saveThumbnail(bitmap: Bitmap, quality: Int = 70): String {
        val thumb = Bitmap.createScaledBitmap(
            bitmap,
            (bitmap.width * 0.25f).toInt().coerceAtLeast(1),
            (bitmap.height * 0.25f).toInt().coerceAtLeast(1),
            true,
        )
        val path = saveBitmap(thumb, thumbnailsDir, quality)
        if (thumb != bitmap) thumb.recycle()
        return path
    }

    fun deleteFile(path: String?) {
        if (path.isNullOrBlank()) return
        File(path).takeIf { it.exists() }?.delete()
    }

    fun getStorageUsedBytes(): Long = mediaRoot.walkTopDown()
        .filter { it.isFile }
        .sumOf { it.length() }
}

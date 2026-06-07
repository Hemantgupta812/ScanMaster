package com.scanmaster.core.utils.image

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.exifinterface.media.ExifInterface
import java.io.File
import java.io.FileOutputStream

object ImageOrientationUtils {

    fun decodeOrientedBitmap(path: String): Bitmap? {
        val bitmap = BitmapFactory.decodeFile(path) ?: return null
        return applyExifOrientation(bitmap, path)
    }

    /** Rewrites JPEG with pixels rotated upright and EXIF orientation reset. */
    fun normalizeJpegFile(path: String): String {
        val bitmap = decodeOrientedBitmap(path) ?: return path
        try {
            FileOutputStream(File(path)).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)
            }
            ExifInterface(path).apply {
                setAttribute(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL.toString(),
                )
                saveAttributes()
            }
        } catch (_: Exception) {
        } finally {
            bitmap.recycle()
        }
        return path
    }

    private fun applyExifOrientation(bitmap: Bitmap, path: String): Bitmap {
        val degrees = exifRotationDegrees(path)
        if (degrees == 0) return bitmap
        val matrix = Matrix().apply { postRotate(degrees.toFloat()) }
        val rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        if (rotated != bitmap) bitmap.recycle()
        return rotated
    }

    fun exifRotationDegrees(path: String): Int = try {
        when (
            ExifInterface(path).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL,
            )
        ) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90
            ExifInterface.ORIENTATION_ROTATE_180 -> 180
            ExifInterface.ORIENTATION_ROTATE_270 -> 270
            else -> 0
        }
    } catch (_: Exception) {
        0
    }
}

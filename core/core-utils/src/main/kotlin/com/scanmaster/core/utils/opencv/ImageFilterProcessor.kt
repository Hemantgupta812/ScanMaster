package com.scanmaster.core.utils.opencv

import android.graphics.Bitmap
import com.scanmaster.core.domain.model.FilterType
import org.opencv.android.Utils
import org.opencv.core.Core
import org.opencv.core.CvType
import org.opencv.core.Mat
import org.opencv.core.Scalar
import org.opencv.imgproc.Imgproc
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ImageFilterProcessor @Inject constructor(
    private val openCvInitializer: OpenCvInitializer,
) {

    fun applyFilter(
        bitmap: Bitmap,
        filterType: FilterType,
        brightness: Float = 0f,
        contrast: Float = 1f,
    ): Bitmap {
        if (!openCvInitializer.ensureInitialized()) return bitmap

        val mat = Mat()
        Utils.bitmapToMat(bitmap, mat)

        when (filterType) {
            FilterType.GRAYSCALE -> {
                Imgproc.cvtColor(mat, mat, Imgproc.COLOR_RGBA2GRAY)
                Imgproc.cvtColor(mat, mat, Imgproc.COLOR_GRAY2RGBA)
            }
            FilterType.BLACK_AND_WHITE -> {
                Imgproc.cvtColor(mat, mat, Imgproc.COLOR_RGBA2GRAY)
                Imgproc.adaptiveThreshold(
                    mat, mat, 255.0,
                    Imgproc.ADAPTIVE_THRESH_GAUSSIAN_C,
                    Imgproc.THRESH_BINARY,
                    11, 2.0,
                )
                Imgproc.cvtColor(mat, mat, Imgproc.COLOR_GRAY2RGBA)
            }
            FilterType.MAGIC_COLOR -> {
                val lab = Mat()
                Imgproc.cvtColor(mat, lab, Imgproc.COLOR_RGBA2RGB)
                Imgproc.cvtColor(lab, lab, Imgproc.COLOR_RGB2Lab)
                val channels = ArrayList<Mat>()
                Core.split(lab, channels)
                channels[0].convertTo(channels[0], -1, 1.2, 10.0)
                Core.merge(channels, lab)
                Imgproc.cvtColor(lab, mat, Imgproc.COLOR_Lab2RGB)
                Imgproc.cvtColor(mat, mat, Imgproc.COLOR_RGB2RGBA)
                channels.forEach { it.release() }
                lab.release()
            }
            FilterType.SHARPEN -> {
                val kernel = Mat(3, 3, CvType.CV_32F)
                kernel.put(0, 0, 0.0, -1.0, 0.0, -1.0, 5.0, -1.0, 0.0, -1.0, 0.0)
                Imgproc.filter2D(mat, mat, mat.depth(), kernel)
                kernel.release()
            }
            FilterType.DENOISE -> Imgproc.GaussianBlur(mat, mat, org.opencv.core.Size(5.0, 5.0), 0.0)
            FilterType.ORIGINAL -> Unit
        }

        if (brightness != 0f || contrast != 1f) {
            mat.convertTo(mat, -1, contrast.toDouble(), brightness.toDouble())
        }

        val output = Bitmap.createBitmap(mat.cols(), mat.rows(), Bitmap.Config.ARGB_8888)
        Utils.matToBitmap(mat, output)
        mat.release()
        return output
    }

    fun rotate(bitmap: Bitmap, degrees: Int): Bitmap {
        if (!openCvInitializer.ensureInitialized() || degrees % 360 == 0) return bitmap
        val mat = Mat()
        Utils.bitmapToMat(bitmap, mat)
        val center = org.opencv.core.Point(mat.cols() / 2.0, mat.rows() / 2.0)
        val rotation = Imgproc.getRotationMatrix2D(center, degrees.toDouble(), 1.0)
        val rotated = Mat()
        Imgproc.warpAffine(mat, rotated, rotation, mat.size())
        val output = Bitmap.createBitmap(rotated.cols(), rotated.rows(), Bitmap.Config.ARGB_8888)
        Utils.matToBitmap(rotated, output)
        mat.release()
        rotated.release()
        rotation.release()
        return output
    }
}

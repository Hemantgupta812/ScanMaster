package com.scanmaster.core.utils.opencv

import android.graphics.Bitmap
import android.graphics.PointF
import org.opencv.android.Utils
import org.opencv.core.CvType
import org.opencv.core.Mat
import org.opencv.core.MatOfPoint
import org.opencv.core.MatOfPoint2f
import org.opencv.core.Point
import org.opencv.core.Size
import org.opencv.imgproc.Imgproc
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

data class DetectedDocument(
    val corners: List<PointF>,
    val confidence: Float,
)

@Singleton
class DocumentEdgeDetector @Inject constructor(
    private val openCvInitializer: OpenCvInitializer,
) {

    fun detectEdges(bitmap: Bitmap): DetectedDocument? {
        if (!openCvInitializer.ensureInitialized()) return null

        val src = Mat()
        Utils.bitmapToMat(bitmap, src)

        val resized = Mat()
        val scale = 500.0 / max(src.cols(), src.rows())
        val newSize = Size(src.cols() * scale, src.rows() * scale)
        Imgproc.resize(src, resized, newSize)

        val gray = Mat()
        Imgproc.cvtColor(resized, gray, Imgproc.COLOR_RGBA2GRAY)
        Imgproc.GaussianBlur(gray, gray, Size(5.0, 5.0), 0.0)

        val edges = Mat()
        Imgproc.Canny(gray, edges, 75.0, 200.0)

        val contours = ArrayList<MatOfPoint>()
        Imgproc.findContours(edges, contours, Mat(), Imgproc.RETR_LIST, Imgproc.CHAIN_APPROX_SIMPLE)

        var best: MatOfPoint2f? = null
        var bestArea = 0.0

        for (contour in contours.sortedByDescending { Imgproc.contourArea(it) }.take(5)) {
            val peri = Imgproc.arcLength(MatOfPoint2f(*contour.toArray()), true)
            val approx = MatOfPoint2f()
            Imgproc.approxPolyDP(MatOfPoint2f(*contour.toArray()), approx, 0.02 * peri, true)
            if (approx.total() == 4L) {
                val area = Imgproc.contourArea(approx)
                if (area > bestArea) {
                    bestArea = area
                    best = approx
                }
            }
        }

        src.release()
        resized.release()
        gray.release()
        edges.release()

        if (best == null) return null

        val invScale = 1.0 / scale
        val points = best.toArray().map {
            PointF((it.x * invScale).toFloat(), (it.y * invScale).toFloat())
        }
        return DetectedDocument(points, confidence = 0.85f)
    }

    fun perspectiveCrop(bitmap: Bitmap, corners: List<PointF>): Bitmap {
        if (!openCvInitializer.ensureInitialized() || corners.size != 4) return bitmap

        val src = Mat()
        Utils.bitmapToMat(bitmap, src)

        val ordered = orderPoints(corners)
        val width = max(
            distance(ordered[0], ordered[1]),
            distance(ordered[2], ordered[3]),
        ).toInt().coerceAtLeast(1)
        val height = max(
            distance(ordered[0], ordered[3]),
            distance(ordered[1], ordered[2]),
        ).toInt().coerceAtLeast(1)

        val srcPts = MatOfPoint2f(
            Point(ordered[0].x.toDouble(), ordered[0].y.toDouble()),
            Point(ordered[1].x.toDouble(), ordered[1].y.toDouble()),
            Point(ordered[2].x.toDouble(), ordered[2].y.toDouble()),
            Point(ordered[3].x.toDouble(), ordered[3].y.toDouble()),
        )
        val dstPts = MatOfPoint2f(
            Point(0.0, 0.0),
            Point(width - 1.0, 0.0),
            Point(width - 1.0, height - 1.0),
            Point(0.0, height - 1.0),
        )

        val transform = Imgproc.getPerspectiveTransform(srcPts, dstPts)
        val dst = Mat()
        Imgproc.warpPerspective(src, dst, transform, Size(width.toDouble(), height.toDouble()))

        val result = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        Utils.matToBitmap(dst, result)

        src.release()
        dst.release()
        transform.release()

        return result
    }

    private fun orderPoints(points: List<PointF>): List<PointF> {
        val sorted = points.sortedBy { it.y }
        val top = sorted.take(2).sortedBy { it.x }
        val bottom = sorted.takeLast(2).sortedBy { it.x }
        return listOf(top[0], top[1], bottom[1], bottom[0])
    }

    private fun distance(a: PointF, b: PointF): Double {
        return kotlin.math.hypot(
            (a.x - b.x).toDouble(),
            (a.y - b.y).toDouble(),
        )
    }
}

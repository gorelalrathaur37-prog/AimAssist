package com.aimassist

import android.graphics.Bitmap
import org.opencv.android.Utils
import org.opencv.core.Mat
import org.opencv.core.Point
import org.opencv.core.Size
import org.opencv.imgproc.Imgproc

data class Ball(val center: Point, val radius: Double)

object BallDetector {

    fun detect(bitmap: Bitmap): Pair<Ball?, Ball?> {
        val mat = Mat()
        Utils.bitmapToMat(bitmap, mat)
        Imgproc.cvtColor(mat, mat, Imgproc.COLOR_RGBA2GRAY)
        Imgproc.GaussianBlur(mat, mat, Size(9.0, 9.0), 2.0)

        val circles = Mat()
        Imgproc.HoughCircles(
            mat, circles, Imgproc.HOUGH_GRADIENT,
            1.2, 30.0, 100.0, 30.0, 10, 40
        )

        var cue: Ball? = null
        val others = mutableListOf<Ball>()

        for (i in 0 until circles.cols()) {
            val c = circles.get(0, i)
            val ball = Ball(Point(c[0], c[1]), c[2])
            if (isWhite(bitmap, ball)) cue = ball else others.add(ball)
        }

        val target = others.minByOrNull { b ->
            val dx = b.center.x - (cue?.center?.x ?: 0.0)
            val dy = b.center.y - (cue?.center?.y ?: 0.0)
            dx * dx + dy * dy
        }
        return cue to target
    }

    private fun isWhite(bmp: Bitmap, ball: Ball): Boolean {
        val x = ball.center.x.toInt().coerceIn(0, bmp.width - 1)
        val y = ball.center.y.toInt().coerceIn(0, bmp.height - 1)
        val p = bmp.getPixel(x, y)
        val r = (p shr 16) and 0xFF
        val g = (p shr 8) and 0xFF
        val b = p and 0xFF
        return r > 200 && g > 200 && b > 200
    }
}

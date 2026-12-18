package com.cmf.computecam.pipeline

import android.graphics.Bitmap
import android.graphics.Color
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min

class HdrBurstMerger {

    /**
     * Reference CPU merge using well-exposedness weighting (Mertens-inspired).
     * Upgrade path: align bursts with OpenCV/NDK homography or tile registration before merging.
     */
    fun mergeFrames(frames: List<Bitmap>, highlightBoost: Float = 0.25f): Bitmap {
        require(frames.isNotEmpty()) { "Burst must contain at least one frame" }
        val width = frames.first().width
        val height = frames.first().height
        val count = frames.size

        val pixelsPerFrame = frames.map { bmp ->
            IntArray(width * height).also { bmp.getPixels(it, 0, width, 0, 0, width, height) }
        }
        val outPixels = IntArray(width * height)

        for (i in 0 until width * height) {
            var rSum = 0f
            var gSum = 0f
            var bSum = 0f
            var wSum = 0f

            for (f in 0 until count) {
                val c = pixelsPerFrame[f][i]
                val r = Color.red(c) / 255f
                val g = Color.green(c) / 255f
                val b = Color.blue(c) / 255f
                val luma = 0.2126f * r + 0.7152f * g + 0.0722f * b

                val exposureWeight = exp(-((luma - 0.5f) * (luma - 0.5f)) / 0.08f) + 0.05f
                rSum += r * exposureWeight
                gSum += g * exposureWeight
                bSum += b * exposureWeight
                wSum += exposureWeight
            }

            val rMerged = toneMap((rSum / wSum) * (1f + highlightBoost * 0.2f))
            val gMerged = toneMap((gSum / wSum) * (1f + highlightBoost * 0.2f))
            val bMerged = toneMap((bSum / wSum) * (1f + highlightBoost * 0.2f))

            outPixels[i] = Color.rgb(
                (rMerged * 255f).toInt().coerceIn(0, 255),
                (gMerged * 255f).toInt().coerceIn(0, 255),
                (bMerged * 255f).toInt().coerceIn(0, 255)
            )
        }

        return Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
            setPixels(outPixels, 0, width, 0, 0, width, height)
        }
    }

    private fun toneMap(x: Float): Float {
        val clamped = max(0f, min(x, 4f))
        return clamped / (1f + clamped)
    }
}

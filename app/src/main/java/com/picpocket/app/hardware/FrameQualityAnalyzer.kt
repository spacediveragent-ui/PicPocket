package com.picpocket.app.hardware

import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import kotlin.math.abs

data class FrameMetrics(
    val meanLuma: Float,
    val highlightClipPct: Float,
    val shadowClipPct: Float,
    val sharpnessScore: Float
)

/**
 * Zero-allocation, throttled local Y-plane analyzer computing live exposure histogram
 * clipping and gradient sharpness so the viewfinder stays responsive with zero cloud cost.
 */
class FrameQualityAnalyzer(
    private val onMetrics: (FrameMetrics) -> Unit
) : ImageAnalysis.Analyzer {

    private var lastAnalyzedMs = 0L

    override fun analyze(image: ImageProxy) {
        val now = System.currentTimeMillis()
        if (now - lastAnalyzedMs < 180L) {
            image.close()
            return
        }
        lastAnalyzedMs = now

        try {
            val plane = image.planes.firstOrNull()
            if (plane == null) {
                image.close()
                return
            }

            val buffer = plane.buffer
            val width = image.width
            val height = image.height
            val rowStride = plane.rowStride
            val pixelStride = plane.pixelStride

            var sumLuma = 0L
            var highlightCount = 0
            var shadowCount = 0
            var sampleCount = 0
            var gradientSum = 0L
            var gradientCount = 0

            val step = 8
            var y = step
            while (y < height - step) {
                var x = step
                val rowOffset = y * rowStride
                while (x < width - step) {
                    val idx = rowOffset + x * pixelStride
                    if (idx + step * pixelStride < buffer.limit() &&
                        idx + step * rowStride < buffer.limit()
                    ) {
                        val luma = buffer.get(idx).toInt() and 0xFF
                        val right = buffer.get(idx + step * pixelStride).toInt() and 0xFF
                        val down = buffer.get(idx + step * rowStride).toInt() and 0xFF

                        sumLuma += luma
                        if (luma >= 245) highlightCount++
                        if (luma <= 15) shadowCount++
                        sampleCount++

                        val grad = abs(luma - right) + abs(luma - down)
                        gradientSum += grad
                        gradientCount++
                    }
                    x += step
                }
                y += step
            }

            if (sampleCount > 0) {
                val meanLuma = sumLuma.toFloat() / sampleCount
                val highlightPct = (highlightCount.toFloat() / sampleCount) * 100f
                val shadowPct = (shadowCount.toFloat() / sampleCount) * 100f
                val avgGrad = if (gradientCount > 0) gradientSum.toFloat() / gradientCount else 0f
                val normalizedSharpness = (avgGrad * 2.9f).coerceIn(0f, 100f)

                onMetrics(
                    FrameMetrics(
                        meanLuma = meanLuma,
                        highlightClipPct = highlightPct,
                        shadowClipPct = shadowPct,
                        sharpnessScore = normalizedSharpness
                    )
                )
            }
        } catch (_: Exception) {
            // Gracefully ignore transient buffer recycle errors.
        } finally {
            image.close()
        }
    }
}

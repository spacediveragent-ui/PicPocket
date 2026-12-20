package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.domain.OverlayGuideType
import com.example.domain.ReadinessStatus
import com.example.ui.theme.AmberLock
import com.example.ui.theme.EmeraldReady
import com.example.ui.theme.Obsidian
import com.example.ui.theme.VioletFashion
import kotlin.math.min

/**
 * Precision camera viewfinder ghost guides tailored to each of the 5 active verticals,
 * paired with a live IMU pitch/roll/Green-Lock bullseye reticle.
 */
@Composable
fun VerticalViewfinderOverlay(
    guideType: OverlayGuideType,
    readiness: ReadinessStatus,
    modifier: Modifier = Modifier
) {
    val activeColor = if (readiness.isGreenLock) EmeraldReady else AmberLock
    val guideColor = Color.White.copy(alpha = 0.34f)

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val strokeThin = 1.3.dp.toPx()
        val strokeFocus = 2.dp.toPx()
        val dash = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)

        // Subtle rule-of-thirds frame lines
        drawLine(guideColor.copy(alpha = 0.16f), Offset(w / 3f, 0f), Offset(w / 3f, h), strokeThin)
        drawLine(guideColor.copy(alpha = 0.16f), Offset(2f * w / 3f, 0f), Offset(2f * w / 3f, h), strokeThin)
        drawLine(guideColor.copy(alpha = 0.16f), Offset(0f, h / 3f), Offset(w, h / 3f), strokeThin)
        drawLine(guideColor.copy(alpha = 0.16f), Offset(0f, 2f * h / 3f), Offset(w, 2f * h / 3f), strokeThin)

        when (guideType) {
            OverlayGuideType.FOOD_HYBRID -> {
                val radius = min(w, h) * 0.30f
                drawCircle(
                    color = activeColor.copy(alpha = 0.55f),
                    radius = radius,
                    center = Offset(cx, cy),
                    style = Stroke(width = strokeFocus, pathEffect = dash)
                )
                drawCircle(
                    color = guideColor.copy(alpha = 0.4f),
                    radius = radius * 0.55f,
                    center = Offset(cx, cy),
                    style = Stroke(width = strokeThin)
                )
            }
            OverlayGuideType.PORTRAIT_EYELINE -> {
                val eyeLineY = h * 0.36f
                drawLine(
                    color = activeColor.copy(alpha = 0.6f),
                    start = Offset(w * 0.14f, eyeLineY),
                    end = Offset(w * 0.86f, eyeLineY),
                    strokeWidth = strokeFocus,
                    pathEffect = dash
                )
                val ovalW = w * 0.46f
                val ovalH = ovalW * 1.28f
                drawOval(
                    color = guideColor.copy(alpha = 0.55f),
                    topLeft = Offset(cx - ovalW / 2f, eyeLineY - ovalH * 0.35f),
                    size = Size(ovalW, ovalH),
                    style = Stroke(width = strokeThin, pathEffect = dash)
                )
            }
            OverlayGuideType.REAL_ESTATE_VERTICALS -> {
                val leftX = w * 0.18f
                val rightX = w * 0.82f
                drawLine(activeColor.copy(alpha = 0.65f), Offset(leftX, h * 0.10f), Offset(leftX, h * 0.90f), strokeFocus)
                drawLine(activeColor.copy(alpha = 0.65f), Offset(rightX, h * 0.10f), Offset(rightX, h * 0.90f), strokeFocus)
                drawLine(
                    color = guideColor.copy(alpha = 0.5f),
                    start = Offset(0f, cy),
                    end = Offset(w, cy),
                    strokeWidth = strokeThin,
                    pathEffect = dash
                )
            }
            OverlayGuideType.PRODUCT_STAGE -> {
                val boxW = w * 0.62f
                val boxH = boxW * 1.0f
                val topLeft = Offset(cx - boxW / 2f, cy - boxH / 2f)
                drawRoundRect(
                    color = activeColor.copy(alpha = 0.58f),
                    topLeft = topLeft,
                    size = Size(boxW, boxH),
                    cornerRadius = CornerRadius(14.dp.toPx()),
                    style = Stroke(width = strokeFocus, pathEffect = dash)
                )
                // Corner ticks
                val tick = 22.dp.toPx()
                val r = topLeft.x + boxW
                val b = topLeft.y + boxH
                drawLine(activeColor, topLeft, Offset(topLeft.x + tick, topLeft.y), 3.dp.toPx(), StrokeCap.Round)
                drawLine(activeColor, topLeft, Offset(topLeft.x, topLeft.y + tick), 3.dp.toPx(), StrokeCap.Round)
                drawLine(activeColor, Offset(r, topLeft.y), Offset(r - tick, topLeft.y), 3.dp.toPx(), StrokeCap.Round)
                drawLine(activeColor, Offset(r, topLeft.y), Offset(r, topLeft.y + tick), 3.dp.toPx(), StrokeCap.Round)
                drawLine(activeColor, Offset(topLeft.x, b), Offset(topLeft.x + tick, b), 3.dp.toPx(), StrokeCap.Round)
                drawLine(activeColor, Offset(topLeft.x, b), Offset(topLeft.x, b - tick), 3.dp.toPx(), StrokeCap.Round)
                drawLine(activeColor, Offset(r, b), Offset(r - tick, b), 3.dp.toPx(), StrokeCap.Round)
                drawLine(activeColor, Offset(r, b), Offset(r, b - tick), 3.dp.toPx(), StrokeCap.Round)
            }
            OverlayGuideType.APPAREL_PLUMB -> {
                val frameW = w * 0.60f
                val frameH = h * 0.72f
                drawRoundRect(
                    color = activeColor.copy(alpha = 0.55f),
                    topLeft = Offset(cx - frameW / 2f, cy - frameH / 2f),
                    size = Size(frameW, frameH),
                    cornerRadius = CornerRadius(12.dp.toPx()),
                    style = Stroke(width = strokeFocus, pathEffect = dash)
                )
                // Vertical plumb line
                drawLine(
                    color = guideColor.copy(alpha = 0.65f),
                    start = Offset(cx, cy - frameH / 2f - 10.dp.toPx()),
                    end = Offset(cx, cy + frameH / 2f + 10.dp.toPx()),
                    strokeWidth = strokeThin
                )
            }
        }

        // Live IMU angle bullseye reticle (moves subtly with pitch & roll delta)
        val clampedDx = (readiness.rollDeltaDeg / 25f).coerceIn(-1f, 1f) * 34.dp.toPx()
        val clampedDy = (readiness.pitchDeltaDeg / 35f).coerceIn(-1f, 1f) * 34.dp.toPx()
        val reticleRingR = 20.dp.toPx()

        drawCircle(
            color = Obsidian.copy(alpha = 0.45f),
            radius = reticleRingR,
            center = Offset(cx, cy)
        )
        drawCircle(
            color = activeColor,
            radius = reticleRingR,
            center = Offset(cx, cy),
            style = Stroke(width = if (readiness.angleOk) 2.5.dp.toPx() else 1.5.dp.toPx())
        )
        drawCircle(
            color = if (readiness.angleOk) EmeraldReady else Color.White,
            radius = 5.dp.toPx(),
            center = Offset(cx + clampedDx, cy + clampedDy)
        )
        // Tiny horizon line showing roll
        val lineHalf = 46.dp.toPx()
        drawLine(
            color = activeColor.copy(alpha = 0.85f),
            start = Offset(cx - lineHalf, cy),
            end = Offset(cx - reticleRingR - 6.dp.toPx(), cy),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = activeColor.copy(alpha = 0.85f),
            start = Offset(cx + reticleRingR + 6.dp.toPx(), cy),
            end = Offset(cx + lineHalf, cy),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

/**
 * Bespoke editorial lookbook Canvas hero artwork for the Apparel & Fashion vertical card,
 * blending minimalist studio lighting, tailored garment geometry, and viewfinder crop marks.
 */
@Composable
fun ApparelStudioHeroArt(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val cx = w * 0.62f
        val cy = h * 0.52f

        // Editorial dark studio backdrop with warm violet-amber softbox glow
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFF13151B),
                    Color(0xFF1F1B29),
                    Color(0xFF0E1015)
                ),
                start = Offset.Zero,
                end = Offset(w, h)
            )
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    VioletFashion.copy(alpha = 0.34f),
                    AmberLock.copy(alpha = 0.14f),
                    Color.Transparent
                ),
                center = Offset(cx, h * 0.42f),
                radius = w * 0.52f
            ),
            center = Offset(cx, h * 0.42f),
            radius = w * 0.52f
        )

        // Subtle studio plumb and framing grid
        val plumbColor = AmberLock.copy(alpha = 0.38f)
        drawLine(plumbColor, Offset(cx, h * 0.08f), Offset(cx, h * 0.92f), 1.4.dp.toPx())
        val cropW = h * 0.72f
        val cropH = h * 0.84f
        val cropLeft = cx - cropW / 2f
        val cropTop = h * 0.08f
        drawRoundRect(
            color = Color.White.copy(alpha = 0.24f),
            topLeft = Offset(cropLeft, cropTop),
            size = Size(cropW, cropH),
            cornerRadius = CornerRadius(10.dp.toPx()),
            style = Stroke(width = 1.2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f))
        )

        // Minimalist hanger + structured blazer/coat silhouette
        val hookPath = Path().apply {
            moveTo(cx, h * 0.20f)
            cubicTo(cx, h * 0.13f, cx + 10.dp.toPx(), h * 0.13f, cx + 8.dp.toPx(), h * 0.18f)
        }
        drawPath(hookPath, color = AmberLock.copy(alpha = 0.9f), style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round))

        val shoulderW = cropW * 0.42f
        val waistW = cropW * 0.30f
        val hemW = cropW * 0.39f
        val garmentPath = Path().apply {
            moveTo(cx, h * 0.22f)
            lineTo(cx - shoulderW, h * 0.32f)
            lineTo(cx - shoulderW * 1.15f, h * 0.68f)
            lineTo(cx - shoulderW * 0.80f, h * 0.70f)
            lineTo(cx - waistW * 0.88f, h * 0.47f)
            lineTo(cx - hemW, h * 0.84f)
            lineTo(cx + hemW, h * 0.84f)
            lineTo(cx + waistW * 0.88f, h * 0.47f)
            lineTo(cx + shoulderW * 0.80f, h * 0.70f)
            lineTo(cx + shoulderW * 1.15f, h * 0.68f)
            lineTo(cx + shoulderW, h * 0.32f)
            close()
        }
        drawPath(
            path = garmentPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF3A3F4B),
                    Color(0xFF232732)
                ),
                startY = h * 0.22f,
                endY = h * 0.84f
            )
        )
        drawPath(
            path = garmentPath,
            color = Color.White.copy(alpha = 0.35f),
            style = Stroke(width = 1.4.dp.toPx())
        )

        // Tailored lapel V lines
        val lapelPath = Path().apply {
            moveTo(cx - 10.dp.toPx(), h * 0.24f)
            lineTo(cx, h * 0.50f)
            lineTo(cx + 10.dp.toPx(), h * 0.24f)
        }
        drawPath(lapelPath, color = AmberLock.copy(alpha = 0.75f), style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round))

        // Corner focus brackets
        val tick = 14.dp.toPx()
        val r = cropLeft + cropW
        val b = cropTop + cropH
        drawLine(AmberLock, Offset(cropLeft, cropTop), Offset(cropLeft + tick, cropTop), 2.5.dp.toPx(), StrokeCap.Round)
        drawLine(AmberLock, Offset(cropLeft, cropTop), Offset(cropLeft, cropTop + tick), 2.5.dp.toPx(), StrokeCap.Round)
        drawLine(AmberLock, Offset(r, cropTop), Offset(r - tick, cropTop), 2.5.dp.toPx(), StrokeCap.Round)
        drawLine(AmberLock, Offset(r, cropTop), Offset(r, cropTop + tick), 2.5.dp.toPx(), StrokeCap.Round)
        drawLine(AmberLock, Offset(cropLeft, b), Offset(cropLeft + tick, b), 2.5.dp.toPx(), StrokeCap.Round)
        drawLine(AmberLock, Offset(cropLeft, b), Offset(cropLeft, b - tick), 2.5.dp.toPx(), StrokeCap.Round)
        drawLine(AmberLock, Offset(r, b), Offset(r - tick, b), 2.5.dp.toPx(), StrokeCap.Round)
        drawLine(AmberLock, Offset(r, b), Offset(r, b - tick), 2.5.dp.toPx(), StrokeCap.Round)
    }
}

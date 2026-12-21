package com.picpocket.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.picpocket.app.domain.LiveTelemetry
import com.picpocket.app.domain.OverlayGuideType
import com.picpocket.app.domain.ReadinessStatus
import com.picpocket.app.ui.theme.ElectricLime
import com.picpocket.app.ui.theme.EmeraldReady
import com.picpocket.app.ui.theme.HotCoral
import com.picpocket.app.ui.theme.Obsidian
import com.picpocket.app.ui.theme.VioletFashion
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Precision camera viewfinder overlay featuring:
 * - Dynamic animated arrow indicators guiding pitch and roll adjustments toward level alignment
 * - Virtual horizon attitude indicator rotating with phone roll
 * - Real-time degree delta badges showing exact tilt distances
 * - Concentric radar lock rings and Green-Lock check indicators upon reaching level
 * - Vertical-tailored ghost composition guides (food hybrid, portrait eyeline, real estate verticals, etc.)
 */
@Composable
fun VerticalViewfinderOverlay(
    guideType: OverlayGuideType,
    readiness: ReadinessStatus,
    telemetry: LiveTelemetry? = null,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "sensorCoaching")

    // Flowing cycle for directional arrow indicators (traveling 0 -> 1)
    val arrowPulseFraction by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "arrowPulse"
    )

    // Concentric expanding lock ring when level alignment is locked
    val lockPulseFraction by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "lockPulse"
    )

    // Glow pulse for guidance indicators
    val glowIntensity by infiniteTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 450, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowIntensity"
    )

    val pitchDelta = readiness.pitchDeltaDeg
    val rollDelta = readiness.rollDeltaDeg
    val pitchTolerance = readiness.targetAngle.pitchToleranceDeg
    val rollTolerance = readiness.targetAngle.rollToleranceDeg

    val pitchOff = abs(pitchDelta) > pitchTolerance
    val rollOff = abs(rollDelta) > rollTolerance
    val isLevel = readiness.angleOk || (!pitchOff && !rollOff)

    val activeColor = if (isLevel) EmeraldReady else ElectricLime
    val guideColor = Color.White.copy(alpha = 0.28f)
    val pitchColor = if (abs(pitchDelta) > 12f) HotCoral else ElectricLime
    val rollColor = if (abs(rollDelta) > 7f) HotCoral else ElectricLime

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f
            val strokeThin = 1.2.dp.toPx()
            val strokeFocus = 1.9.dp.toPx()
            val dash = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)

            // Subtle rule-of-thirds frame lines
            drawLine(guideColor.copy(alpha = 0.12f), Offset(w / 3f, 0f), Offset(w / 3f, h), strokeThin)
            drawLine(guideColor.copy(alpha = 0.12f), Offset(2f * w / 3f, 0f), Offset(2f * w / 3f, h), strokeThin)
            drawLine(guideColor.copy(alpha = 0.12f), Offset(0f, h / 3f), Offset(w, h / 3f), strokeThin)
            drawLine(guideColor.copy(alpha = 0.12f), Offset(0f, 2f * h / 3f), Offset(w, 2f * h / 3f), strokeThin)

            // 1. Vertical-specific composition guides
            when (guideType) {
                OverlayGuideType.FOOD_HYBRID -> {
                    val radius = min(w, h) * 0.28f
                    drawCircle(
                        color = activeColor.copy(alpha = 0.40f),
                        radius = radius,
                        center = Offset(cx, cy),
                        style = Stroke(width = strokeFocus, pathEffect = dash)
                    )
                }
                OverlayGuideType.PORTRAIT_EYELINE -> {
                    val eyeLineY = h * 0.36f
                    drawLine(
                        color = activeColor.copy(alpha = 0.50f),
                        start = Offset(w * 0.14f, eyeLineY),
                        end = Offset(w * 0.86f, eyeLineY),
                        strokeWidth = strokeFocus,
                        pathEffect = dash
                    )
                    val ovalW = w * 0.44f
                    val ovalH = ovalW * 1.28f
                    drawOval(
                        color = guideColor.copy(alpha = 0.45f),
                        topLeft = Offset(cx - ovalW / 2f, eyeLineY - ovalH * 0.35f),
                        size = Size(ovalW, ovalH),
                        style = Stroke(width = strokeThin, pathEffect = dash)
                    )
                }
                OverlayGuideType.REAL_ESTATE_VERTICALS -> {
                    val leftX = w * 0.18f
                    val rightX = w * 0.82f
                    drawLine(activeColor.copy(alpha = 0.52f), Offset(leftX, h * 0.14f), Offset(leftX, h * 0.84f), strokeFocus)
                    drawLine(activeColor.copy(alpha = 0.52f), Offset(rightX, h * 0.14f), Offset(rightX, h * 0.84f), strokeFocus)
                    drawLine(
                        color = guideColor.copy(alpha = 0.40f),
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
                        color = activeColor.copy(alpha = 0.42f),
                        topLeft = topLeft,
                        size = Size(boxW, boxH),
                        cornerRadius = CornerRadius(14.dp.toPx()),
                        style = Stroke(width = strokeThin, pathEffect = dash)
                    )
                    val tick = 20.dp.toPx()
                    val r = topLeft.x + boxW
                    val b = topLeft.y + boxH
                    drawLine(activeColor, topLeft, Offset(topLeft.x + tick, topLeft.y), 2.8.dp.toPx(), StrokeCap.Round)
                    drawLine(activeColor, topLeft, Offset(topLeft.x, topLeft.y + tick), 2.8.dp.toPx(), StrokeCap.Round)
                    drawLine(activeColor, Offset(r, topLeft.y), Offset(r - tick, topLeft.y), 2.8.dp.toPx(), StrokeCap.Round)
                    drawLine(activeColor, Offset(r, topLeft.y), Offset(r, topLeft.y + tick), 2.8.dp.toPx(), StrokeCap.Round)
                    drawLine(activeColor, Offset(topLeft.x, b), Offset(topLeft.x + tick, b), 2.8.dp.toPx(), StrokeCap.Round)
                    drawLine(activeColor, Offset(topLeft.x, b), Offset(topLeft.x, b - tick), 2.8.dp.toPx(), StrokeCap.Round)
                    drawLine(activeColor, Offset(r, b), Offset(r - tick, b), 2.8.dp.toPx(), StrokeCap.Round)
                    drawLine(activeColor, Offset(r, b), Offset(r, b - tick), 2.8.dp.toPx(), StrokeCap.Round)
                }
                OverlayGuideType.APPAREL_PLUMB -> {
                    val frameW = w * 0.58f
                    val frameH = h * 0.62f
                    drawRoundRect(
                        color = activeColor.copy(alpha = 0.45f),
                        topLeft = Offset(cx - frameW / 2f, cy - frameH / 2f),
                        size = Size(frameW, frameH),
                        cornerRadius = CornerRadius(12.dp.toPx()),
                        style = Stroke(width = strokeFocus, pathEffect = dash)
                    )
                    drawLine(
                        color = guideColor.copy(alpha = 0.50f),
                        start = Offset(cx, cy - frameH / 2f - 8.dp.toPx()),
                        end = Offset(cx, cy + frameH / 2f + 8.dp.toPx()),
                        strokeWidth = strokeThin
                    )
                }
            }

            // 2. Fixed Horizon Reference Wings (Attitude HUD)
            val reticleRingR = 24.dp.toPx()
            val wingInner = reticleRingR + 6.dp.toPx()
            val wingOuter = reticleRingR + 48.dp.toPx()
            val wingColor = if (isLevel) EmeraldReady else Color.White.copy(alpha = 0.45f)
            val wingStroke = if (isLevel) 2.4.dp.toPx() else 1.6.dp.toPx()

            // Left fixed wing with attitude bracket
            drawLine(wingColor, Offset(cx - wingOuter, cy), Offset(cx - wingInner, cy), wingStroke, StrokeCap.Round)
            drawLine(wingColor, Offset(cx - wingOuter, cy), Offset(cx - wingOuter, cy + 6.dp.toPx()), wingStroke, StrokeCap.Round)

            // Right fixed wing with attitude bracket
            drawLine(wingColor, Offset(cx + wingInner, cy), Offset(cx + wingOuter, cy), wingStroke, StrokeCap.Round)
            drawLine(wingColor, Offset(cx + wingOuter, cy), Offset(cx + wingOuter, cy + 6.dp.toPx()), wingStroke, StrokeCap.Round)

            // 3. Dynamic Rotating Artificial Horizon Bar
            rotate(degrees = -rollDelta, pivot = Offset(cx, cy)) {
                val movingColor = if (!rollOff) EmeraldReady.copy(alpha = 0.95f) else rollColor.copy(alpha = 0.85f)
                val movingStroke = if (!rollOff) 2.2.dp.toPx() else 1.8.dp.toPx()
                val moveInner = reticleRingR + 7.dp.toPx()
                val moveOuter = reticleRingR + 42.dp.toPx()

                drawLine(movingColor, Offset(cx - moveOuter, cy), Offset(cx - moveInner, cy), movingStroke, StrokeCap.Round)
                drawLine(movingColor, Offset(cx + moveInner, cy), Offset(cx + moveOuter, cy), movingStroke, StrokeCap.Round)
            }

            // 4. Central Bullseye Reticle Base
            drawCircle(
                color = Obsidian.copy(alpha = 0.55f),
                radius = reticleRingR,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = activeColor,
                radius = reticleRingR,
                center = Offset(cx, cy),
                style = Stroke(width = if (isLevel) 2.6.dp.toPx() else 1.6.dp.toPx())
            )

            // Inward tick marks on reticle ring at 0, 90, 180, 270 deg
            val tickLen = 4.5.dp.toPx()
            val tickColor = activeColor.copy(alpha = 0.75f)
            drawLine(tickColor, Offset(cx, cy - reticleRingR), Offset(cx, cy - reticleRingR + tickLen), 1.5.dp.toPx(), StrokeCap.Round)
            drawLine(tickColor, Offset(cx, cy + reticleRingR), Offset(cx, cy + reticleRingR - tickLen), 1.5.dp.toPx(), StrokeCap.Round)
            drawLine(tickColor, Offset(cx - reticleRingR, cy), Offset(cx - reticleRingR + tickLen, cy), 1.5.dp.toPx(), StrokeCap.Round)
            drawLine(tickColor, Offset(cx + reticleRingR, cy), Offset(cx + reticleRingR - tickLen, cy), 1.5.dp.toPx(), StrokeCap.Round)

            // 5. Level Lock Concentric Expanding Wave (when level achieved)
            if (isLevel) {
                val lockR = reticleRingR + (lockPulseFraction * 20.dp.toPx())
                val lockAlpha = (1f - lockPulseFraction) * 0.75f
                drawCircle(
                    color = EmeraldReady.copy(alpha = lockAlpha),
                    radius = lockR,
                    center = Offset(cx, cy),
                    style = Stroke(width = 2.dp.toPx())
                )
                // Center solid locked dot
                drawCircle(
                    color = EmeraldReady,
                    radius = 5.dp.toPx(),
                    center = Offset(cx, cy)
                )
            } else {
                // 6. Floating Vector Dot (showing where the phone angle is right now)
                val clampedDx = (rollDelta / 25f).coerceIn(-1f, 1f) * 36.dp.toPx()
                val clampedDy = (pitchDelta / 35f).coerceIn(-1f, 1f) * 36.dp.toPx()
                val dotCenter = Offset(cx + clampedDx, cy + clampedDy)

                // Dotted vector connecting line pulling dot toward dead center
                drawLine(
                    color = (if (pitchOff || rollOff) HotCoral else ElectricLime).copy(alpha = 0.45f),
                    start = dotCenter,
                    end = Offset(cx, cy),
                    strokeWidth = 1.4.dp.toPx(),
                    pathEffect = dash
                )
                drawCircle(
                    color = Color.White,
                    radius = 4.8.dp.toPx(),
                    center = dotCenter
                )
                drawCircle(
                    color = if (pitchOff || rollOff) HotCoral else ElectricLime,
                    radius = 2.6.dp.toPx(),
                    center = dotCenter
                )
            }

            // 7. Dynamic Animated Arrow Indicators for Pitch Adjustments
            if (pitchOff) {
                val arm = 9.dp.toPx()
                val chevronStroke = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round)
                val travel = 20.dp.toPx()

                if (pitchDelta > 0) {
                    // Phone tilted too flat/down -> Cascade of 3 arrows pointing UP
                    for (i in 0..2) {
                        val phase = (arrowPulseFraction + (i * 0.33f)) % 1.0f
                        val yShift = phase * travel
                        val alpha = (sin(phase * PI.toFloat())).coerceIn(0f, 1f) * glowIntensity
                        val ay = (cy - reticleRingR - 6.dp.toPx()) - yShift

                        val path = Path().apply {
                            moveTo(cx - arm, ay + arm * 0.6f)
                            lineTo(cx, ay - arm * 0.4f)
                            lineTo(cx + arm, ay + arm * 0.6f)
                        }
                        drawPath(path, color = pitchColor.copy(alpha = alpha), style = chevronStroke)
                    }
                } else {
                    // Phone tilted too upright/back -> Cascade of 3 arrows pointing DOWN
                    for (i in 0..2) {
                        val phase = (arrowPulseFraction + (i * 0.33f)) % 1.0f
                        val yShift = phase * travel
                        val alpha = (sin(phase * PI.toFloat())).coerceIn(0f, 1f) * glowIntensity
                        val ay = (cy + reticleRingR + 6.dp.toPx()) + yShift

                        val path = Path().apply {
                            moveTo(cx - arm, ay - arm * 0.6f)
                            lineTo(cx, ay + arm * 0.4f)
                            lineTo(cx + arm, ay - arm * 0.6f)
                        }
                        drawPath(path, color = pitchColor.copy(alpha = alpha), style = chevronStroke)
                    }
                }
            }

            // 8. Dynamic Animated Arrow Indicators for Roll (Horizon Leveling)
            if (rollOff) {
                val arcRadius = reticleRingR + 15.dp.toPx()
                val arcStroke = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)

                if (rollDelta > 0) {
                    // Rotate Clockwise (Right side down, need to rotate right)
                    // Draw animated arc in top-right quadrant
                    val sweep = 35f * glowIntensity
                    drawArc(
                        color = rollColor.copy(alpha = 0.85f * glowIntensity),
                        startAngle = -75f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = Offset(cx - arcRadius, cy - arcRadius),
                        size = Size(arcRadius * 2, arcRadius * 2),
                        style = arcStroke
                    )
                    // Arrowhead at the tip of the clockwise arc
                    val tipAngleRad = (-75f + sweep) * (PI.toFloat() / 180f)
                    val tipX = cx + arcRadius * cos(tipAngleRad)
                    val tipY = cy + arcRadius * sin(tipAngleRad)
                    val arrowHead = Path().apply {
                        moveTo(tipX - 6.dp.toPx(), tipY - 5.dp.toPx())
                        lineTo(tipX, tipY)
                        lineTo(tipX - 7.dp.toPx(), tipY + 4.dp.toPx())
                    }
                    drawPath(arrowHead, color = rollColor, style = arcStroke)

                    // Also horizontal chevrons on right wing flowing outward
                    val rightBaseX = cx + wingOuter + 6.dp.toPx()
                    for (i in 0..1) {
                        val phase = (arrowPulseFraction + (i * 0.5f)) % 1.0f
                        val xShift = phase * 16.dp.toPx()
                        val alpha = (sin(phase * PI.toFloat())).coerceIn(0f, 1f) * glowIntensity
                        val ax = rightBaseX + xShift
                        val arm = 7.dp.toPx()
                        val path = Path().apply {
                            moveTo(ax - arm * 0.5f, cy - arm)
                            lineTo(ax + arm * 0.5f, cy)
                            lineTo(ax - arm * 0.5f, cy + arm)
                        }
                        drawPath(path, color = rollColor.copy(alpha = alpha), style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round))
                    }
                } else {
                    // Rotate Counter-Clockwise (Left side down, need to rotate left)
                    val sweep = -35f * glowIntensity
                    drawArc(
                        color = rollColor.copy(alpha = 0.85f * glowIntensity),
                        startAngle = -105f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = Offset(cx - arcRadius, cy - arcRadius),
                        size = Size(arcRadius * 2, arcRadius * 2),
                        style = arcStroke
                    )
                    val tipAngleRad = (-105f + sweep) * (PI.toFloat() / 180f)
                    val tipX = cx + arcRadius * cos(tipAngleRad)
                    val tipY = cy + arcRadius * sin(tipAngleRad)
                    val arrowHead = Path().apply {
                        moveTo(tipX + 6.dp.toPx(), tipY - 5.dp.toPx())
                        lineTo(tipX, tipY)
                        lineTo(tipX + 7.dp.toPx(), tipY + 4.dp.toPx())
                    }
                    drawPath(arrowHead, color = rollColor, style = arcStroke)

                    // Also horizontal chevrons on left wing flowing outward
                    val leftBaseX = cx - wingOuter - 6.dp.toPx()
                    for (i in 0..1) {
                        val phase = (arrowPulseFraction + (i * 0.5f)) % 1.0f
                        val xShift = phase * 16.dp.toPx()
                        val alpha = (sin(phase * PI.toFloat())).coerceIn(0f, 1f) * glowIntensity
                        val ax = leftBaseX - xShift
                        val arm = 7.dp.toPx()
                        val path = Path().apply {
                            moveTo(ax + arm * 0.5f, cy - arm)
                            lineTo(ax - arm * 0.5f, cy)
                            lineTo(ax + arm * 0.5f, cy + arm)
                        }
                        drawPath(path, color = rollColor.copy(alpha = alpha), style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round))
                    }
                }
            }
        }

        // 9. Floating Exact Degree Guidance Badges around the Reticle
        // Pitch guidance badge
        if (pitchOff) {
            val yOffset = if (pitchDelta > 0) (-76).dp else 76.dp
            Surface(
                shape = RoundedCornerShape(50),
                color = Obsidian.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, pitchColor.copy(alpha = 0.85f)),
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = yOffset)
            ) {
                Text(
                    text = if (pitchDelta > 0) "▲ TILT UP +${abs(pitchDelta).toInt()}°" else "▼ TILT DOWN -${abs(pitchDelta).toInt()}°",
                    style = MaterialTheme.typography.labelSmall,
                    color = pitchColor,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                )
            }
        }

        // Roll guidance badge
        if (rollOff) {
            val xOffset = if (rollDelta > 0) 100.dp else (-100).dp
            Surface(
                shape = RoundedCornerShape(50),
                color = Obsidian.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, rollColor.copy(alpha = 0.85f)),
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(x = xOffset, y = (-2).dp)
            ) {
                Text(
                    text = if (rollDelta > 0) "↻ ROTATE +${abs(rollDelta).toInt()}°" else "↺ ROTATE -${abs(rollDelta).toInt()}°",
                    style = MaterialTheme.typography.labelSmall,
                    color = rollColor,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        // Level locked badge
        if (isLevel) {
            Surface(
                shape = RoundedCornerShape(50),
                color = Obsidian.copy(alpha = 0.90f),
                border = BorderStroke(1.2.dp, EmeraldReady),
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = 52.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = EmeraldReady,
                        modifier = Modifier.size(13.dp)
                    )
                    val lockLabel = if (readiness.targetAngle.targetPitchDeg == 0f) {
                        "0.0° LEVEL LOCKED"
                    } else {
                        "${readiness.targetAngle.targetPitchDeg.toInt()}° ANGLE LOCKED"
                    }
                    Text(
                        text = lockLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldReady,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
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

        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF13151B), Color(0xFF1F1B29), Color(0xFF0E1015)),
                start = Offset.Zero,
                end = Offset(w, h)
            )
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(VioletFashion.copy(alpha = 0.34f), ElectricLime.copy(alpha = 0.14f), Color.Transparent),
                center = Offset(cx, h * 0.42f),
                radius = w * 0.52f
            ),
            center = Offset(cx, h * 0.42f),
            radius = w * 0.52f
        )

        val plumbColor = ElectricLime.copy(alpha = 0.38f)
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

        val hookPath = Path().apply {
            moveTo(cx, h * 0.20f)
            cubicTo(cx, h * 0.13f, cx + 10.dp.toPx(), h * 0.13f, cx + 8.dp.toPx(), h * 0.18f)
        }
        drawPath(hookPath, color = ElectricLime.copy(alpha = 0.9f), style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round))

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
            brush = Brush.verticalGradient(colors = listOf(Color(0xFF3A3F4B), Color(0xFF232732)), startY = h * 0.22f, endY = h * 0.84f)
        )
        drawPath(path = garmentPath, color = Color.White.copy(alpha = 0.35f), style = Stroke(width = 1.4.dp.toPx()))

        val lapelPath = Path().apply {
            moveTo(cx - 10.dp.toPx(), h * 0.24f)
            lineTo(cx, h * 0.50f)
            lineTo(cx + 10.dp.toPx(), h * 0.24f)
        }
        drawPath(lapelPath, color = ElectricLime.copy(alpha = 0.75f), style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round))

        val tick = 14.dp.toPx()
        val r = cropLeft + cropW
        val b = cropTop + cropH
        drawLine(ElectricLime, Offset(cropLeft, cropTop), Offset(cropLeft + tick, cropTop), 2.5.dp.toPx(), StrokeCap.Round)
        drawLine(ElectricLime, Offset(cropLeft, cropTop), Offset(cropLeft, cropTop + tick), 2.5.dp.toPx(), StrokeCap.Round)
        drawLine(ElectricLime, Offset(r, cropTop), Offset(r - tick, cropTop), 2.5.dp.toPx(), StrokeCap.Round)
        drawLine(ElectricLime, Offset(r, cropTop), Offset(r, cropTop + tick), 2.5.dp.toPx(), StrokeCap.Round)
        drawLine(ElectricLime, Offset(cropLeft, b), Offset(cropLeft + tick, b), 2.5.dp.toPx(), StrokeCap.Round)
        drawLine(ElectricLime, Offset(cropLeft, b), Offset(cropLeft, b - tick), 2.5.dp.toPx(), StrokeCap.Round)
        drawLine(ElectricLime, Offset(r, b), Offset(r - tick, b), 2.5.dp.toPx(), StrokeCap.Round)
        drawLine(ElectricLime, Offset(r, b), Offset(r, b - tick), 2.5.dp.toPx(), StrokeCap.Round)
    }
}

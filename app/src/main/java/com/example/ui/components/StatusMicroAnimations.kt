package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.StatusCompleted
import com.example.ui.theme.StatusWishlist
import kotlin.math.sin

/**
 * Pure geometry & phase timing math for Arşivim micro-animations (unit-tested).
 */
object MicroAnimationMath {

    data class CheckmarkFrame(
        val circleFillAlpha: Float,
        val ringSweepDegrees: Float,
        val checkStrokeFraction: Float,
        val burstRingRadiusScale: Float,
        val burstRingAlpha: Float,
        val popScale: Float
    )

    /**
     * Maps normalized progress [0f..1f] of the "Bitirdim" checkmark animation into
     * coordinated circle-fill, perimeter sweep, path-drawn tick, and subtle celebration halo.
     */
    fun checkmarkFrame(progress: Float): CheckmarkFrame {
        val t = progress.coerceIn(0f, 1f)
        val circleFill = (t / 0.34f).coerceIn(0f, 1f)
        val ringSweep = ((t / 0.48f).coerceIn(0f, 1f)) * 360f
        val checkStroke = ((t - 0.30f) / 0.62f).coerceIn(0f, 1f)

        // Burst halo appears briefly between 0.35 and 1.0 then fades out completely
        val burstT = ((t - 0.35f) / 0.65f).coerceIn(0f, 1f)
        val burstScale = 0.85f + burstT * 0.62f
        val burstAlpha = if (t <= 0.35f) 0f else (1f - burstT) * 0.52f

        // Crisp spring-like pop peaking near t = 0.42
        val pop = 1f + sin(t * Math.PI).toFloat().coerceAtLeast(0f) * 0.14f

        return CheckmarkFrame(
            circleFillAlpha = circleFill,
            ringSweepDegrees = ringSweep,
            checkStrokeFraction = checkStroke,
            burstRingRadiusScale = burstScale,
            burstRingAlpha = burstAlpha,
            popScale = pop
        )
    }

    /**
     * Computes volume-preserving vertical scale factor for the liquid bottom navigation pill
     * as it stretches horizontally across tabs.
     */
    fun liquidPillVerticalScale(currentWidth: Float, targetWidth: Float): Float {
        if (targetWidth <= 1f || currentWidth <= 1f) return 1f
        val stretchRatio = (currentWidth / targetWidth).coerceIn(0.85f, 2.4f)
        return if (stretchRatio > 1.02f) {
            (1f - (stretchRatio - 1f) * 0.11f).coerceIn(0.84f, 1f)
        } else {
            1f
        }
    }
}

/**
 * Custom Canvas checkmark that literally draws itself along its stroke path with a subtle
 * celebration ring whenever [checked] transitions from `false` -> `true` (e.g. tapping "Bitirdim").
 *
 * When already `checked == true` on initial composition (e.g. scrolling a list), renders settled
 * immediately without noisy re-animation.
 */
@Composable
fun AnimatedDrawnCheckmark(
    checked: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    accentColor: Color = StatusCompleted,
    checkColor: Color = Color(0xFF0B0B10),
    filledDisc: Boolean = true,
    contentDesc: String? = null
) {
    var previousChecked by remember { mutableStateOf(checked) }
    val progress = remember { Animatable(if (checked) 1f else 0f) }

    LaunchedEffect(checked) {
        if (checked && !previousChecked) {
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing)
            )
        } else if (!checked) {
            progress.snapTo(0f)
        } else if (progress.value < 1f) {
            progress.snapTo(1f)
        }
        previousChecked = checked
    }

    val frame = MicroAnimationMath.checkmarkFrame(progress.value)

    Canvas(
        modifier = modifier
            .size(size)
            .then(
                if (contentDesc != null) Modifier.semantics { contentDescription = contentDesc }
                else Modifier
            )
            .graphicsLayer {
                scaleX = if (checked) frame.popScale else 1f
                scaleY = if (checked) frame.popScale else 1f
            }
    ) {
        val w = this.size.width
        val h = this.size.height
        val radius = this.size.minDimension * 0.44f
        val center = Offset(w / 2f, h / 2f)
        val strokeW = (this.size.minDimension * 0.115f).coerceAtLeast(1.6.dp.toPx())

        if (!checked) {
            // Subtle crisp unfilled ring + muted checkmark silhouette when unselected
            drawCircle(
                color = accentColor.copy(alpha = 0.55f),
                radius = radius,
                center = center,
                style = Stroke(width = strokeW * 0.85f)
            )
            val idleCheck = Path().apply {
                moveTo(w * 0.30f, h * 0.52f)
                lineTo(w * 0.44f, h * 0.65f)
                lineTo(w * 0.71f, h * 0.37f)
            }
            drawPath(
                path = idleCheck,
                color = accentColor.copy(alpha = 0.55f),
                style = Stroke(width = strokeW * 0.85f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            return@Canvas
        }

        // 1. Subtle expanding celebration ring during draw-in
        if (frame.burstRingAlpha > 0.01f) {
            drawCircle(
                color = accentColor.copy(alpha = frame.burstRingAlpha),
                radius = radius * frame.burstRingRadiusScale,
                center = center,
                style = Stroke(width = strokeW * 0.65f)
            )
        }

        // 2. Filled disc or outlined ring sweeping into place
        if (filledDisc) {
            drawCircle(
                color = accentColor.copy(alpha = frame.circleFillAlpha),
                radius = radius,
                center = center
            )
        }
        val arcTopLeft = Offset(center.x - radius, center.y - radius)
        drawArc(
            color = accentColor,
            startAngle = -90f,
            sweepAngle = frame.ringSweepDegrees,
            useCenter = false,
            topLeft = arcTopLeft,
            size = Size(radius * 2f, radius * 2f),
            style = Stroke(width = strokeW, cap = StrokeCap.Round)
        )

        // 3. Path-measured self-drawing checkmark tick
        if (frame.checkStrokeFraction > 0.01f) {
            val fullTick = Path().apply {
                moveTo(w * 0.29f, h * 0.52f)
                lineTo(w * 0.44f, h * 0.66f)
                lineTo(w * 0.72f, h * 0.36f)
            }
            val drawnTick = Path()
            val measure = PathMeasure()
            measure.setPath(fullTick, false)
            measure.getSegment(
                startDistance = 0f,
                stopDistance = measure.length * frame.checkStrokeFraction,
                destination = drawnTick,
                startWithMoveTo = true
            )
            drawPath(
                path = drawnTick,
                color = if (filledDisc) checkColor else accentColor,
                style = Stroke(
                    width = strokeW * 1.05f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
        }
    }
}

/**
 * Tailored swallowtail bookmark ribbon that gracefully unfurls downward from the top corner of
 * any poster when added to Wishlist ("Listeme Ekle"), with soft silk-sway spring physics.
 */
@Composable
fun BookmarkRibbonOverlay(
    visible: Boolean,
    modifier: Modifier = Modifier,
    width: Dp = 24.dp,
    height: Dp = 36.dp,
    ribbonColor: Color = StatusWishlist,
    contentDesc: String? = null
) {
    val dropProgress by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = spring(
            dampingRatio = 0.62f,
            stiffness = 340f
        ),
        label = "bookmark_ribbon_drop"
    )

    if (dropProgress <= 0.015f) return

    // Gentle damped silk-sway while unfurling
    val swayDegrees = sin(dropProgress * Math.PI * 2.0).toFloat() * (1f - dropProgress).coerceIn(0f, 1f) * 7f

    Canvas(
        modifier = modifier
            .size(width = width, height = height)
            .then(
                if (contentDesc != null) Modifier.semantics { contentDescription = contentDesc }
                else Modifier
            )
            .graphicsLayer {
                transformOrigin = TransformOrigin(0.5f, 0f)
                scaleY = dropProgress.coerceAtLeast(0.01f)
                rotationZ = swayDegrees
                alpha = (dropProgress * 1.6f).coerceIn(0f, 1f)
            }
    ) {
        val w = this.size.width
        val h = this.size.height
        val notchY = h * 0.78f

        // Soft drop shadow behind ribbon for tactile depth on top of poster artwork
        val shadowPath = Path().apply {
            moveTo(0f, 0f)
            lineTo(w, 0f)
            lineTo(w, h)
            lineTo(w * 0.5f, notchY)
            lineTo(0f, h)
            close()
        }
        drawPath(
            path = shadowPath,
            color = Color.Black.copy(alpha = 0.34f),
            style = Stroke(width = 2.dp.toPx())
        )

        // Main silk ribbon body with warm gold-amber gradient
        val ribbonBrush = Brush.verticalGradient(
            0f to ribbonColor.copy(alpha = 0.98f),
            0.55f to ribbonColor,
            1f to Color(0xFFD97706)
        )
        drawPath(path = shadowPath, brush = ribbonBrush)

        // Delicate specular silk highlight stripe along left edge
        drawLine(
            color = Color.White.copy(alpha = 0.36f),
            start = Offset(w * 0.16f, 0f),
            end = Offset(w * 0.16f, h * 0.86f),
            strokeWidth = 1.dp.toPx()
        )

        // Fine embossed border along outer ribbon contour
        drawPath(
            path = shadowPath,
            color = Color.White.copy(alpha = 0.28f),
            style = Stroke(width = 0.75.dp.toPx())
        )

        // Tiny crisp 4-point star emblem centered on the upper ribbon
        val cx = w * 0.5f
        val cy = h * 0.38f
        val rOuter = w * 0.22f
        val rInner = rOuter * 0.42f
        val starPath = Path().apply {
            moveTo(cx, cy - rOuter)
            lineTo(cx + rInner, cy - rInner)
            lineTo(cx + rOuter, cy)
            lineTo(cx + rInner, cy + rInner)
            lineTo(cx, cy + rOuter)
            lineTo(cx - rInner, cy + rInner)
            lineTo(cx - rOuter, cy)
            lineTo(cx - rInner, cy - rInner)
            close()
        }
        drawPath(path = starPath, color = Color(0xFF0B0B10).copy(alpha = 0.86f))
    }
}

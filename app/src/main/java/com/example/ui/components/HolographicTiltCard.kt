package com.example.ui.components

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.theme.ElectricVioletBright
import com.example.ui.theme.StarGold
import kotlin.math.hypot

/**
 * Normalized device tilt vector in [-1f..1f] where:
 * - [x] = roll (left negative, right positive)
 * - [y] = relative pitch from neutral holding angle (tilt up negative, tilt down positive)
 */
@Immutable
data class TiltVector(
    val x: Float = 0f,
    val y: Float = 0f
)

val LocalDeviceTilt = compositionLocalOf { TiltVector() }

/**
 * Pure math helpers for holographic 3D tilt and specular foil geometry (unit-tested).
 */
object HolographicTiltMath {

    /**
     * Converts raw gravity/accelerometer axes (m/s^2) into a normalized [-1..1] tilt vector
     * relative to a neutral ergonomic phone holding angle [baselineY].
     */
    fun normalizeGravity(
        gx: Float,
        gy: Float,
        baselineY: Float = 5.2f,
        maxRange: Float = 4.6f
    ): TiltVector {
        val safeRange = maxRange.coerceAtLeast(1f)
        val normX = (-gx / safeRange).coerceIn(-1f, 1f)
        val normY = ((gy - baselineY) / safeRange).coerceIn(-1f, 1f)
        return TiltVector(x = normX, y = normY)
    }

    /**
     * Converts a local pointer position inside a card of [width] x [height] into [-1..1] tilt axes.
     */
    fun normalizeTouchOffset(
        localX: Float,
        localY: Float,
        width: Float,
        height: Float
    ): TiltVector {
        if (width <= 1f || height <= 1f) return TiltVector()
        val nx = ((localX / width) * 2f - 1f).coerceIn(-1f, 1f)
        val ny = ((localY / height) * 2f - 1f).coerceIn(-1f, 1f)
        return TiltVector(x = nx, y = ny)
    }

    /**
     * Blends active touch tilt with ambient gyroscope tilt so finger inspection takes immediate
     * tactile priority while hands-free phone tilting remains smoothly responsive.
     */
    fun blendTilt(
        sensorTilt: TiltVector,
        touchTilt: TiltVector,
        isTouching: Boolean
    ): TiltVector {
        return if (isTouching) {
            TiltVector(
                x = (touchTilt.x * 0.85f + sensorTilt.x * 0.15f).coerceIn(-1f, 1f),
                y = (touchTilt.y * 0.85f + sensorTilt.y * 0.15f).coerceIn(-1f, 1f)
            )
        } else {
            sensorTilt
        }
    }
}

/**
 * Visual foil finish presets tailored to each collector surface in Arşivim.
 */
enum class HolographicStyle {
    /** Warm champagne gold foil + silver specular rim for Profile Favorite 4 cards. */
    COLLECTOR_GOLD,

    /** Prismatic collector-grade S-Tier foil with subtle violet/gold/cyan refraction. */
    PRISMATIC_S_TIER,

    /** Refined cinema-glass specular sheen tinted by the poster's own accent color. */
    EDITORIAL_HERO
}

/**
 * Provides a single lifecycle-aware gravity/accelerometer tilt stream to the entire Compose tree,
 * avoiding duplicate sensor listeners across cards and pausing cleanly when backgrounded.
 */
@Composable
fun DeviceTiltProvider(
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var tilt by remember { mutableStateOf(TiltVector()) }

    DisposableEffect(context, lifecycleOwner) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val sensor = sensorManager?.getDefaultSensor(Sensor.TYPE_GRAVITY)
            ?: sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        if (sensorManager == null || sensor == null) {
            onDispose { }
        } else {
            var filteredGx = 0f
            var filteredGy = 5.2f
            var baselineSamples = 0
            var baselineSumY = 0f
            var calibratedBaselineY = 5.2f
            var registered = false

            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    val rawX = event.values.getOrNull(0) ?: return
                    val rawY = event.values.getOrNull(1) ?: return
                    // Low-pass filter removes hand micro-jitter while keeping tilt silky
                    val alpha = 0.14f
                    filteredGx += alpha * (rawX - filteredGx)
                    filteredGy += alpha * (rawY - filteredGy)

                    if (baselineSamples < 10) {
                        baselineSumY += filteredGy
                        baselineSamples++
                        calibratedBaselineY = baselineSumY / baselineSamples.toFloat()
                    } else {
                        // Ultra-slow drift recentering so changing posture (sitting -> lying down) stays balanced
                        calibratedBaselineY += 0.0025f * (filteredGy - calibratedBaselineY)
                    }

                    val next = HolographicTiltMath.normalizeGravity(
                        gx = filteredGx,
                        gy = filteredGy,
                        baselineY = calibratedBaselineY
                    )
                    // Deadzone avoids needless recompositions when phone rests flat on a table
                    if (hypot(next.x - tilt.x, next.y - tilt.y) > 0.012f) {
                        tilt = next
                    }
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }

            fun register() {
                if (!registered) {
                    registered = sensorManager.registerListener(
                        listener,
                        sensor,
                        SensorManager.SENSOR_DELAY_GAME
                    )
                }
            }

            fun unregister() {
                if (registered) {
                    sensorManager.unregisterListener(listener)
                    registered = false
                }
            }

            val observer = LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_RESUME -> register()
                    Lifecycle.Event.ON_PAUSE -> unregister()
                    else -> Unit
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                register()
            }

            onDispose {
                lifecycleOwner.lifecycle.removeObserver(observer)
                unregister()
            }
        }
    }

    CompositionLocalProvider(LocalDeviceTilt provides tilt) {
        content()
    }
}

/**
 * Wraps any collector poster card (Hero, Favorite 4, S-Tier, Detail Poster) with:
 * - Smooth 3D perspective tilt driven by BOTH phone gyroscope/gravity AND live finger touch
 * - Non-intrusive pointer tracking (PointerEventPass.Initial) so clicks, long-presses, and pager swipes work 100% natively
 * - Multi-layered metallic holographic foil sweep + directional Fresnel edge highlight
 */
@Composable
fun HolographicTiltCard(
    shape: Shape,
    cornerRadius: Dp,
    modifier: Modifier = Modifier,
    style: HolographicStyle = HolographicStyle.EDITORIAL_HERO,
    accentColor: Color = ElectricVioletBright,
    maxTiltDegrees: Float = 9.5f,
    foilIntensity: Float = 1f,
    ambientBreathEnabled: Boolean = true,
    enabled: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val sensorTilt = LocalDeviceTilt.current
    val density = LocalDensity.current.density

    var cardSize by remember { mutableStateOf(IntSize.Zero) }
    var isTouching by remember { mutableStateOf(false) }
    var touchTiltX by remember { mutableFloatStateOf(0f) }
    var touchTiltY by remember { mutableFloatStateOf(0f) }

    val targetTilt = if (enabled) {
        HolographicTiltMath.blendTilt(
            sensorTilt = sensorTilt,
            touchTilt = TiltVector(touchTiltX, touchTiltY),
            isTouching = isTouching
        )
    } else {
        TiltVector()
    }

    val smoothX by animateFloatAsState(
        targetValue = targetTilt.x,
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "holo_tilt_x"
    )
    val smoothY by animateFloatAsState(
        targetValue = targetTilt.y,
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "holo_tilt_y"
    )
    val touchLift by animateFloatAsState(
        targetValue = if (enabled && isTouching) 1.022f else 1f,
        animationSpec = spring(
            dampingRatio = 0.76f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "holo_touch_lift"
    )

    // Subtle slow metallic breathing glint when card is stationary so foil craftsmanship is visible even on a flat desk
    val breathPhase = if (enabled && ambientBreathEnabled) {
        val infinite = rememberInfiniteTransition(label = "holo_breath")
        val p by infinite.animateFloat(
            initialValue = -0.35f,
            targetValue = 1.35f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 5400, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "holo_breath_phase"
        )
        p
    } else {
        0.5f
    }

    Box(
        modifier = modifier
            .onSizeChanged { cardSize = it }
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val activePointer = event.changes.firstOrNull { it.pressed }
                        if (activePointer != null) {
                            isTouching = true
                            val norm = HolographicTiltMath.normalizeTouchOffset(
                                localX = activePointer.position.x,
                                localY = activePointer.position.y,
                                width = cardSize.width.toFloat(),
                                height = cardSize.height.toFloat()
                            )
                            touchTiltX = norm.x
                            touchTiltY = norm.y
                        } else if (isTouching) {
                            isTouching = false
                            touchTiltX = 0f
                            touchTiltY = 0f
                        }
                    }
                }
            }
            .graphicsLayer {
                if (enabled) {
                    rotationY = smoothX * maxTiltDegrees
                    rotationX = -smoothY * maxTiltDegrees
                    scaleX = touchLift
                    scaleY = touchLift
                    cameraDistance = 14f * density
                }
            }
            .clip(shape)
            .drawWithContent {
                drawContent()

                if (!enabled || foilIntensity <= 0.01f) return@drawWithContent

                val w = size.width
                val h = size.height
                if (w <= 1f || h <= 1f) return@drawWithContent

                val tiltMag = hypot(smoothX, smoothY).coerceIn(0f, 1.25f)
                val activeBoost = (0.28f + tiltMag * 0.72f) * foilIntensity.coerceIn(0f, 1.4f)

                // Dynamic sheen center driven by 3D tilt + gentle resting light drift
                val lightCx = w * (0.5f + smoothX * 0.44f + (breathPhase - 0.5f) * 0.14f)
                val lightCy = h * (0.48f + smoothY * 0.44f + (breathPhase - 0.5f) * 0.10f)

                // 1. Diagonal brushed metallic specular sweep
                val bandHalfW = w * 0.62f
                val bandHalfH = h * 0.48f
                val sheenStart = Offset(lightCx - bandHalfW, lightCy - bandHalfH)
                val sheenEnd = Offset(lightCx + bandHalfW, lightCy + bandHalfH)

                val foilColors = when (style) {
                    HolographicStyle.COLLECTOR_GOLD -> listOf(
                        Color.Transparent,
                        Color(0xFFF4D078).copy(alpha = 0.08f * activeBoost),
                        Color(0xFFFFF7DC).copy(alpha = 0.24f * activeBoost),
                        Color(0xFFD9B36C).copy(alpha = 0.14f * activeBoost),
                        Color.Transparent
                    )

                    HolographicStyle.PRISMATIC_S_TIER -> listOf(
                        Color.Transparent,
                        Color(0xFFFF5C77).copy(alpha = 0.13f * activeBoost),
                        StarGold.copy(alpha = 0.20f * activeBoost),
                        Color(0xFFFFFFFF).copy(alpha = 0.28f * activeBoost),
                        ElectricVioletBright.copy(alpha = 0.20f * activeBoost),
                        Color(0xFF38BDF8).copy(alpha = 0.14f * activeBoost),
                        Color.Transparent
                    )

                    HolographicStyle.EDITORIAL_HERO -> listOf(
                        Color.Transparent,
                        accentColor.copy(alpha = 0.10f * activeBoost),
                        Color.White.copy(alpha = 0.20f * activeBoost),
                        accentColor.copy(alpha = 0.08f * activeBoost),
                        Color.Transparent
                    )
                }

                drawRect(
                    brush = Brush.linearGradient(
                        colors = foilColors,
                        start = sheenStart,
                        end = sheenEnd
                    ),
                    blendMode = BlendMode.Screen
                )

                // 2. Soft specular hotspot glow that tracks the tilt reflection angle
                if (tiltMag > 0.04f || isTouching) {
                    val spotAlpha = ((0.10f + tiltMag * 0.22f) * foilIntensity).coerceAtMost(0.34f)
                    val spotColor = when (style) {
                        HolographicStyle.COLLECTOR_GOLD -> Color(0xFFFFF2C2)
                        HolographicStyle.PRISMATIC_S_TIER -> Color(0xFFE0E7FF)
                        HolographicStyle.EDITORIAL_HERO -> Color.White
                    }
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                spotColor.copy(alpha = spotAlpha),
                                accentColor.copy(alpha = spotAlpha * 0.35f),
                                Color.Transparent
                            ),
                            center = Offset(lightCx, lightCy),
                            radius = size.maxDimension * 0.56f
                        ),
                        radius = size.maxDimension * 0.56f,
                        center = Offset(lightCx, lightCy),
                        blendMode = BlendMode.Screen
                    )
                }

                // 3. Directional Fresnel bevel rim highlight (brightens edge facing virtual light)
                val rimStart = Offset(
                    x = if (smoothX >= 0f) w else 0f,
                    y = if (smoothY >= 0f) h else 0f
                )
                val rimEnd = Offset(w - rimStart.x, h - rimStart.y)
                val rimAccent = when (style) {
                    HolographicStyle.COLLECTOR_GOLD -> Color(0xFFF4D078)
                    HolographicStyle.PRISMATIC_S_TIER -> StarGold
                    HolographicStyle.EDITORIAL_HERO -> accentColor
                }
                val rimAlpha = (0.18f + tiltMag * 0.42f).coerceIn(0.16f, 0.65f) * foilIntensity.coerceIn(0f, 1.2f)
                val crPx = cornerRadius.toPx()
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = rimAlpha),
                            rimAccent.copy(alpha = rimAlpha * 0.65f),
                            Color.Transparent
                        ),
                        start = rimStart,
                        end = rimEnd
                    ),
                    topLeft = Offset(0.75.dp.toPx(), 0.75.dp.toPx()),
                    size = Size(w - 1.5.dp.toPx(), h - 1.5.dp.toPx()),
                    cornerRadius = CornerRadius(crPx, crPx),
                    style = Stroke(width = 1.25.dp.toPx())
                )
            },
        content = content
    )
}

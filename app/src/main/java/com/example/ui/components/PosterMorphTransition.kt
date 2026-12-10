package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.data.MediaItem
import com.example.ui.theme.parseHexColor
import kotlinx.coroutines.delay
import kotlin.math.roundToInt
import kotlin.math.sin

enum class PosterMorphPhase {
    IDLE,
    OPENING_AWAITING_TARGET,
    OPENING_FLYING,
    RETURNING_FLYING
}

/**
 * Pure interpolation geometry for shared-element poster morph flights (unit-tested).
 */
object PosterMorphMath {

    data class MorphFrame(
        val left: Float,
        val top: Float,
        val width: Float,
        val height: Float,
        val cornerRadiusDp: Float,
        val elevationDp: Float,
        val flightScale: Float,
        val tiltDegrees: Float
    )

    fun interpolate(
        source: Rect,
        target: Rect,
        progress: Float,
        sourceCornerDp: Float,
        targetCornerDp: Float
    ): MorphFrame {
        val t = progress.coerceIn(0f, 1.08f)
        val clamped = t.coerceIn(0f, 1f)
        val left = source.left + (target.left - source.left) * t
        val top = source.top + (target.top - source.top) * t
        val width = (source.width + (target.width - source.width) * t).coerceAtLeast(1f)
        val height = (source.height + (target.height - source.height) * t).coerceAtLeast(1f)
        val corner = (sourceCornerDp + (targetCornerDp - sourceCornerDp) * clamped).coerceAtLeast(0f)

        // Subtle mid-flight buoyancy & elevation arc (peaks cleanly at t = 0.5, zero at endpoints)
        val arc = sin(clamped * Math.PI).toFloat().coerceAtLeast(0f)
        val elevation = 8f + arc * 18f
        val flightScale = 1f + arc * 0.032f
        val tiltDeg = arc * 5.5f

        return MorphFrame(
            left = left,
            top = top,
            width = width,
            height = height,
            cornerRadiusDp = corner,
            elevationDp = elevation,
            flightScale = flightScale,
            tiltDegrees = tiltDeg
        )
    }
}

/**
 * App-wide coordinator for spring-physics Shared-Element Poster Morph transitions.
 *
 * Works seamlessly across LazyColumn, HorizontalPager, InfiniteSpotlightCarousel, Profile Favorite 4,
 * and Search results without key collisions:
 * 1. Tapping any tracked poster captures its live root bounds and opens the detail screen.
 * 2. A floating poster overlay lifts smoothly off the shelf into the detail hero poster slot.
 * 3. Pressing Back smoothly flies the detail poster right back into its original shelf slot.
 */
@Stable
class PosterMorphController {
    private val slotBounds = HashMap<String, Rect>()
    private var lastDetailBounds: Rect? = null
    private var lastDetailMediaId: String? = null

    var phase by mutableStateOf(PosterMorphPhase.IDLE)
        private set

    var activeItem by mutableStateOf<MediaItem?>(null)
        private set

    var sourceSlotKey by mutableStateOf<String?>(null)
        private set

    var sourceRect by mutableStateOf<Rect?>(null)
        private set

    var targetRect by mutableStateOf<Rect?>(null)
        private set

    var sourceCornerDp by mutableFloatStateOf(12f)
        private set

    var targetCornerDp by mutableFloatStateOf(14f)
        private set

    var flightGeneration by mutableStateOf(0)
        private set

    fun updateSlotBounds(slotKey: String, rect: Rect) {
        if (rect.width > 2f && rect.height > 2f) {
            slotBounds[slotKey] = rect
            // Keep return destination accurate if the underlying shelf shifted slightly
            if (phase == PosterMorphPhase.RETURNING_FLYING && slotKey == sourceSlotKey) {
                sourceRect = rect
            }
        }
    }

    fun removeSlotBounds(slotKey: String) {
        slotBounds.remove(slotKey)
    }

    /**
     * Stages a forward shared-element poster morph from [slotKey] before switching to MediaDetail.
     */
    fun prepareOpen(
        item: MediaItem,
        slotKey: String,
        sourceCornerRadiusDp: Float = 12f
    ) {
        val rect = slotBounds[slotKey] ?: return
        if (rect.width <= 2f || rect.height <= 2f) return
        activeItem = item
        sourceSlotKey = slotKey
        sourceRect = rect
        targetRect = null
        sourceCornerDp = sourceCornerRadiusDp
        targetCornerDp = 14f
        phase = PosterMorphPhase.OPENING_AWAITING_TARGET
        flightGeneration++
    }

    /**
     * Called continuously by MediaDetailScreen's hero poster as it positions/scrolls.
     */
    fun reportDetailPosterBounds(mediaId: String, rect: Rect) {
        if (rect.width <= 2f || rect.height <= 2f) return
        lastDetailMediaId = mediaId
        lastDetailBounds = rect
        if (phase == PosterMorphPhase.OPENING_AWAITING_TARGET && activeItem?.id == mediaId) {
            targetRect = rect
            phase = PosterMorphPhase.OPENING_FLYING
        }
    }

    /**
     * Launches the reverse spring flight from MediaDetail's hero poster back into its origin slot.
     */
    fun beginReturnFlight(item: MediaItem) {
        val fromDetail = if (lastDetailMediaId == item.id) lastDetailBounds else null
        val liveSource = sourceSlotKey?.let { slotBounds[it] } ?: sourceRect
        if (fromDetail == null || liveSource == null || activeItem?.id != item.id) {
            cancelFlight()
            return
        }
        targetRect = fromDetail
        sourceRect = liveSource
        phase = PosterMorphPhase.RETURNING_FLYING
        flightGeneration++
    }

    fun completeFlight() {
        phase = PosterMorphPhase.IDLE
    }

    fun cancelFlight() {
        phase = PosterMorphPhase.IDLE
        targetRect = null
    }

    fun isSourceSlotHidden(slotKey: String): Boolean {
        return sourceSlotKey == slotKey && (
            phase == PosterMorphPhase.OPENING_AWAITING_TARGET ||
                phase == PosterMorphPhase.OPENING_FLYING ||
                phase == PosterMorphPhase.RETURNING_FLYING
            )
    }

    fun isDetailPosterHidden(mediaId: String): Boolean {
        return activeItem?.id == mediaId && (
            phase == PosterMorphPhase.OPENING_AWAITING_TARGET ||
                phase == PosterMorphPhase.OPENING_FLYING ||
                phase == PosterMorphPhase.RETURNING_FLYING
            )
    }
}

val LocalPosterMorphController = compositionLocalOf { PosterMorphController() }

/**
 * Registers a poster's root bounds with [LocalPosterMorphController] and hides the underlying
 * slot seamlessly during its active shared-element flight so no double poster ever renders.
 */
fun Modifier.trackPosterMorphSource(slotKey: String): Modifier = composed {
    val controller = LocalPosterMorphController.current
    val hidden = controller.isSourceSlotHidden(slotKey)
    this
        .onGloballyPositioned { coords ->
            if (coords.isAttached) {
                controller.updateSlotBounds(slotKey, coords.boundsInRoot())
            }
        }
        .graphicsLayer {
            alpha = if (hidden) 0f else 1f
        }
}

/**
 * Registers MediaDetailScreen's hero poster bounds as the landing/launch pad for poster morphs.
 */
fun Modifier.trackDetailHeroPoster(mediaId: String): Modifier = composed {
    val controller = LocalPosterMorphController.current
    val hidden = controller.isDetailPosterHidden(mediaId)
    this
        .onGloballyPositioned { coords ->
            if (coords.isAttached) {
                controller.reportDetailPosterBounds(mediaId, coords.boundsInRoot())
            }
        }
        .graphicsLayer {
            alpha = if (hidden) 0f else 1f
        }
}

/**
 * Root host that renders the spring-animated floating poster above screen transitions.
 */
@Composable
fun PosterMorphHost(
    controller: PosterMorphController = remember { PosterMorphController() },
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalPosterMorphController provides controller) {
        Box(modifier = Modifier.fillMaxSize()) {
            content()
            PosterMorphOverlay(controller = controller)
        }
    }
}

@Composable
private fun PosterMorphOverlay(controller: PosterMorphController) {
    val phase = controller.phase
    val item = controller.activeItem
    val src = controller.sourceRect
    val dst = controller.targetRect
    val density = LocalDensity.current

    val progress = remember { Animatable(0f) }

    // Safety guard: never allow an awaiting morph to linger if opened from a non-detail route
    LaunchedEffect(phase, controller.flightGeneration) {
        when (phase) {
            PosterMorphPhase.OPENING_AWAITING_TARGET -> {
                progress.snapTo(0f)
                delay(240L)
                if (controller.phase == PosterMorphPhase.OPENING_AWAITING_TARGET) {
                    controller.cancelFlight()
                }
            }

            PosterMorphPhase.OPENING_FLYING -> {
                progress.snapTo(0f)
                progress.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = 0.84f,
                        stiffness = 380f
                    )
                )
                if (controller.phase == PosterMorphPhase.OPENING_FLYING) {
                    controller.completeFlight()
                }
            }

            PosterMorphPhase.RETURNING_FLYING -> {
                progress.snapTo(1f)
                progress.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(
                        dampingRatio = 0.86f,
                        stiffness = 410f
                    )
                )
                if (controller.phase == PosterMorphPhase.RETURNING_FLYING) {
                    controller.completeFlight()
                }
            }

            PosterMorphPhase.IDLE -> Unit
        }
    }

    if (phase == PosterMorphPhase.IDLE || item == null || src == null) return

    val effectiveDst = dst ?: src
    val frame = PosterMorphMath.interpolate(
        source = src,
        target = effectiveDst,
        progress = progress.value,
        sourceCornerDp = controller.sourceCornerDp,
        targetCornerDp = controller.targetCornerDp
    )

    val widthDp = with(density) { frame.width.toDp() }
    val heightDp = with(density) { frame.height.toDp() }
    val shape = RoundedCornerShape(frame.cornerRadiusDp.dp)
    val accent = remember(item.accentHex) { parseHexColor(item.accentHex) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(60f)
    ) {
        Box(
            modifier = Modifier
                .offset { IntOffset(frame.left.roundToInt(), frame.top.roundToInt()) }
                .size(width = widthDp, height = heightDp)
                .graphicsLayer {
                    scaleX = frame.flightScale
                    scaleY = frame.flightScale
                    rotationX = frame.tiltDegrees
                    cameraDistance = 16f * density.density
                }
                .shadow(
                    elevation = frame.elevationDp.dp,
                    shape = shape,
                    ambientColor = accent.copy(alpha = 0.55f),
                    spotColor = Color.Black.copy(alpha = 0.55f)
                )
                .clip(shape)
                .border(
                    width = 1.5.dp,
                    color = accent.copy(alpha = 0.65f),
                    shape = shape
                )
        ) {
            PosterArtwork(
                item = item,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

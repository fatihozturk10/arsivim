package com.example.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerSnapDistance
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.ui.theme.ElectricVioletBright
import com.example.ui.theme.LocalArsivimColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.math.absoluteValue

private const val INFINITE_LOOP_COUNT = 10_000

/**
 * Infinite looping horizontal carousel that snaps cleanly to the center card,
 * scales the centered card slightly larger (1.07x vs 0.88x neighbors),
 * and radiates a soft luminous halo & bright rim glow around the centered card.
 *
 * When [autoGlide] is enabled, the strip glides smoothly like a cinema poster board
 * whenever untouched, pausing immediately on finger press or drag and resuming gently
 * after release.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun <T> InfiniteSpotlightCarousel(
    items: List<T>,
    cardWidth: Dp,
    glowColorFor: (T) -> Color,
    modifier: Modifier = Modifier,
    pageSpacing: Dp = 14.dp,
    cornerRadius: Dp = 16.dp,
    autoGlide: Boolean = false,
    autoGlideSpeedDpPerSec: Float = 26f,
    itemContent: @Composable (item: T, focus: Float, cardModifier: Modifier) -> Unit
) {
    if (items.isEmpty()) return

    val ext = LocalArsivimColors.current
    val density = LocalDensity.current
    val count = items.size
    val loopEnabled = count > 1
    val totalPages = if (loopEnabled) INFINITE_LOOP_COUNT else 1
    val startPage = if (loopEnabled) {
        val mid = INFINITE_LOOP_COUNT / 2
        mid - (mid % count)
    } else {
        0
    }

    // Re-key pager state safely when filter/items list changes
    key(count, items.firstOrNull().hashCode()) {
        val pagerState = rememberPagerState(
            initialPage = startPage,
            pageCount = { totalPages }
        )

        val isDragged by pagerState.interactionSource.collectIsDraggedAsState()
        var isTouched by remember { mutableStateOf(false) }
        var hasInteractedOnce by remember { mutableStateOf(false) }

        if (autoGlide && loopEnabled) {
            val speedPxPerSec = with(density) { autoGlideSpeedDpPerSec.dp.toPx() }
            LaunchedEffect(isDragged, isTouched, speedPxPerSec) {
                if (isDragged || isTouched) {
                    hasInteractedOnce = true
                    return@LaunchedEffect
                }
                delay(if (hasInteractedOnce) 1600L else 420L)
                var lastFrameNanos = withFrameNanos { it }
                while (isActive) {
                    val now = withFrameNanos { it }
                    val dtSec = ((now - lastFrameNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    lastFrameNanos = now
                    if (dtSec > 0f && !pagerState.isScrollInProgress) {
                        runCatching {
                            pagerState.scrollBy(speedPxPerSec * dtSec)
                        }
                    } else if (dtSec > 0f) {
                        // Continue gliding smoothly during our own programmatic scroll
                        runCatching {
                            pagerState.scrollBy(speedPxPerSec * dtSec)
                        }
                    }
                }
            }
        }

        BoxWithConstraints(
            modifier = modifier
                .fillMaxWidth()
                .pointerInput(autoGlide) {
                    if (!autoGlide) return@pointerInput
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            val anyPressed = event.changes.any { it.pressed }
                            if (isTouched != anyPressed) {
                                isTouched = anyPressed
                            }
                        }
                    }
                }
        ) {
            val horizontalPad = ((maxWidth - cardWidth) / 2f).coerceAtLeast(20.dp)
            val flingBehavior = PagerDefaults.flingBehavior(
                state = pagerState,
                pagerSnapDistance = PagerSnapDistance.atMost(3)
            )

            HorizontalPager(
                state = pagerState,
                pageSize = PageSize.Fixed(cardWidth),
                contentPadding = PaddingValues(horizontal = horizontalPad),
                pageSpacing = pageSpacing,
                beyondViewportPageCount = 2,
                flingBehavior = flingBehavior,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) { page ->
                val actualIndex = if (loopEnabled) page % count else 0
                val item = items[actualIndex]
                val rawOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                val dist = rawOffset.absoluteValue.coerceIn(0f, 1.35f)
                val focus = (1f - dist).coerceIn(0f, 1f)

                // Center card grows gracefully to 1.07x while side cards rest at 0.88x
                val cardScale = 0.88f + (focus * 0.19f)
                val cardAlpha = 0.72f + (focus * 0.28f)
                val glowColor = glowColorFor(item)
                val shape = RoundedCornerShape(cornerRadius)

                Box(
                    modifier = Modifier
                        .width(cardWidth)
                        .padding(vertical = 14.dp)
                        .zIndex(focus)
                        .drawBehind {
                            if (focus > 0.06f) {
                                // Soft multi-layered ambient radial aura behind centered card
                                val outerRadius = size.maxDimension * (0.62f + focus * 0.14f)
                                val auraAlpha = (if (ext.isDark) 0.34f else 0.22f) * focus
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            glowColor.copy(alpha = auraAlpha),
                                            ElectricVioletBright.copy(alpha = auraAlpha * 0.48f),
                                            Color.Transparent
                                        ),
                                        center = Offset(size.width / 2f, size.height * 0.44f),
                                        radius = outerRadius
                                    ),
                                    radius = outerRadius,
                                    center = Offset(size.width / 2f, size.height * 0.44f)
                                )
                            }
                        }
                        .graphicsLayer {
                            scaleX = cardScale
                            scaleY = cardScale
                            alpha = cardAlpha
                        },
                    contentAlignment = Alignment.Center
                ) {
                    val glowRimModifier = if (focus > 0.12f) {
                        Modifier
                            .border(
                                width = (1.3f + focus * 0.9f).dp,
                                brush = Brush.linearGradient(
                                    listOf(
                                        Color.White.copy(alpha = 0.65f * focus),
                                        glowColor.copy(alpha = 0.90f * focus),
                                        ElectricVioletBright.copy(alpha = 0.80f * focus)
                                    )
                                ),
                                shape = shape
                            )
                    } else {
                        Modifier
                    }

                    Box(modifier = Modifier.fillMaxWidth()) {
                        itemContent(
                            item,
                            focus,
                            Modifier
                                .fillMaxWidth()
                                .then(glowRimModifier)
                        )
                        // Subtle top-left specular gleam that brightens as the card centers
                        if (focus > 0.25f) {
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .drawBehind {
                                        val sheenAlpha = ((focus - 0.25f) / 0.75f) * (if (ext.isDark) 0.18f else 0.14f)
                                        drawRoundRect(
                                            brush = Brush.linearGradient(
                                                colors = listOf(
                                                    Color.White.copy(alpha = sheenAlpha),
                                                    Color.Transparent,
                                                    glowColor.copy(alpha = sheenAlpha * 0.55f)
                                                ),
                                                start = Offset(0f, 0f),
                                                end = Offset(size.width, size.height)
                                            ),
                                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(
                                                cornerRadius.toPx(),
                                                cornerRadius.toPx()
                                            )
                                        )
                                    }
                            )
                        }
                    }
                }
            }
        }
    }
}

package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.data.MediaItem
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.LocalArsivimColors
import com.example.ui.theme.parseHexColor
import kotlin.math.abs

@Composable
fun PosterArtwork(
    item: MediaItem,
    modifier: Modifier = Modifier,
    contentDescription: String? = item.title
) {
    val accent = parseHexColor(item.accentHex)
    val secondary = parseHexColor(item.secondaryHex, DarkSurfaceElevated)

    Box(modifier = modifier.background(secondary)) {
        when {
            !item.posterUrl.isNullOrBlank() -> {
                SubcomposeAsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(item.posterUrl)
                        .crossfade(320)
                        .build(),
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    loading = { ShimmerPosterSkeleton() },
                    error = {
                        PosterFallbackLayer(
                            item = item,
                            contentDescription = contentDescription,
                            accent = accent,
                            secondary = secondary
                        )
                    }
                )
            }
            !item.fallbackPosterUrl.isNullOrBlank() -> {
                PosterFallbackLayer(
                    item = item,
                    contentDescription = contentDescription,
                    accent = accent,
                    secondary = secondary
                )
            }
            item.posterDrawableRes != null -> {
                Image(
                    painter = painterResource(id = item.posterDrawableRes),
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            else -> {
                CinematicProceduralPoster(item = item, accent = accent, secondary = secondary)
            }
        }
    }
}

@Composable
private fun PosterFallbackLayer(
    item: MediaItem,
    contentDescription: String?,
    accent: Color,
    secondary: Color
) {
    val fallbackUrl = item.fallbackPosterUrl
    if (!fallbackUrl.isNullOrBlank()) {
        SubcomposeAsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(fallbackUrl)
                .crossfade(240)
                .build(),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
            loading = { ShimmerPosterSkeleton() },
            error = {
                if (item.posterDrawableRes != null) {
                    Image(
                        painter = painterResource(id = item.posterDrawableRes),
                        contentDescription = contentDescription,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    CinematicProceduralPoster(item = item, accent = accent, secondary = secondary)
                }
            }
        )
    } else if (item.posterDrawableRes != null) {
        Image(
            painter = painterResource(id = item.posterDrawableRes),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    } else {
        CinematicProceduralPoster(item = item, accent = accent, secondary = secondary)
    }
}

@Composable
fun ShimmerPosterSkeleton(modifier: Modifier = Modifier) {
    val isDark = LocalArsivimColors.current.isDark
    val baseColor = if (isDark) Color(0xFF151520) else Color(0xFFE4E4F0)
    val highlightColor = if (isDark) Color(0xFF25253B) else Color(0xFFF3F3FA)
    val transition = rememberInfiniteTransition(label = "poster_shimmer")
    val shift by transition.animateFloat(
        initialValue = -300f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_x"
    )
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(baseColor, highlightColor, baseColor),
                    start = Offset(shift, 0f),
                    end = Offset(shift + 320f, 480f)
                )
            )
    )
}

@Composable
private fun CinematicProceduralPoster(
    item: MediaItem,
    accent: Color,
    secondary: Color
) {
    val seed = abs(item.id.hashCode())
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Deep cinematic backdrop gradient
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    secondary,
                    Color(0xFF0E0E17),
                    Color(0xFF09090E)
                )
            )
        )

        // Luminous atmospheric keylight orb
        val orbX = w * (0.28f + (seed % 5) * 0.11f)
        val orbY = h * (0.26f + (seed % 3) * 0.08f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    accent.copy(alpha = 0.72f),
                    accent.copy(alpha = 0.24f),
                    Color.Transparent
                ),
                center = Offset(orbX, orbY),
                radius = w * 0.85f
            ),
            radius = w * 0.85f,
            center = Offset(orbX, orbY)
        )

        // Secondary rim light glow at bottom-right
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    accent.copy(alpha = 0.35f),
                    Color.Transparent
                ),
                center = Offset(w * 0.85f, h * 0.72f),
                radius = w * 0.6f
            ),
            radius = w * 0.6f,
            center = Offset(w * 0.85f, h * 0.72f)
        )

        // Editorial geometric cinema framing rings / architectural horizon lines
        val ringRadius = w * (0.26f + (seed % 4) * 0.04f)
        drawCircle(
            color = Color.White.copy(alpha = 0.14f),
            radius = ringRadius,
            center = Offset(w * 0.5f, h * 0.38f),
            style = Stroke(width = 2.2f)
        )
        drawCircle(
            color = accent.copy(alpha = 0.45f),
            radius = ringRadius * 0.62f,
            center = Offset(w * 0.5f, h * 0.38f),
            style = Stroke(width = 1.6f)
        )

        // Diagonal light beam
        drawLine(
            brush = Brush.linearGradient(
                colors = listOf(Color.Transparent, accent.copy(alpha = 0.35f), Color.Transparent),
                start = Offset(0f, h * 0.62f),
                end = Offset(w, h * 0.24f)
            ),
            start = Offset(0f, h * 0.62f),
            end = Offset(w, h * 0.24f),
            strokeWidth = 3f
        )

        // Subtle film grain horizon silhouette
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, Color(0xCC0B0B10)),
                startY = h * 0.52f,
                endY = h
            )
        )
    }
}

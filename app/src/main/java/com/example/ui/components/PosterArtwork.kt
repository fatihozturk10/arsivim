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
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.data.ExternalMediaClient
import com.example.data.MediaItem
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.LocalArsivimColors
import com.example.ui.theme.parseHexColor
import kotlin.math.abs

@Composable
fun PosterArtwork(
    item: MediaItem,
    modifier: Modifier = Modifier,
    contentDescription: String? = item.title,
    contentScale: ContentScale = ContentScale.Crop,
    backgroundColor: Color? = null
) {
    val accent = parseHexColor(item.accentHex)
    val secondary = parseHexColor(item.secondaryHex, DarkSurfaceElevated)
    val resolvedBg = backgroundColor ?: secondary

    Box(modifier = modifier.background(resolvedBg)) {
        when {
            !item.posterUrl.isNullOrBlank() -> {
                SubcomposeAsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(item.posterUrl)
                        .addHeader("User-Agent", ExternalMediaClient.USER_AGENT)
                        .crossfade(320)
                        .build(),
                    contentDescription = contentDescription,
                    contentScale = contentScale,
                    modifier = Modifier.fillMaxSize(),
                    loading = { ShimmerPosterSkeleton() },
                    error = {
                        PosterFallbackLayer(
                            item = item,
                            contentDescription = contentDescription,
                            accent = accent,
                            secondary = secondary,
                            contentScale = contentScale
                        )
                    }
                )
            }
            !item.fallbackPosterUrl.isNullOrBlank() -> {
                PosterFallbackLayer(
                    item = item,
                    contentDescription = contentDescription,
                    accent = accent,
                    secondary = secondary,
                    contentScale = contentScale
                )
            }
            item.posterDrawableRes != null -> {
                Image(
                    painter = painterResource(id = item.posterDrawableRes),
                    contentDescription = contentDescription,
                    contentScale = contentScale,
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
    secondary: Color,
    contentScale: ContentScale = ContentScale.Crop
) {
    val steamAppId = com.example.data.MediaLinksResolver.extractSteamAppId(item)
    val effectiveFallback = item.fallbackPosterUrl?.takeIf { it.isNotBlank() }
        ?: steamAppId?.let { "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/$it/header.jpg" }
    val secondarySteamCdn = steamAppId?.let {
        "https://cdn.akamai.steamstatic.com/steam/apps/$it/header.jpg"
    }

    if (!effectiveFallback.isNullOrBlank()) {
        SubcomposeAsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(effectiveFallback)
                .addHeader("User-Agent", ExternalMediaClient.USER_AGENT)
                .crossfade(240)
                .build(),
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = Modifier.fillMaxSize(),
            loading = { ShimmerPosterSkeleton() },
            error = {
                if (!secondarySteamCdn.isNullOrBlank() && secondarySteamCdn != effectiveFallback) {
                    SubcomposeAsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(secondarySteamCdn)
                            .addHeader("User-Agent", ExternalMediaClient.USER_AGENT)
                            .crossfade(200)
                            .build(),
                        contentDescription = contentDescription,
                        contentScale = contentScale,
                        modifier = Modifier.fillMaxSize(),
                        loading = { ShimmerPosterSkeleton() },
                        error = {
                            CinematicProceduralPoster(item = item, accent = accent, secondary = secondary)
                        }
                    )
                } else if (item.posterDrawableRes != null) {
                    Image(
                        painter = painterResource(id = item.posterDrawableRes),
                        contentDescription = contentDescription,
                        contentScale = contentScale,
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
            contentScale = contentScale,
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
    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Deep editorial backdrop gradient unique to each title's palette
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        secondary,
                        Color(0xFF10101A),
                        Color(0xFF08080E)
                    )
                )
            )

            // Atmospheric keylight
            val orbX = w * (0.24f + (seed % 5) * 0.13f)
            val orbY = h * (0.22f + (seed % 3) * 0.09f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.62f),
                        accent.copy(alpha = 0.18f),
                        Color.Transparent
                    ),
                    center = Offset(orbX, orbY),
                    radius = w * 0.85f
                ),
                radius = w * 0.85f,
                center = Offset(orbX, orbY)
            )

            // Subtle architectural frame & geometric accent rings
            val ringRadius = w * (0.24f + (seed % 4) * 0.04f)
            drawCircle(
                color = Color.White.copy(alpha = 0.12f),
                radius = ringRadius,
                center = Offset(w * 0.5f, h * 0.34f),
                style = Stroke(width = 1.8f)
            )
            drawCircle(
                color = accent.copy(alpha = 0.42f),
                radius = ringRadius * 0.62f,
                center = Offset(w * 0.5f, h * 0.34f),
                style = Stroke(width = 1.4f)
            )

            drawLine(
                brush = Brush.linearGradient(
                    colors = listOf(Color.Transparent, accent.copy(alpha = 0.35f), Color.Transparent),
                    start = Offset(0f, h * 0.58f),
                    end = Offset(w, h * 0.22f)
                ),
                start = Offset(0f, h * 0.58f),
                end = Offset(w, h * 0.22f),
                strokeWidth = 2.4f
            )

            // Bottom contrast scrim for typographic plate
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, Color(0xD809090F)),
                    startY = h * 0.44f,
                    endY = h
                )
            )
        }

        // Crisp typographic print-poster fallback so offline / pending items never look blank
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp)
                .border(
                    width = 0.8.dp,
                    color = accent.copy(alpha = 0.32f),
                    shape = RoundedCornerShape(10.dp)
                )
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = listOfNotNull(
                    item.year.takeIf { it > 0 }?.toString(),
                    item.genres.firstOrNull()?.uppercase()
                ).joinToString(" • "),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                ),
                color = accent.copy(alpha = 0.92f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = 16.sp
                    ),
                    color = Color.White,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                if (item.creatorOrStudio.isNotBlank()) {
                    Spacer(Modifier.height(1.dp))
                    Text(
                        text = item.creatorOrStudio,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = Color(0xFFBDC0D6),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

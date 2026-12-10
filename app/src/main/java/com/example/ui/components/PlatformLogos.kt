package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MediaPlatform

/**
 * Crisp, custom-drawn Compose Canvas vector logos for official game stores and streaming platforms
 * (Steam, Epic Games, PlayStation, Xbox, Netflix, Apple TV+, Max, Disney+, Prime Video,
 * Crunchyroll, Google TV, JustWatch, IMDb, YouTube, Rockstar, and Official sites).
 */
@Composable
fun PlatformBrandLogo(
    platform: MediaPlatform,
    size: Dp = 36.dp,
    modifier: Modifier = Modifier
) {
    val corner = (size.value * 0.26f).dp
    val shape = RoundedCornerShape(corner)

    when (platform) {
        MediaPlatform.STEAM -> SteamLogo(size = size, shape = shape, modifier = modifier)
        MediaPlatform.EPIC_GAMES -> EpicGamesLogo(size = size, shape = shape, modifier = modifier)
        MediaPlatform.PLAYSTATION -> PlayStationLogo(size = size, shape = shape, modifier = modifier)
        MediaPlatform.XBOX -> XboxLogo(size = size, shape = shape, modifier = modifier)
        MediaPlatform.NETFLIX -> NetflixLogo(size = size, shape = shape, modifier = modifier)
        MediaPlatform.APPLE_TV -> AppleTvLogo(size = size, shape = shape, modifier = modifier)
        MediaPlatform.MAX -> MaxLogo(size = size, shape = shape, modifier = modifier)
        MediaPlatform.DISNEY_PLUS -> DisneyPlusLogo(size = size, shape = shape, modifier = modifier)
        MediaPlatform.PRIME_VIDEO -> PrimeVideoLogo(size = size, shape = shape, modifier = modifier)
        MediaPlatform.CRUNCHYROLL -> CrunchyrollLogo(size = size, shape = shape, modifier = modifier)
        MediaPlatform.GOOGLE_TV -> GoogleTvLogo(size = size, shape = shape, modifier = modifier)
        MediaPlatform.JUSTWATCH -> JustWatchLogo(size = size, shape = shape, modifier = modifier)
        MediaPlatform.IMDB -> ImdbLogo(size = size, shape = shape, modifier = modifier)
        MediaPlatform.YOUTUBE -> YouTubeLogo(size = size, shape = shape, modifier = modifier)
        MediaPlatform.ROCKSTAR -> RockstarLogo(size = size, shape = shape, modifier = modifier)
        MediaPlatform.OFFICIAL -> OfficialSiteLogo(size = size, shape = shape, modifier = modifier)
    }
}

@Composable
private fun SteamLogo(size: Dp, shape: RoundedCornerShape, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF10203A), Color(0xFF174575), Color(0xFF1B98E0))
                )
            )
            .border(0.8.dp, Color(0xFF66C0F4).copy(alpha = 0.45f), shape)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height

            // Iconic Steam mechanical piston / crankshaft arm
            val upperCenter = Offset(w * 0.63f, h * 0.37f)
            val lowerCenter = Offset(w * 0.38f, h * 0.67f)
            val leftNotch = Offset(w * 0.08f, h * 0.56f)

            // Tapered connecting arm between upper wheel and lower pivot
            val arm = Path().apply {
                moveTo(upperCenter.x - w * 0.13f, upperCenter.y - h * 0.09f)
                lineTo(upperCenter.x + w * 0.11f, upperCenter.y + h * 0.11f)
                lineTo(lowerCenter.x + w * 0.09f, lowerCenter.y + h * 0.09f)
                lineTo(lowerCenter.x - w * 0.09f, lowerCenter.y - h * 0.07f)
                close()
            }
            drawPath(arm, color = Color.White)

            // Left lever rod entering from bottom-left edge into lower pivot
            drawLine(
                color = Color.White,
                start = leftNotch,
                end = lowerCenter,
                strokeWidth = w * 0.145f,
                cap = StrokeCap.Round
            )

            // Upper-right concentric piston wheel
            drawCircle(color = Color.White, radius = w * 0.21f, center = upperCenter)
            drawCircle(color = Color(0xFF143A64), radius = w * 0.13f, center = upperCenter)
            drawCircle(color = Color.White, radius = w * 0.078f, center = upperCenter)

            // Lower-left concentric pivot joint
            drawCircle(color = Color.White, radius = w * 0.155f, center = lowerCenter)
            drawCircle(color = Color(0xFF17558B), radius = w * 0.095f, center = lowerCenter)
            drawCircle(color = Color.White, radius = w * 0.052f, center = lowerCenter)
        }
    }
}

@Composable
private fun EpicGamesLogo(size: Dp, shape: RoundedCornerShape, modifier: Modifier = Modifier) {
    val labelSize = (size.value * 0.22f).sp
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(Color(0xFF1A1B20))
            .border(0.9.dp, Color.White.copy(alpha = 0.24f), shape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            // Iconic Epic Games shield outline
            val shield = Path().apply {
                moveTo(w * 0.18f, h * 0.14f)
                lineTo(w * 0.82f, h * 0.14f)
                lineTo(w * 0.82f, h * 0.72f)
                lineTo(w * 0.50f, h * 0.88f)
                lineTo(w * 0.18f, h * 0.72f)
                close()
            }
            drawPath(
                path = shield,
                color = Color(0xFF282A33)
            )
            drawPath(
                path = shield,
                color = Color.White.copy(alpha = 0.92f),
                style = Stroke(width = w * 0.052f, join = StrokeJoin.Miter)
            )
            // Bottom geometric accent bar inside shield
            drawLine(
                color = Color.White.copy(alpha = 0.85f),
                start = Offset(w * 0.34f, h * 0.68f),
                end = Offset(w * 0.66f, h * 0.68f),
                strokeWidth = w * 0.045f,
                cap = StrokeCap.Round
            )
        }
        Text(
            text = "EPIC",
            color = Color.White,
            fontSize = labelSize,
            fontWeight = FontWeight.Black,
            letterSpacing = 0.2.sp,
            maxLines = 1
        )
    }
}

@Composable
private fun PlayStationLogo(size: Dp, shape: RoundedCornerShape, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(
                Brush.linearGradient(listOf(Color(0xFF003791), Color(0xFF0070D1)))
            )
            .border(0.8.dp, Color(0xFF60A5FA).copy(alpha = 0.45f), shape)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val stroke = Stroke(width = w * 0.062f, cap = StrokeCap.Round, join = StrokeJoin.Round)

            // Iconic PlayStation 4 controller symbols in crisp 2x2 balanced layout
            // Top-left: Triangle
            val tri = Path().apply {
                moveTo(w * 0.30f, h * 0.19f)
                lineTo(w * 0.42f, h * 0.40f)
                lineTo(w * 0.18f, h * 0.40f)
                close()
            }
            drawPath(tri, color = Color.White, style = stroke)

            // Top-right: Circle
            drawCircle(
                color = Color.White,
                radius = w * 0.115f,
                center = Offset(w * 0.70f, h * 0.30f),
                style = stroke
            )

            // Bottom-left: Cross (X)
            drawLine(Color.White, Offset(w * 0.20f, h * 0.60f), Offset(w * 0.40f, h * 0.80f), strokeWidth = w * 0.062f, cap = StrokeCap.Round)
            drawLine(Color.White, Offset(w * 0.40f, h * 0.60f), Offset(w * 0.20f, h * 0.80f), strokeWidth = w * 0.062f, cap = StrokeCap.Round)

            // Bottom-right: Square
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(w * 0.59f, h * 0.59f),
                size = Size(w * 0.22f, h * 0.22f),
                cornerRadius = CornerRadius(w * 0.02f, w * 0.02f),
                style = stroke
            )
        }
    }
}

@Composable
private fun XboxLogo(size: Dp, shape: RoundedCornerShape, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(
                Brush.radialGradient(listOf(Color(0xFF1F9D1F), Color(0xFF107C10), Color(0xFF0A520A)))
            )
            .border(0.8.dp, Color(0xFF4ADE80).copy(alpha = 0.4f), shape)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w * 0.5f
            val cy = h * 0.5f
            val r = w * 0.36f

            // Inner sphere outline
            drawCircle(
                color = Color.White.copy(alpha = 0.92f),
                radius = r,
                center = Offset(cx, cy),
                style = Stroke(width = w * 0.055f)
            )

            // Sweeping Xbox curved "X" ribbons
            val arc1 = Path().apply {
                moveTo(w * 0.24f, h * 0.27f)
                quadraticTo(w * 0.50f, h * 0.44f, w * 0.74f, h * 0.74f)
            }
            val arc2 = Path().apply {
                moveTo(w * 0.76f, h * 0.27f)
                quadraticTo(w * 0.50f, h * 0.44f, w * 0.26f, h * 0.74f)
            }
            drawPath(arc1, color = Color.White, style = Stroke(width = w * 0.092f, cap = StrokeCap.Round))
            drawPath(arc2, color = Color.White, style = Stroke(width = w * 0.092f, cap = StrokeCap.Round))
        }
    }
}

@Composable
private fun NetflixLogo(size: Dp, shape: RoundedCornerShape, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(Color(0xFF0B0B0F))
            .border(0.8.dp, Color(0xFFE50914).copy(alpha = 0.55f), shape)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height

            // Left vertical bar (darker crimson under-fold)
            drawRect(
                color = Color(0xFFB20710),
                topLeft = Offset(w * 0.26f, h * 0.16f),
                size = Size(w * 0.16f, h * 0.68f)
            )
            // Right vertical bar
            drawRect(
                color = Color(0xFFB20710),
                topLeft = Offset(w * 0.58f, h * 0.16f),
                size = Size(w * 0.16f, h * 0.68f)
            )
            // Bright front diagonal Netflix ribbon
            val ribbon = Path().apply {
                moveTo(w * 0.26f, h * 0.16f)
                lineTo(w * 0.42f, h * 0.16f)
                lineTo(w * 0.74f, h * 0.84f)
                lineTo(w * 0.58f, h * 0.84f)
                close()
            }
            drawPath(ribbon, color = Color(0xFFE50914))
        }
    }
}

@Composable
private fun AppleTvLogo(size: Dp, shape: RoundedCornerShape, modifier: Modifier = Modifier) {
    val labelSize = (size.value * 0.34f).sp
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(
                Brush.verticalGradient(listOf(Color(0xFF2A2B32), Color(0xFF13141A)))
            )
            .border(0.8.dp, Color.White.copy(alpha = 0.28f), shape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "tv+",
            color = Color.White,
            fontSize = labelSize,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.6).sp,
            maxLines = 1
        )
    }
}

@Composable
private fun MaxLogo(size: Dp, shape: RoundedCornerShape, modifier: Modifier = Modifier) {
    val labelSize = (size.value * 0.29f).sp
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(
                Brush.linearGradient(listOf(Color(0xFF002BE7), Color(0xFF6B21A8)))
            )
            .border(0.8.dp, Color(0xFFA78BFA).copy(alpha = 0.45f), shape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "max",
            color = Color.White,
            fontSize = labelSize,
            fontWeight = FontWeight.Black,
            letterSpacing = (-0.4).sp,
            maxLines = 1
        )
    }
}

@Composable
private fun DisneyPlusLogo(size: Dp, shape: RoundedCornerShape, modifier: Modifier = Modifier) {
    val labelSize = (size.value * 0.36f).sp
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(
                Brush.linearGradient(listOf(Color(0xFF06163A), Color(0xFF0B467F), Color(0xFF14B8A6)))
            )
            .border(0.8.dp, Color(0xFF38BDF8).copy(alpha = 0.45f), shape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            drawArc(
                color = Color(0xFF67E8F9),
                startAngle = 205f,
                sweepAngle = 125f,
                useCenter = false,
                topLeft = Offset(w * 0.12f, h * 0.14f),
                size = Size(w * 0.76f, h * 0.56f),
                style = Stroke(width = w * 0.055f, cap = StrokeCap.Round)
            )
        }
        Text(
            text = "D+",
            color = Color.White,
            fontSize = labelSize,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1
        )
    }
}

@Composable
private fun PrimeVideoLogo(size: Dp, shape: RoundedCornerShape, modifier: Modifier = Modifier) {
    val labelSize = (size.value * 0.24f).sp
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(
                Brush.linearGradient(listOf(Color(0xFF005B8F), Color(0xFF00A8E1)))
            )
            .border(0.8.dp, Color(0xFF7DD3FC).copy(alpha = 0.45f), shape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            // Prime smile curve under text
            val smile = Path().apply {
                moveTo(w * 0.20f, h * 0.68f)
                quadraticTo(w * 0.50f, h * 0.85f, w * 0.80f, h * 0.66f)
            }
            drawPath(smile, color = Color.White, style = Stroke(width = w * 0.06f, cap = StrokeCap.Round))
            // Arrow tip at right end of smile
            drawLine(Color.White, Offset(w * 0.72f, h * 0.62f), Offset(w * 0.81f, h * 0.66f), strokeWidth = w * 0.055f, cap = StrokeCap.Round)
            drawLine(Color.White, Offset(w * 0.77f, h * 0.76f), Offset(w * 0.81f, h * 0.66f), strokeWidth = w * 0.055f, cap = StrokeCap.Round)
        }
        Text(
            text = "prime",
            color = Color.White,
            fontSize = labelSize,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.4).sp,
            maxLines = 1
        )
    }
}

@Composable
private fun CrunchyrollLogo(size: Dp, shape: RoundedCornerShape, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(Color(0xFFF47521))
            .border(0.8.dp, Color(0xFFFDBA74).copy(alpha = 0.5f), shape)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            // Iconic Crunchyroll offset white crescent + pupil
            drawCircle(
                color = Color.White,
                radius = w * 0.30f,
                center = Offset(w * 0.48f, h * 0.50f)
            )
            drawCircle(
                color = Color(0xFFF47521),
                radius = w * 0.21f,
                center = Offset(w * 0.55f, h * 0.49f)
            )
            drawCircle(
                color = Color.White,
                radius = w * 0.085f,
                center = Offset(w * 0.60f, h * 0.44f)
            )
        }
    }
}

@Composable
private fun GoogleTvLogo(size: Dp, shape: RoundedCornerShape, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(Color(0xFF171923))
            .border(0.8.dp, Color.White.copy(alpha = 0.20f), shape)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            // Google Play / Google TV 4-color play prism
            val green = Path().apply {
                moveTo(w * 0.28f, h * 0.20f)
                lineTo(w * 0.64f, h * 0.41f)
                lineTo(w * 0.52f, h * 0.50f)
                close()
            }
            val blue = Path().apply {
                moveTo(w * 0.28f, h * 0.20f)
                lineTo(w * 0.52f, h * 0.50f)
                lineTo(w * 0.28f, h * 0.80f)
                close()
            }
            val red = Path().apply {
                moveTo(w * 0.28f, h * 0.80f)
                lineTo(w * 0.52f, h * 0.50f)
                lineTo(w * 0.64f, h * 0.59f)
                close()
            }
            val yellow = Path().apply {
                moveTo(w * 0.52f, h * 0.50f)
                lineTo(w * 0.64f, h * 0.41f)
                lineTo(w * 0.78f, h * 0.50f)
                lineTo(w * 0.64f, h * 0.59f)
                close()
            }
            drawPath(blue, Color(0xFF4285F4))
            drawPath(green, Color(0xFF34A853))
            drawPath(red, Color(0xFFEA4335))
            drawPath(yellow, Color(0xFFFBBC05))
        }
    }
}

@Composable
private fun JustWatchLogo(size: Dp, shape: RoundedCornerShape, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(Color(0xFF10161D))
            .border(0.8.dp, Color(0xFFFACC15).copy(alpha = 0.5f), shape)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val gold = Color(0xFFFACC15)
            // Iconic JustWatch stacked double play chevrons
            val c1 = Path().apply {
                moveTo(w * 0.24f, h * 0.22f)
                lineTo(w * 0.52f, h * 0.50f)
                lineTo(w * 0.24f, h * 0.78f)
            }
            val c2 = Path().apply {
                moveTo(w * 0.50f, h * 0.22f)
                lineTo(w * 0.78f, h * 0.50f)
                lineTo(w * 0.50f, h * 0.78f)
            }
            drawPath(c1, color = gold, style = Stroke(width = w * 0.11f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawPath(c2, color = gold.copy(alpha = 0.85f), style = Stroke(width = w * 0.11f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}

@Composable
private fun ImdbLogo(size: Dp, shape: RoundedCornerShape, modifier: Modifier = Modifier) {
    val labelSize = (size.value * 0.27f).sp
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(Color(0xFFF5C518)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "IMDb",
            color = Color(0xFF111111),
            fontSize = labelSize,
            fontWeight = FontWeight.Black,
            letterSpacing = (-0.5).sp,
            maxLines = 1
        )
    }
}

@Composable
private fun YouTubeLogo(size: Dp, shape: RoundedCornerShape, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(Color(0xFFFF0000))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val play = Path().apply {
                moveTo(w * 0.38f, h * 0.28f)
                lineTo(w * 0.72f, h * 0.50f)
                lineTo(w * 0.38f, h * 0.72f)
                close()
            }
            drawPath(play, color = Color.White)
        }
    }
}

@Composable
private fun RockstarLogo(size: Dp, shape: RoundedCornerShape, modifier: Modifier = Modifier) {
    val labelSize = (size.value * 0.34f).sp
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(Color(0xFFF59E0B))
            .border(1.dp, Color(0xFF111111), shape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "R★",
            color = Color(0xFF111111),
            fontSize = labelSize,
            fontWeight = FontWeight.Black,
            letterSpacing = (-0.6).sp,
            maxLines = 1
        )
    }
}

@Composable
private fun OfficialSiteLogo(size: Dp, shape: RoundedCornerShape, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(
                Brush.linearGradient(listOf(Color(0xFF4C1D95), Color(0xFF7C5CFF)))
            )
            .border(0.8.dp, Color(0xFFC4B5FD).copy(alpha = 0.45f), shape)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val stroke = Stroke(width = w * 0.055f)
            val r = w * 0.28f
            val c = Offset(w * 0.5f, h * 0.5f)
            drawCircle(Color.White, radius = r, center = c, style = stroke)
            drawOval(
                color = Color.White.copy(alpha = 0.85f),
                topLeft = Offset(c.x - r * 0.5f, c.y - r),
                size = Size(r, r * 2f),
                style = stroke
            )
            drawLine(Color.White, Offset(c.x - r, c.y), Offset(c.x + r, c.y), strokeWidth = w * 0.05f)
        }
    }
}

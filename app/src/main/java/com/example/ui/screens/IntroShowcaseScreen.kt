package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.data.CatalogData
import com.example.data.MediaItem
import com.example.data.MediaType
import com.example.ui.components.PosterArtwork
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.appStrings
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ElectricVioletBright
import com.example.ui.theme.StarGold
import com.example.ui.theme.StatusCompleted
import com.example.ui.theme.StatusWishlist
import com.example.ui.theme.TierAColor
import com.example.ui.theme.TierBColor
import com.example.ui.theme.TierSColor
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

private data class IntroSlideMeta(
    val eyebrow: String,
    val title: String,
    val description: String,
    val primaryGlow: Color,
    val secondaryGlow: Color,
    val accent: Color
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun IntroShowcaseScreen(
    currentLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onFinish: () -> Unit,
    isReplay: Boolean = false,
    catalog: List<MediaItem> = CatalogData.allItems
) {
    val s = appStrings()
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(pageCount = { 4 })

    BackHandler(enabled = pagerState.currentPage > 0 || isReplay) {
        if (pagerState.currentPage > 0) {
            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
        } else {
            onFinish()
        }
    }

    val slides = remember(s) {
        listOf(
            IntroSlideMeta(
                eyebrow = s.introSlide0Eyebrow,
                title = s.introSlide0Title,
                description = s.introSlide0Desc,
                primaryGlow = ElectricViolet,
                secondaryGlow = Color(0xFF3B28A8),
                accent = ElectricVioletBright
            ),
            IntroSlideMeta(
                eyebrow = s.introSlide1Eyebrow,
                title = s.introSlide1Title,
                description = s.introSlide1Desc,
                primaryGlow = TierSColor,
                secondaryGlow = TierAColor,
                accent = Color(0xFFFF7A87)
            ),
            IntroSlideMeta(
                eyebrow = s.introSlide2Eyebrow,
                title = s.introSlide2Title,
                description = s.introSlide2Desc,
                primaryGlow = StatusWishlist,
                secondaryGlow = ElectricViolet,
                accent = Color(0xFF5EEAD4)
            ),
            IntroSlideMeta(
                eyebrow = s.introSlide3Eyebrow,
                title = s.introSlide3Title,
                description = s.introSlide3Desc,
                primaryGlow = StatusCompleted,
                secondaryGlow = Color(0xFFEC4899),
                accent = Color(0xFF4ADE80)
            )
        )
    }

    val activeSlide = slides[pagerState.currentPage]
    val animatedPrimaryGlow by animateColorAsState(
        targetValue = activeSlide.primaryGlow,
        animationSpec = tween(550, easing = FastOutSlowInEasing),
        label = "intro_primary_glow"
    )
    val animatedSecondaryGlow by animateColorAsState(
        targetValue = activeSlide.secondaryGlow,
        animationSpec = tween(550, easing = FastOutSlowInEasing),
        label = "intro_secondary_glow"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "intro_aurora")
    val orbDrift by infiniteTransition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(5200, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb_drift"
    )

    LaunchedEffect(pagerState.currentPage) {
        if (pagerState.currentPage > 0) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    // Curated showcase posters guaranteed to exist
    val showcasePosters = remember(catalog) {
        val games = catalog.filter { it.type == MediaType.GAME }
        val movies = catalog.filter { it.type == MediaType.MOVIE }
        val series = catalog.filter { it.type == MediaType.SERIES }
        listOfNotNull(
            games.getOrNull(0),
            movies.getOrNull(0),
            series.getOrNull(0),
            games.getOrNull(1),
            movies.getOrNull(1),
            series.getOrNull(1),
            games.getOrNull(2),
            movies.getOrNull(2)
        ).ifEmpty { catalog.take(6) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .drawBehind {
                // Dynamic cinematic dual-orb ambient aurora
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            animatedPrimaryGlow.copy(alpha = 0.34f),
                            animatedPrimaryGlow.copy(alpha = 0.09f),
                            Color.Transparent
                        ),
                        center = Offset(
                            x = size.width * (0.28f + orbDrift * 0.08f),
                            y = size.height * (0.24f + orbDrift * 0.03f)
                        ),
                        radius = size.width * 0.85f
                    ),
                    radius = size.width * 0.85f,
                    center = Offset(
                        x = size.width * (0.28f + orbDrift * 0.08f),
                        y = size.height * (0.24f + orbDrift * 0.03f)
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            animatedSecondaryGlow.copy(alpha = 0.24f),
                            Color.Transparent
                        ),
                        center = Offset(
                            x = size.width * (0.82f - orbDrift * 0.06f),
                            y = size.height * 0.50f
                        ),
                        radius = size.width * 0.72f
                    ),
                    radius = size.width * 0.72f,
                    center = Offset(
                        x = size.width * (0.82f - orbDrift * 0.06f),
                        y = size.height * 0.50f
                    )
                )

                // Subtle architectural editorial dot grid
                val step = 34.dp.toPx()
                val cols = (size.width / step).toInt()
                val rows = (size.height * 0.62f / step).toInt()
                for (r in 0..rows) {
                    val alpha = (0.07f * (1f - (r.toFloat() / (rows + 1)))).coerceAtLeast(0.01f)
                    for (c in 0..cols) {
                        drawCircle(
                            color = Color.White.copy(alpha = alpha),
                            radius = 1.dp.toPx(),
                            center = Offset(c * step + step * 0.5f, r * step + step * 0.5f)
                        )
                    }
                }
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.Center)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top Bar: Brand emblem + Language cycle pill + Skip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_arsivim_logo_clean),
                        contentDescription = "Arşivim",
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                    Text(
                        text = "ARŞİVİM",
                        style = MaterialTheme.typography.titleMedium.copy(
                            letterSpacing = 1.8.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color.White
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = Color(0x88161626),
                        shape = CircleShape,
                        modifier = Modifier
                            .border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                val entries = AppLanguage.entries
                                val next = entries[(entries.indexOf(currentLanguage) + 1) % entries.size]
                                onSelectLanguage(next)
                            }
                            .testTag("intro_language_toggle")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Language,
                                contentDescription = s.appLanguageTitle,
                                tint = activeSlide.accent,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = currentLanguage.shortCode,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = pagerState.currentPage < 3,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        TextButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onFinish()
                            },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("intro_skip_button")
                        ) {
                            Text(
                                text = s.introSkip,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFFB4B4CC)
                            )
                        }
                    }
                }
            }

            // Center Interactive Visual Showcase Pager
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) { page ->
                val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction)
                val absOffset = pageOffset.absoluteValue.coerceIn(0f, 1f)
                val scale = 1f - (absOffset * 0.08f)
                val alpha = 1f - (absOffset * 0.45f)
                val slide = slides[page]

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Upper Hero Interactive Visual Stage (takes generous focal area)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                                this.alpha = alpha
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        when (page) {
                            0 -> PosterTriptychStage(
                                posters = showcasePosters,
                                pageOffset = pageOffset
                            )
                            1 -> MiniTierListStage(
                                posters = showcasePosters,
                                isActive = pagerState.currentPage == 1
                            )
                            2 -> StatsTelemetryStage(
                                isActive = pagerState.currentPage == 2
                            )
                            else -> CompatibilityStage(
                                posters = showcasePosters,
                                isActive = pagerState.currentPage == 3
                            )
                        }
                    }

                    // Lower Editorial Copy Block
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .graphicsLayer {
                                translationX = pageOffset * 48f
                                this.alpha = 1f - (absOffset * 0.7f)
                            }
                    ) {
                        Surface(
                            color = slide.primaryGlow.copy(alpha = 0.16f),
                            shape = CircleShape,
                            modifier = Modifier.border(
                                width = 1.dp,
                                color = slide.accent.copy(alpha = 0.45f),
                                shape = CircleShape
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(slide.accent)
                                )
                                Text(
                                    text = slide.eyebrow,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        letterSpacing = 1.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = slide.accent
                                )
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        Text(
                            text = slide.title,
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontSize = 30.sp,
                                lineHeight = 36.sp,
                                letterSpacing = (-0.6).sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White
                        )

                        Spacer(Modifier.height(10.dp))

                        Text(
                            text = slide.description,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                lineHeight = 22.sp
                            ),
                            color = Color(0xFFB4B4CC)
                        )
                    }
                }
            }

            // Bottom Morphing Progress + CTA Dock
            val isLastPage = pagerState.currentPage == 3
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Animated expanding capsule page indicators
                if (!isLastPage) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(4) { idx ->
                            val selected = idx == pagerState.currentPage
                            val width by animateDpAsState(
                                targetValue = if (selected) 28.dp else 8.dp,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMedium
                                ),
                                label = "dot_w_$idx"
                            )
                            Box(
                                modifier = Modifier
                                    .width(width)
                                    .height(8.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (selected) activeSlide.accent else Color.White.copy(alpha = 0.2f)
                                    )
                                    .clickable {
                                        scope.launch { pagerState.animateScrollToPage(idx) }
                                    }
                            )
                        }
                    }
                }

                AnimatedContent(
                    targetState = isLastPage,
                    transitionSpec = {
                        (fadeIn(tween(240)) + scaleIn(initialScale = 0.94f, animationSpec = tween(240))) togetherWith
                            fadeOut(tween(160))
                    },
                    label = "intro_cta_morph",
                    modifier = if (isLastPage) Modifier.fillMaxWidth() else Modifier
                ) { finalStep ->
                    if (finalStep) {
                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onFinish()
                            },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ElectricViolet,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .shadow(
                                    elevation = 18.dp,
                                    shape = CircleShape,
                                    ambientColor = ElectricViolet,
                                    spotColor = ElectricViolet
                                )
                                .testTag("intro_get_started_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = s.introGetStarted,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Spacer(Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    } else {
                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                scope.launch {
                                    pagerState.animateScrollToPage((pagerState.currentPage + 1).coerceAtMost(3))
                                }
                            },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ElectricViolet,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .height(52.dp)
                                .shadow(
                                    elevation = 14.dp,
                                    shape = CircleShape,
                                    ambientColor = ElectricViolet,
                                    spotColor = ElectricViolet
                                )
                                .testTag("intro_next_button")
                        ) {
                            Text(
                                text = s.introNext,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(start = 6.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Slide 0 Stage: 3D-Fanned Official Poster Triptych with Floating Levitating Telemetry Pills
 */
@Composable
private fun PosterTriptychStage(
    posters: List<MediaItem>,
    pageOffset: Float
) {
    val s = appStrings()
    val infinite = rememberInfiniteTransition(label = "triptych_float")
    val floatY by infinite.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float_y"
    )

    val centerPoster = posters.getOrNull(0) ?: return
    val leftPoster = posters.getOrNull(1) ?: centerPoster
    val rightPoster = posters.getOrNull(2) ?: centerPoster

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(330.dp),
        contentAlignment = Alignment.Center
    ) {
        // Left tilted poster
        Box(
            modifier = Modifier
                .offset(x = (-82).dp, y = 16.dp)
                .width(126.dp)
                .aspectRatio(2f / 3f)
                .graphicsLayer {
                    rotationZ = -11f - (pageOffset * 6f)
                    translationX = -pageOffset * 28f
                    alpha = 0.88f
                }
                .shadow(16.dp, RoundedCornerShape(16.dp))
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(16.dp))
        ) {
            PosterArtwork(item = leftPoster, modifier = Modifier.fillMaxSize())
        }

        // Right tilted poster
        Box(
            modifier = Modifier
                .offset(x = 82.dp, y = 20.dp)
                .width(126.dp)
                .aspectRatio(2f / 3f)
                .graphicsLayer {
                    rotationZ = 11f - (pageOffset * 6f)
                    translationX = -pageOffset * 18f
                    alpha = 0.88f
                }
                .shadow(16.dp, RoundedCornerShape(16.dp))
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(16.dp))
        ) {
            PosterArtwork(item = rightPoster, modifier = Modifier.fillMaxSize())
        }

        // Center Hero Poster with Electric Violet Aura
        Box(
            modifier = Modifier
                .zIndex(2f)
                .offset(y = (-6).dp)
                .width(156.dp)
                .aspectRatio(2f / 3f)
                .graphicsLayer {
                    translationY = floatY * 0.5f
                }
                .shadow(
                    elevation = 28.dp,
                    shape = RoundedCornerShape(18.dp),
                    ambientColor = ElectricViolet,
                    spotColor = ElectricViolet
                )
                .clip(RoundedCornerShape(18.dp))
                .border(
                    width = 1.5.dp,
                    brush = Brush.linearGradient(listOf(ElectricVioletBright, Color.White.copy(alpha = 0.25f))),
                    shape = RoundedCornerShape(18.dp)
                )
        ) {
            PosterArtwork(item = centerPoster, modifier = Modifier.fillMaxSize())
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .align(Alignment.TopCenter)
                    .background(StatusCompleted)
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.55f to Color.Transparent,
                            1.0f to Color(0xDD0B0B10)
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(Icons.Rounded.Star, contentDescription = null, tint = StarGold, modifier = Modifier.size(14.dp))
                Text("9.6", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = Color.White)
            }
        }

        // Floating Glass Badge — Top Left: Completed
        Surface(
            color = Color(0xE0141422),
            shape = CircleShape,
            modifier = Modifier
                .zIndex(3f)
                .align(Alignment.TopStart)
                .offset(x = 12.dp, y = 24.dp)
                .graphicsLayer { translationY = -floatY }
                .border(1.dp, StatusCompleted.copy(alpha = 0.55f), CircleShape)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = StatusCompleted, modifier = Modifier.size(15.dp))
                Text(s.statusCompletedGame, style = MaterialTheme.typography.labelMedium, color = Color.White)
            }
        }

        // Floating Glass Badge — Bottom Right: Hours Logged
        Surface(
            color = Color(0xE0141422),
            shape = CircleShape,
            modifier = Modifier
                .zIndex(3f)
                .align(Alignment.BottomEnd)
                .offset(x = (-10).dp, y = (-16).dp)
                .graphicsLayer { translationY = floatY * 0.9f }
                .border(1.dp, ElectricVioletBright.copy(alpha = 0.6f), CircleShape)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Rounded.Schedule, contentDescription = null, tint = ElectricVioletBright, modifier = Modifier.size(15.dp))
                Text("142 ${s.hourShort}", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
            }
        }
    }
}

/**
 * Slide 1 Stage: Live Mini S-A-B Tier List Studio with Floating Dragged Poster
 */
@Composable
private fun MiniTierListStage(
    posters: List<MediaItem>,
    isActive: Boolean
) {
    val s = appStrings()
    val infinite = rememberInfiniteTransition(label = "tier_glide")
    val glideProgress by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tier_glide_progress"
    )
    val revealScale by animateFloatAsState(
        targetValue = if (isActive) 1f else 0.93f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "tier_reveal"
    )

    val rowSItems = listOfNotNull(posters.getOrNull(0), posters.getOrNull(1))
    val rowAItems = listOfNotNull(posters.getOrNull(2), posters.getOrNull(3), posters.getOrNull(4))
    val rowBItems = listOfNotNull(posters.getOrNull(5), posters.getOrNull(6))
    val floatingItem = posters.getOrNull(7) ?: posters.firstOrNull()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(320.dp)
            .graphicsLayer {
                scaleX = revealScale
                scaleY = revealScale
            },
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = Color(0xE6131320),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(22.dp))
                .shadow(24.dp, RoundedCornerShape(22.dp), ambientColor = TierSColor)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Studio Header Strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ARŞİVİM TIER STUDIO",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp, fontWeight = FontWeight.Bold),
                        color = ElectricVioletBright
                    )
                    Surface(
                        color = ElectricViolet.copy(alpha = 0.22f),
                        shape = CircleShape,
                        modifier = Modifier.border(1.dp, ElectricVioletBright.copy(alpha = 0.45f), CircleShape)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.IosShare, contentDescription = null, tint = Color.White, modifier = Modifier.size(11.dp))
                            Text(s.introExportReady, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = Color.White)
                        }
                    }
                }

                IntroTierRowPreview(label = "S", color = TierSColor, items = rowSItems, highlighted = glideProgress > 0.55f)
                IntroTierRowPreview(label = "A", color = TierAColor, items = rowAItems, highlighted = false)
                IntroTierRowPreview(label = "B", color = TierBColor, items = rowBItems, highlighted = false)
            }
        }

        // Animated Floating Poster Card gliding into S-Tier!
        if (floatingItem != null) {
            Box(
                modifier = Modifier
                    .zIndex(5f)
                    .align(Alignment.TopEnd)
                    .offset(
                        x = (-22 - glideProgress * 26).dp,
                        y = (68 - glideProgress * 10).dp
                    )
                    .width(50.dp)
                    .aspectRatio(2f / 3f)
                    .graphicsLayer {
                        rotationZ = 7f - (glideProgress * 9f)
                        scaleX = 1.08f - (glideProgress * 0.06f)
                        scaleY = 1.08f - (glideProgress * 0.06f)
                    }
                    .shadow(18.dp, RoundedCornerShape(10.dp), ambientColor = TierSColor, spotColor = TierSColor)
                    .clip(RoundedCornerShape(10.dp))
                    .border(2.dp, TierSColor, RoundedCornerShape(10.dp))
            ) {
                PosterArtwork(item = floatingItem, modifier = Modifier.fillMaxSize())
            }
        }
    }
}

@Composable
private fun IntroTierRowPreview(
    label: String,
    color: Color,
    items: List<MediaItem>,
    highlighted: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(66.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (highlighted) color.copy(alpha = 0.16f) else Color(0xFF1A1A2B))
            .border(
                width = if (highlighted) 1.5.dp else 1.dp,
                color = if (highlighted) color else Color.White.copy(alpha = 0.07f),
                shape = RoundedCornerShape(12.dp)
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(48.dp)
                .fillMaxSize()
                .background(color),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = Color(0xFF0B0B10)
            )
        }
        Spacer(Modifier.width(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items.forEach { item ->
                PosterArtwork(
                    item = item,
                    modifier = Modifier
                        .width(38.dp)
                        .aspectRatio(2f / 3f)
                        .clip(RoundedCornerShape(6.dp))
                )
            }
        }
    }
}

/**
 * Slide 2 Stage: Live Counting Hours + Sweeping Donut Ring + Shimmering Purple Heatmap
 */
@Composable
private fun StatsTelemetryStage(
    isActive: Boolean
) {
    val s = appStrings()
    val animatedHours by animateIntAsState(
        targetValue = if (isActive) 412 else 120,
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "intro_hours_count"
    )
    val sweepFactor by animateFloatAsState(
        targetValue = if (isActive) 1f else 0.15f,
        animationSpec = tween(durationMillis = 950, easing = FastOutSlowInEasing),
        label = "intro_donut_sweep"
    )

    val heatmapPattern = remember {
        listOf(
            1, 2, 0, 3, 4, 2, 1, 3, 4,
            0, 1, 3, 2, 4, 3, 2, 1, 3,
            2, 4, 3, 1, 2, 4, 4, 3, 2,
            1, 0, 2, 4, 3, 1, 2, 4, 4
        )
    }

    Surface(
        color = Color(0xE6131320),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(24.dp))
            .shadow(24.dp, RoundedCornerShape(24.dp), ambientColor = StatusWishlist)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = s.yearRecapPill.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                        color = Color(0xFF5EEAD4)
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "$animatedHours",
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontSize = 48.sp,
                                lineHeight = 50.sp,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = Color.White
                        )
                        Text(
                            text = s.hourShort,
                            style = MaterialTheme.typography.titleLarge,
                            color = ElectricVioletBright,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }
                }

                // Animated Donut Arc Gauge
                Box(
                    modifier = Modifier.size(86.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stroke = Stroke(width = 11.dp.toPx(), cap = StrokeCap.Round)
                        drawArc(Color.White.copy(alpha = 0.08f), -90f, 360f, false, style = stroke)
                        drawArc(ElectricVioletBright, -90f, 175f * sweepFactor, false, style = stroke)
                        drawArc(Color(0xFF38BDF8), 95f, 88f * sweepFactor, false, style = stroke)
                        drawArc(Color(0xFF34D399), 193f, 68f * sweepFactor, false, style = stroke)
                    }
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = StarGold,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            // Category Pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IntroMiniMetricPill("218 ${s.hourShort}", s.gameSingular, ElectricVioletBright, Modifier.weight(1f))
                IntroMiniMetricPill("94 ${s.hourShort}", s.movieSingular, Color(0xFF38BDF8), Modifier.weight(1f))
                IntroMiniMetricPill("100 ${s.hourShort}", s.seriesSingular, Color(0xFF34D399), Modifier.weight(1f))
            }

            // Mini GitHub-Style Activity Heatmap
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(s.activityHeatmap, style = MaterialTheme.typography.labelMedium, color = Color(0xFFD2D2E6))
                    Text(s.last12Weeks, style = MaterialTheme.typography.labelSmall, color = Color(0xFF8B8BA6))
                }
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    for (r in 0 until 4) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            for (c in 0 until 9) {
                                val lvl = heatmapPattern[r * 9 + c]
                                val cellColor = when (lvl) {
                                    0 -> Color(0xFF1F1F30)
                                    1 -> ElectricViolet.copy(alpha = 0.30f)
                                    2 -> ElectricViolet.copy(alpha = 0.56f)
                                    3 -> ElectricViolet.copy(alpha = 0.82f)
                                    else -> ElectricVioletBright
                                }
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(cellColor)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IntroMiniMetricPill(
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF1B1B2B))
            .border(1.dp, accent.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Text(value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = accent, maxLines = 1)
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color(0xFF9E9EB8), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/**
 * Slide 3 Stage: Dual-Avatar 94% Taste Match Gauge + Shared Favorite Posters
 */
@Composable
private fun CompatibilityStage(
    posters: List<MediaItem>,
    isActive: Boolean
) {
    val s = appStrings()
    val matchPct by animateIntAsState(
        targetValue = if (isActive) 94 else 40,
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "match_pct"
    )
    val ringSweep by animateFloatAsState(
        targetValue = if (isActive) 0.94f else 0.25f,
        animationSpec = tween(durationMillis = 950, easing = FastOutSlowInEasing),
        label = "match_ring"
    )

    Surface(
        color = Color(0xE6131320),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(24.dp))
            .shadow(24.dp, RoundedCornerShape(24.dp), ambientColor = StatusCompleted)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Dual Avatars + Center 94% Match Ring
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IntroAvatarRing(
                    initial = s.introYouLabel.take(1).uppercase(),
                    name = s.introYouLabel,
                    colors = listOf(ElectricViolet, Color(0xFF38BDF8))
                )

                Box(
                    modifier = Modifier.size(104.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val st = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                        drawArc(Color.White.copy(alpha = 0.10f), -90f, 360f, false, style = st)
                        drawArc(
                            brush = Brush.sweepGradient(
                                listOf(StatusCompleted, ElectricVioletBright, Color(0xFFEC4899), StatusCompleted)
                            ),
                            startAngle = -90f,
                            sweepAngle = 360f * ringSweep,
                            useCenter = false,
                            style = st
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$matchPct%",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White
                        )
                        Text(
                            text = s.introMatchBadge,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = Color(0xFF4ADE80)
                        )
                    }
                }

                IntroAvatarRing(
                    initial = "Z",
                    name = "Zeynep",
                    colors = listOf(Color(0xFFEC4899), Color(0xFFF59E0B))
                )
            }

            // Shared Favorites Shelf with Ratings
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = s.sharedWatchedPlayed,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFFD2D2E6)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val ratings = listOf("10", "9.5", "9.2")
                    posters.take(3).forEachIndexed { idx, item ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(2f / 3f)
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(12.dp))
                        ) {
                            PosterArtwork(item = item, modifier = Modifier.fillMaxSize())
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            0.55f to Color.Transparent,
                                            1.0f to Color(0xE00B0B10)
                                        )
                                    )
                            )
                            Surface(
                                color = Color(0xCC0B0B10),
                                shape = CircleShape,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Icon(Icons.Rounded.Star, contentDescription = null, tint = StarGold, modifier = Modifier.size(10.dp))
                                    Text(
                                        text = ratings[idx % ratings.size],
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IntroAvatarRing(
    initial: String,
    name: String,
    colors: List<Color>
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(colors))
                .border(2.dp, Color.White.copy(alpha = 0.35f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initial,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
        }
        Text(
            text = name,
            style = MaterialTheme.typography.labelMedium,
            color = Color(0xFFD2D2E6)
        )
    }
}

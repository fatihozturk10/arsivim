package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseInOutCubic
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.absoluteValue
import kotlin.math.sin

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
                                pageOffset = pageOffset,
                                isActive = pagerState.currentPage == 0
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
 * Slide 0 Stage: Auto-Cycling 3D Fanned Poster Carousel with Holographic Sheen & Reactive Telemetry Pills
 */
@Composable
private fun PosterTriptychStage(
    posters: List<MediaItem>,
    pageOffset: Float,
    isActive: Boolean
) {
    val s = appStrings()
    val haptic = LocalHapticFeedback.current

    val trio = remember(posters) {
        val p0 = posters.getOrNull(0)
        val p1 = posters.getOrNull(1) ?: p0
        val p2 = posters.getOrNull(2) ?: p0
        listOfNotNull(p0, p1, p2)
    }
    if (trio.isEmpty()) return

    var activeIndex by remember { mutableIntStateOf(0) }

    // Continuously rotate cards around the 3D fan while on Slide 0
    LaunchedEffect(isActive) {
        if (!isActive) return@LaunchedEffect
        while (true) {
            delay(2600L)
            activeIndex = (activeIndex + 1) % trio.size
        }
    }

    val infinite = rememberInfiniteTransition(label = "triptych_motion")
    val floatY by infinite.animateFloat(
        initialValue = -7f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float_y"
    )
    val sheenProgress by infinite.animateFloat(
        initialValue = -0.5f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(2900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "card_sheen"
    )

    val frontItem = trio[activeIndex % trio.size]
    val frontStatusLabel = when (frontItem.type) {
        MediaType.GAME -> s.statusCompletedGame
        MediaType.MOVIE, MediaType.SERIES -> s.statusCompletedWatch
    }
    val frontHoursLabel = when (frontItem.type) {
        MediaType.GAME -> "142 ${s.hourShort}"
        MediaType.MOVIE -> "2.8 ${s.hourShort}"
        MediaType.SERIES -> "62 ${s.hourShort}"
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(336.dp),
        contentAlignment = Alignment.Center
    ) {
        // Render all 3 cards with spring-animated slot transitions (Left <-> Center <-> Right)
        trio.forEachIndexed { idx, item ->
            // Slot: 0 = Center Hero, 1 = Right Wing, 2 = Left Wing
            val slot = (idx - activeIndex + trio.size) % trio.size
            val isFront = slot == 0

            val targetOffsetX = when (slot) {
                0 -> 0.dp
                1 -> 88.dp
                else -> (-88).dp
            }
            val targetOffsetY = when (slot) {
                0 -> (-8).dp
                1 -> 18.dp
                else -> 16.dp
            }
            val targetRotation = when (slot) {
                0 -> 0f
                1 -> 12f
                else -> -12f
            }
            val targetScale = if (isFront) 1f else 0.80f
            val targetAlpha = if (isFront) 1f else 0.84f

            val animOffsetX by animateDpAsState(
                targetValue = targetOffsetX,
                animationSpec = spring(dampingRatio = 0.76f, stiffness = Spring.StiffnessLow),
                label = "card_x_$idx"
            )
            val animOffsetY by animateDpAsState(
                targetValue = targetOffsetY,
                animationSpec = spring(dampingRatio = 0.76f, stiffness = Spring.StiffnessLow),
                label = "card_y_$idx"
            )
            val animRotation by animateFloatAsState(
                targetValue = targetRotation,
                animationSpec = spring(dampingRatio = 0.74f, stiffness = Spring.StiffnessLow),
                label = "card_rot_$idx"
            )
            val animScale by animateFloatAsState(
                targetValue = targetScale,
                animationSpec = spring(dampingRatio = 0.76f, stiffness = Spring.StiffnessLow),
                label = "card_scale_$idx"
            )
            val animAlpha by animateFloatAsState(
                targetValue = targetAlpha,
                animationSpec = tween(360),
                label = "card_alpha_$idx"
            )

            val cardFloatDelta = when (slot) {
                0 -> floatY * 0.75f
                1 -> -floatY * 0.5f
                else -> floatY * 0.45f
            }
            val parallaxShift = when (slot) {
                0 -> -pageOffset * 12f
                1 -> -pageOffset * 26f
                else -> -pageOffset * 32f
            }

            Box(
                modifier = Modifier
                    .zIndex(if (isFront) 3f else if (slot == 1) 1.5f else 1f)
                    .offset(x = animOffsetX, y = animOffsetY)
                    .width(156.dp)
                    .aspectRatio(2f / 3f)
                    .graphicsLayer {
                        scaleX = animScale
                        scaleY = animScale
                        rotationZ = animRotation - (pageOffset * 5f)
                        translationX = parallaxShift
                        translationY = cardFloatDelta
                        alpha = animAlpha
                    }
                    .shadow(
                        elevation = if (isFront) 28.dp else 14.dp,
                        shape = RoundedCornerShape(18.dp),
                        ambientColor = if (isFront) ElectricViolet else Color.Black,
                        spotColor = if (isFront) ElectricViolet else Color.Black
                    )
                    .clip(RoundedCornerShape(18.dp))
                    .border(
                        width = if (isFront) 1.6.dp else 1.dp,
                        brush = if (isFront) {
                            Brush.linearGradient(listOf(ElectricVioletBright, Color.White.copy(alpha = 0.28f)))
                        } else {
                            Brush.linearGradient(listOf(Color.White.copy(alpha = 0.20f), Color.White.copy(alpha = 0.08f)))
                        },
                        shape = RoundedCornerShape(18.dp)
                    )
                    .clickable {
                        if (!isFront) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            activeIndex = idx
                        }
                    }
            ) {
                PosterArtwork(item = item, modifier = Modifier.fillMaxSize())

                if (isFront) {
                    // Subtle diagonal holographic light sheen sweeping over front card
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width * sheenProgress
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = 0.16f),
                                    Color.Transparent
                                ),
                                start = Offset(cx - size.width * 0.35f, 0f),
                                end = Offset(cx + size.width * 0.35f, size.height)
                            )
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .align(Alignment.TopCenter)
                            .background(StatusCompleted)
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.56f to Color.Transparent,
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
                    Text(
                        text = String.format(Locale.US, "%.1f", item.communityRating),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = Color.White
                    )
                }
            }
        }

        // Floating Glass Badge — Top Left: Reactive Status Pill
        Surface(
            color = Color(0xE6141422),
            shape = CircleShape,
            modifier = Modifier
                .zIndex(5f)
                .align(Alignment.TopStart)
                .offset(x = 10.dp, y = 20.dp)
                .graphicsLayer { translationY = -floatY * 0.85f }
                .border(1.dp, StatusCompleted.copy(alpha = 0.55f), CircleShape)
        ) {
            AnimatedContent(
                targetState = frontStatusLabel,
                transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(180)) },
                label = "intro_status_badge"
            ) { statusText ->
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = StatusCompleted, modifier = Modifier.size(15.dp))
                    Text(statusText, style = MaterialTheme.typography.labelMedium, color = Color.White)
                }
            }
        }

        // Floating Glass Badge — Bottom Right: Reactive Hours Logged
        Surface(
            color = Color(0xE6141422),
            shape = CircleShape,
            modifier = Modifier
                .zIndex(5f)
                .align(Alignment.BottomEnd)
                .offset(x = (-8).dp, y = (-14).dp)
                .graphicsLayer { translationY = floatY * 0.85f }
                .border(1.dp, ElectricVioletBright.copy(alpha = 0.6f), CircleShape)
        ) {
            AnimatedContent(
                targetState = frontHoursLabel,
                transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(180)) },
                label = "intro_hours_badge"
            ) { hrsText ->
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.Schedule, contentDescription = null, tint = ElectricVioletBright, modifier = Modifier.size(15.dp))
                    Text(
                        text = hrsText,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = Color.White
                    )
                }
            }
        }
    }
}

/**
 * Slide 1 Stage: Live Mini S-A-B Tier List Studio with Choreographed Game Card Promotion (B -> S)
 */
@Composable
private fun MiniTierListStage(
    posters: List<MediaItem>,
    isActive: Boolean
) {
    val s = appStrings()
    val revealScale by animateFloatAsState(
        targetValue = if (isActive) 1f else 0.93f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "tier_reveal"
    )

    // Pick a dedicated Game poster to promote from B-Tier up to S-Tier (zero duplicate with static rows)
    val gamePosters = remember(posters) { posters.filter { it.type == MediaType.GAME } }
    val promotedGame = remember(gamePosters, posters) {
        gamePosters.getOrNull(1) ?: gamePosters.firstOrNull() ?: posters.firstOrNull()
    }
    val nonPromoted = remember(posters, promotedGame) {
        posters.filter { it.id != promotedGame?.id }
    }
    val rowSItems = remember(nonPromoted) { nonPromoted.take(2) }
    val rowAItems = remember(nonPromoted) { nonPromoted.drop(2).take(3) }
    val rowBItems = remember(nonPromoted) { nonPromoted.drop(5).take(1) }

    // Choreographed B -> S animation states
    // travelProgress: 0f = resting inside Row B Slot 2, 1f = landed inside Row S Slot 3
    val travelProgress = remember { Animatable(0f) }
    val liftProgress = remember { Animatable(0f) }
    val burstProgress = remember { Animatable(0f) }
    var isPromotedInS by remember { mutableStateOf(false) }
    var showTouchHalo by remember { mutableStateOf(false) }

    LaunchedEffect(isActive) {
        if (!isActive) {
            travelProgress.snapTo(0f)
            liftProgress.snapTo(0f)
            burstProgress.snapTo(0f)
            isPromotedInS = false
            showTouchHalo = false
            return@LaunchedEffect
        }
        while (true) {
            // Phase 1: Rest cleanly inside B-Tier so viewer sees starting position
            isPromotedInS = false
            showTouchHalo = false
            travelProgress.snapTo(0f)
            liftProgress.snapTo(0f)
            burstProgress.snapTo(0f)
            delay(850L)

            // Phase 2: Finger grabs & lifts the game card out of B-Tier
            showTouchHalo = true
            liftProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)
            )
            delay(140L)

            // Phase 3: Smooth curved glide upward from B-Tier -> A-Tier -> S-Tier
            travelProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 980, easing = EaseInOutCubic)
            )

            // Phase 4: Release & spring snap into S-Tier with celebratory glow burst!
            showTouchHalo = false
            isPromotedInS = true
            liftProgress.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
            burstProgress.snapTo(0f)
            burstProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing)
            )

            // Phase 5: Hold proudly in S-Tier so user admires the promotion
            delay(1650L)

            // Phase 6: Smooth reset back to B-Tier for next seamless loop
            isPromotedInS = false
            travelProgress.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 560, easing = EaseInOutSine)
            )
            delay(250L)
        }
    }

    val t = travelProgress.value
    val lift = liftProgress.value
    val burst = burstProgress.value

    // Exact Studio geometry (all aligned inside the same container Box so offsets match pixel-for-pixel!)
    // Card padding = 14.dp, Header height = 28.dp + 8.dp spacing = 36.dp -> Row S top at 50.dp
    // Row height = 66.dp, Row vertical spacing = 8.dp -> Row stride = 74.dp
    // Row S center Y = 50 + 33 = 83.dp; Row B center Y = 50 + 2*74 + 33 = 231.dp
    // Poster tile = 38.dp x 57.dp -> Poster top inside Row S = 50 + 4.5 = 54.5.dp; Row B = 198 + 4.5 = 202.5.dp
    // Badge width = 48.dp + 8.dp spacer -> Slot 0 X = 14 + 48 + 8 = 70.dp; stride = 38 + 6 = 44.dp
    // Row B Slot 1 (index 1, after 1 static poster) X = 70 + 44 = 114.dp
    // Row S Slot 2 (index 2, after 2 static posters) X = 70 + 88 = 158.dp
    val startX = 114f
    val endX = 158f
    val startY = 202.5f
    val endY = 54.5f

    // Parabolic outward arc during drag so it sweeps gracefully rather than sliding mechanically straight
    val arcBowX = sin(t * PI).toFloat() * 34f * (if (lift > 0.05f) 1f else 0.25f)
    val cardX = startX + (endX - startX) * t + arcBowX
    val cardY = startY + (endY - startY) * t - (lift * 4f)

    val rowSHighlighted = (t > 0.62f && lift > 0.05f) || isPromotedInS
    val rowAHighlighted = t in 0.28f..0.62f && lift > 0.2f
    val showGhostInB = t > 0.04f || lift > 0.15f
    val showDropTargetInS = t > 0.45f && !isPromotedInS

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(292.dp)
            .graphicsLayer {
                scaleX = revealScale
                scaleY = revealScale
            },
        contentAlignment = Alignment.TopStart
    ) {
        Surface(
            color = Color(0xE6131320),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(278.dp)
                .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(22.dp))
                .shadow(24.dp, RoundedCornerShape(22.dp), ambientColor = TierSColor)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Studio Header Strip (fixed 28.dp height for pixel-exact row alignment)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(28.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ARŞİVİM TIER STUDIO",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp, fontWeight = FontWeight.Bold),
                        color = ElectricVioletBright
                    )
                    Surface(
                        color = if (isPromotedInS) TierSColor.copy(alpha = 0.24f) else ElectricViolet.copy(alpha = 0.22f),
                        shape = CircleShape,
                        modifier = Modifier.border(
                            1.dp,
                            if (isPromotedInS) TierSColor.copy(alpha = 0.75f) else ElectricVioletBright.copy(alpha = 0.45f),
                            CircleShape
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (isPromotedInS) Icons.Rounded.AutoAwesome else Icons.Rounded.IosShare,
                                contentDescription = null,
                                tint = if (isPromotedInS) StarGold else Color.White,
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = if (isPromotedInS) "B → S ★" else s.introExportReady,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (isPromotedInS) StarGold else Color.White
                            )
                        }
                    }
                }

                IntroTierRowPreview(
                    label = "S",
                    color = TierSColor,
                    items = rowSItems,
                    highlighted = rowSHighlighted,
                    showDashedSlot = showDropTargetInS,
                    dashedSlotColor = TierSColor
                )
                IntroTierRowPreview(
                    label = "A",
                    color = TierAColor,
                    items = rowAItems,
                    highlighted = rowAHighlighted,
                    showDashedSlot = false,
                    dashedSlotColor = TierAColor
                )
                IntroTierRowPreview(
                    label = "B",
                    color = TierBColor,
                    items = rowBItems,
                    highlighted = false,
                    showDashedSlot = showGhostInB,
                    dashedSlotColor = TierBColor.copy(alpha = 0.65f)
                )
            }
        }

        // Subtle curved trajectory guide arc drawn while dragging from B -> S
        if (lift > 0.15f && t > 0.02f) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(278.dp)
                    .zIndex(3f)
            ) {
                val startPt = Offset((startX + 19f).dp.toPx(), (startY + 28f).dp.toPx())
                val curPt = Offset((cardX + 19f).dp.toPx(), (cardY + 28f).dp.toPx())
                drawLine(
                    brush = Brush.verticalGradient(
                        colors = listOf(TierSColor.copy(alpha = 0.65f * lift), TierBColor.copy(alpha = 0.15f * lift)),
                        startY = curPt.y,
                        endY = startPt.y
                    ),
                    start = startPt,
                    end = curPt,
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                )
            }
        }

        // Celebratory golden-crimson ring burst upon landing in S-Tier!
        if (isPromotedInS && burst < 0.98f) {
            Canvas(
                modifier = Modifier
                    .zIndex(4f)
                    .offset(x = (endX - 18f).dp, y = (endY - 12f).dp)
                    .size(74.dp)
            ) {
                val radius = size.minDimension * (0.28f + burst * 0.42f)
                val alpha = (1f - burst).coerceIn(0f, 1f)
                drawCircle(
                    color = StarGold.copy(alpha = alpha * 0.85f),
                    radius = radius,
                    style = Stroke(width = (3.dp.toPx() * (1f - burst * 0.6f)))
                )
                drawCircle(
                    color = TierSColor.copy(alpha = alpha * 0.6f),
                    radius = radius * 0.72f,
                    style = Stroke(width = 1.8.dp.toPx())
                )
            }
        }

        // Animated Game Poster Card gliding from B-Tier Slot -> S-Tier Slot!
        if (promotedGame != null) {
            val activeBorderColor = when {
                isPromotedInS || t > 0.65f -> TierSColor
                lift > 0.15f -> StarGold
                else -> TierBColor.copy(alpha = 0.85f)
            }
            Box(
                modifier = Modifier
                    .zIndex(6f)
                    .offset(x = cardX.dp, y = cardY.dp)
                    .width(38.dp)
                    .aspectRatio(2f / 3f)
                    .graphicsLayer {
                        val dragScale = 1f + (lift * 0.24f)
                        scaleX = dragScale
                        scaleY = dragScale
                        rotationZ = (-7f * lift) + (sin(t * PI).toFloat() * 10f * lift)
                    }
                    .shadow(
                        elevation = (4f + lift * 20f).dp,
                        shape = RoundedCornerShape(7.dp),
                        ambientColor = activeBorderColor,
                        spotColor = activeBorderColor
                    )
                    .clip(RoundedCornerShape(7.dp))
                    .border(
                        width = if (lift > 0.1f || isPromotedInS) 1.8.dp else 1.2.dp,
                        color = activeBorderColor,
                        shape = RoundedCornerShape(7.dp)
                    )
            ) {
                PosterArtwork(item = promotedGame, modifier = Modifier.fillMaxSize())

                // Subtle touch-drag ripple halo while finger is holding the card
                if (showTouchHalo) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.28f * lift),
                            radius = size.minDimension * 0.42f,
                            center = Offset(size.width * 0.55f, size.height * 0.62f)
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.75f * lift),
                            radius = size.minDimension * 0.24f,
                            center = Offset(size.width * 0.55f, size.height * 0.62f),
                            style = Stroke(width = 1.6.dp.toPx())
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun IntroTierRowPreview(
    label: String,
    color: Color,
    items: List<MediaItem>,
    highlighted: Boolean,
    showDashedSlot: Boolean = false,
    dashedSlotColor: Color = color
) {
    val bgColor by animateColorAsState(
        targetValue = if (highlighted) color.copy(alpha = 0.20f) else Color(0xFF1A1A2B),
        animationSpec = tween(220),
        label = "tier_row_bg_$label"
    )
    val borderColor by animateColorAsState(
        targetValue = if (highlighted) color else Color.White.copy(alpha = 0.07f),
        animationSpec = tween(220),
        label = "tier_row_border_$label"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(66.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .border(
                width = if (highlighted) 1.5.dp else 1.dp,
                color = borderColor,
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
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                PosterArtwork(
                    item = item,
                    modifier = Modifier
                        .width(38.dp)
                        .aspectRatio(2f / 3f)
                        .clip(RoundedCornerShape(6.dp))
                )
            }
            if (showDashedSlot) {
                Canvas(
                    modifier = Modifier
                        .width(38.dp)
                        .aspectRatio(2f / 3f)
                ) {
                    drawRoundRect(
                        color = dashedSlotColor.copy(alpha = 0.14f),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                    drawRoundRect(
                        color = dashedSlotColor.copy(alpha = 0.85f),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                        style = Stroke(
                            width = 1.4.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                        )
                    )
                }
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

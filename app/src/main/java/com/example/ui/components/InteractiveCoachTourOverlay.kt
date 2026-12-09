package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TipsAndUpdates
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.appStrings
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ElectricVioletBright
import com.example.ui.theme.StarGold
import com.example.ui.theme.StatusCompleted

object TourAnchorKeys {
    const val TAB_DISCOVER = "tour_tab_discover"
    const val TAB_SEARCH = "tour_tab_search"
    const val QUICK_ADD = "tour_quick_add"
    const val TAB_TIER_LIST = "tour_tab_tier_list"
    const val TAB_PROFILE = "tour_tab_profile"
}

private data class CoachStep(
    val id: String,
    val anchorKey: String?,
    val targetTab: MainTab,
    val isCircularSpotlight: Boolean,
    val accent: Color,
    val icon: ImageVector,
    val badge: String,
    val title: String,
    val description: String,
    val proTip: String
)

@Composable
fun InteractiveCoachTourOverlay(
    anchorBounds: Map<String, Rect>,
    onNavigateTab: (MainTab) -> Unit,
    onDismiss: () -> Unit,
    onFinishAndQuickAdd: () -> Unit
) {
    val s = appStrings()
    val lang = s.language
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current

    val steps = remember(lang) { buildCoachSteps(lang) }
    var currentIndex by remember { mutableIntStateOf(0) }
    val step = steps[currentIndex]
    val isLastStep = currentIndex == steps.lastIndex

    // Sync the live background screen to the tab being taught in each step
    LaunchedEffect(currentIndex) {
        onNavigateTab(step.targetTab)
    }

    BackHandler {
        if (currentIndex > 0) {
            currentIndex -= 1
        } else {
            onDismiss()
        }
    }

    val targetRect = step.anchorKey?.let { anchorBounds[it] }
    val hasSpotlight = targetRect != null && !targetRect.isEmpty

    // Smoothly spring-animate spotlight position and size between buttons
    val padPx = with(density) { (if (step.isCircularSpotlight) 10.dp else 8.dp).toPx() }
    val rawLeft = (targetRect?.left ?: 0f) - padPx
    val rawTop = (targetRect?.top ?: 0f) - padPx
    val rawRight = (targetRect?.right ?: 0f) + padPx
    val rawBottom = (targetRect?.bottom ?: 0f) + padPx

    val animLeft by animateFloatAsState(
        targetValue = rawLeft,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow),
        label = "spot_left"
    )
    val animTop by animateFloatAsState(
        targetValue = rawTop,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow),
        label = "spot_top"
    )
    val animRight by animateFloatAsState(
        targetValue = rawRight,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow),
        label = "spot_right"
    )
    val animBottom by animateFloatAsState(
        targetValue = rawBottom,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow),
        label = "spot_bottom"
    )
    val spotlightAlpha by animateFloatAsState(
        targetValue = if (hasSpotlight) 1f else 0f,
        animationSpec = tween(260),
        label = "spot_alpha"
    )

    val infinite = rememberInfiniteTransition(label = "tour_pulse")
    val pulseScale by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = EaseInOutSine),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring_pulse"
    )
    val floatBeacon by infinite.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "beacon_bob"
    )

    val skipLabel = when (lang) {
        AppLanguage.TR -> "Geç"
        AppLanguage.EN -> "Skip"
        AppLanguage.DE -> "Überspringen"
    }
    val backLabel = when (lang) {
        AppLanguage.TR -> "Geri"
        AppLanguage.EN -> "Back"
        AppLanguage.DE -> "Zurück"
    }
    val nextLabel = when (lang) {
        AppLanguage.TR -> "İleri"
        AppLanguage.EN -> "Next"
        AppLanguage.DE -> "Weiter"
    }
    val doneLabel = when (lang) {
        AppLanguage.TR -> "Başla"
        AppLanguage.EN -> "Start"
        AppLanguage.DE -> "Los geht's"
    }
    val addFirstLabel = when (lang) {
        AppLanguage.TR -> "İlk Yapımı Ekle"
        AppLanguage.EN -> "Add First Title"
        AppLanguage.DE -> "Ersten Titel hinzufügen"
    }
    val guideHeader = when (lang) {
        AppLanguage.TR -> "HIZLI KULLANIM REHBERİ"
        AppLanguage.EN -> "INTERACTIVE APP GUIDE"
        AppLanguage.DE -> "SCHNELLSTART-GUIDE"
    }
    val tapTargetHint = when (lang) {
        AppLanguage.TR -> "Devam etmek için vurgulanan butona veya İleri'ye dokun"
        AppLanguage.EN -> "Tap the highlighted button or Next to continue"
        AppLanguage.DE -> "Tippe auf den markierten Button oder Weiter"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(currentIndex, hasSpotlight, rawLeft, rawTop, rawRight, rawBottom) {
                detectTapGestures { tapOffset ->
                    // Allow tapping directly on the spotlighted UI button to advance interactively!
                    if (hasSpotlight &&
                        tapOffset.x in (rawLeft - 24f)..(rawRight + 24f) &&
                        tapOffset.y in (rawTop - 24f)..(rawBottom + 24f)
                    ) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        if (currentIndex < steps.lastIndex) {
                            currentIndex += 1
                        } else {
                            onDismiss()
                        }
                    }
                }
            }
            .testTag("interactive_coach_tour_overlay")
    ) {
        // 1. Hardware-Offscreen Spotlight Scrim with Real Cutout & Pulsing Beacon
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
        ) {
            // Dimmed obsidian backdrop
            drawRect(color = Color(0xC606060F))

            if (spotlightAlpha > 0.01f && animRight > animLeft && animBottom > animTop) {
                val spotWidth = animRight - animLeft
                val spotHeight = animBottom - animTop
                val spotCenter = Offset((animLeft + animRight) / 2f, (animTop + animBottom) / 2f)
                val cornerR = if (step.isCircularSpotlight) maxOf(spotWidth, spotHeight) / 2f else 22.dp.toPx()

                // Punch clean cutout revealing the live interactive UI control underneath!
                drawRoundRect(
                    color = Color.Transparent,
                    topLeft = Offset(animLeft, animTop),
                    size = Size(spotWidth, spotHeight),
                    cornerRadius = CornerRadius(cornerR, cornerR),
                    blendMode = BlendMode.Clear
                )

                // Crisp luminous border hugging the spotlight cutout
                drawRoundRect(
                    color = step.accent.copy(alpha = 0.92f * spotlightAlpha),
                    topLeft = Offset(animLeft, animTop),
                    size = Size(spotWidth, spotHeight),
                    cornerRadius = CornerRadius(cornerR, cornerR),
                    style = Stroke(width = 2.4.dp.toPx())
                )

                // Expanding sonar pulse halo around the spotlight
                val pulseExpand = (18.dp.toPx() * pulseScale)
                val pulseOpacity = (1f - pulseScale) * 0.65f * spotlightAlpha
                drawRoundRect(
                    color = step.accent.copy(alpha = pulseOpacity),
                    topLeft = Offset(animLeft - pulseExpand, animTop - pulseExpand),
                    size = Size(spotWidth + pulseExpand * 2f, spotHeight + pulseExpand * 2f),
                    cornerRadius = CornerRadius(cornerR + pulseExpand, cornerR + pulseExpand),
                    style = Stroke(width = 2.dp.toPx())
                )

                // Subtle glowing vertical dashed tether pointing upward from the spotlighted button to the coach card
                val tetherStart = Offset(spotCenter.x, animTop - 8.dp.toPx() + floatBeacon)
                val tetherEnd = Offset(spotCenter.x, (animTop - 44.dp.toPx()).coerceAtLeast(0f))
                drawLine(
                    brush = Brush.verticalGradient(
                        colors = listOf(step.accent.copy(alpha = 0.15f), step.accent.copy(alpha = 0.9f)),
                        startY = tetherEnd.y,
                        endY = tetherStart.y
                    ),
                    start = tetherEnd,
                    end = tetherStart,
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                )
                drawCircle(
                    color = step.accent.copy(alpha = spotlightAlpha),
                    radius = 4.dp.toPx(),
                    center = tetherStart
                )
            }
        }

        // 2. Top Floating Header Bar: Guide Title + Always-Available Skip ("Geç") Button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = Color(0xDC131324),
                shape = CircleShape,
                modifier = Modifier.border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = StarGold,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "$guideHeader • ${currentIndex + 1}/${steps.size}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.9.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = Color.White
                    )
                }
            }

            Surface(
                color = Color(0xE61A1A2E),
                shape = CircleShape,
                modifier = Modifier
                    .height(44.dp)
                    .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                    .clip(CircleShape)
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onDismiss()
                    }
                    .testTag("tour_skip_button")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    Text(
                        text = skipLabel,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
            }
        }

        // 3. Floating Glassmorphic Coach Instruction Card (anchored safely above the Bottom Nav Bar)
        Column(
            modifier = Modifier
                .align(if (hasSpotlight) Alignment.BottomCenter else Alignment.Center)
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(
                    start = 20.dp,
                    end = 20.dp,
                    bottom = if (hasSpotlight) 128.dp else 24.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                color = Color(0xF2121222),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 28.dp,
                        shape = RoundedCornerShape(24.dp),
                        ambientColor = step.accent,
                        spotColor = Color.Black
                    )
                    .border(
                        width = 1.4.dp,
                        brush = Brush.linearGradient(
                            listOf(step.accent.copy(alpha = 0.72f), Color.White.copy(alpha = 0.14f))
                        ),
                        shape = RoundedCornerShape(24.dp)
                    )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AnimatedContent(
                        targetState = step,
                        transitionSpec = {
                            (fadeIn(tween(220)) + slideInHorizontally(tween(220)) { it / 12 }) togetherWith
                                (fadeOut(tween(150)) + slideOutHorizontally(tween(150)) { -it / 12 })
                        },
                        label = "coach_step_body"
                    ) { activeStep ->
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            // Icon + Step Badge Row
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(activeStep.accent.copy(alpha = 0.18f))
                                        .border(1.dp, activeStep.accent.copy(alpha = 0.55f), RoundedCornerShape(14.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = activeStep.icon,
                                        contentDescription = null,
                                        tint = activeStep.accent,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = activeStep.badge,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            letterSpacing = 1.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = activeStep.accent
                                    )
                                    Text(
                                        text = activeStep.title,
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                        color = Color.White
                                    )
                                }
                            }

                            Text(
                                text = activeStep.description,
                                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp),
                                color = Color(0xFFD2D2E8)
                            )

                            // Pro Tip Pill
                            Surface(
                                color = Color.White.copy(alpha = 0.06f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(12.dp))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.TipsAndUpdates,
                                        contentDescription = null,
                                        tint = StarGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = activeStep.proTip,
                                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 17.sp),
                                        color = Color(0xFFE6E4F8)
                                    )
                                }
                            }
                        }
                    }

                    // Interactive Step Dots
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        steps.forEachIndexed { idx, sItem ->
                            val selected = idx == currentIndex
                            val dotW by animateDpAsState(
                                targetValue = if (selected) 24.dp else 7.dp,
                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                label = "tour_dot_$idx"
                            )
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 3.dp)
                                    .width(dotW)
                                    .height(7.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) sItem.accent else Color.White.copy(alpha = 0.22f))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        currentIndex = idx
                                    }
                            )
                        }
                    }

                    // Bottom Action Buttons (Back / Next or Final Start + Quick Add)
                    if (isLastStep) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onDismiss()
                                },
                                shape = CircleShape,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("tour_done_button")
                            ) {
                                Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(5.dp))
                                Text(doneLabel, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onFinishAndQuickAdd()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                                shape = CircleShape,
                                modifier = Modifier
                                    .weight(1.35f)
                                    .height(48.dp)
                                    .testTag("tour_finish_quick_add_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(5.dp))
                                Text(addFirstLabel, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (currentIndex > 0) {
                                TextButton(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        currentIndex -= 1
                                    },
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("tour_prev_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = null,
                                        tint = Color(0xFFB4B4D4),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(backLabel, color = Color(0xFFB4B4D4), fontWeight = FontWeight.SemiBold)
                                }
                            } else {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.TouchApp,
                                        contentDescription = null,
                                        tint = step.accent,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = tapTargetHint,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFA0A0C2),
                                        maxLines = 2
                                    )
                                }
                            }

                            Button(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    currentIndex += 1
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                                shape = CircleShape,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("tour_next_button")
                            ) {
                                Text(nextLabel, color = Color.White, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.width(5.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun buildCoachSteps(lang: AppLanguage): List<CoachStep> = listOf(
    CoachStep(
        id = "discover",
        anchorKey = TourAnchorKeys.TAB_DISCOVER,
        targetTab = MainTab.DISCOVER,
        isCircularSpotlight = false,
        accent = ElectricVioletBright,
        icon = Icons.Rounded.Explore,
        badge = when (lang) {
            AppLanguage.TR -> "ADIM 1 • KEŞFET"
            AppLanguage.EN -> "STEP 1 • DISCOVER"
            AppLanguage.DE -> "SCHRITT 1 • ENTDECKEN"
        },
        title = when (lang) {
            AppLanguage.TR -> "Trendler & Zevk Galaksisi"
            AppLanguage.EN -> "Trending & Taste Galaxy"
            AppLanguage.DE -> "Trends & Geschmacks-Galaxie"
        },
        description = when (lang) {
            AppLanguage.TR -> "Oyun, film ve dizileri üstteki sekmelerden filtrele, arkadaş hareketlerini takip et ve 2B Zevk Galaksisi kartına dokunup haritanı keşfet."
            AppLanguage.EN -> "Filter games, movies, and series at the top, follow friend activity, and open your 2D Taste Galaxy map."
            AppLanguage.DE -> "Filtere Spiele, Filme und Serien, verfolge Freunde und öffne deine 2D-Geschmacks-Galaxie."
        },
        proTip = when (lang) {
            AppLanguage.TR -> "İpucu: Herhangi bir postere uzun basarak tek dokunuşla listene veya S-Tier'a ekleyebilirsin!"
            AppLanguage.EN -> "Tip: Long-press any poster card to instantly wishlist or send it straight to S-Tier!"
            AppLanguage.DE -> "Tipp: Halte ein Poster gedrückt, um es sofort zu merken oder ins S-Tier zu senden!"
        }
    ),
    CoachStep(
        id = "search",
        anchorKey = TourAnchorKeys.TAB_SEARCH,
        targetTab = MainTab.SEARCH,
        isCircularSpotlight = false,
        accent = Color(0xFF38BDF8),
        icon = Icons.Rounded.Search,
        badge = when (lang) {
            AppLanguage.TR -> "ADIM 2 • CANLI ARAMA"
            AppLanguage.EN -> "STEP 2 • GLOBAL SEARCH"
            AppLanguage.DE -> "SCHRITT 2 • SUCHE"
        },
        title = when (lang) {
            AppLanguage.TR -> "Binlerce Yapımı Anında Bul"
            AppLanguage.EN -> "Find Thousands of Titles Live"
            AppLanguage.DE -> "Tausende Titel live finden"
        },
        description = when (lang) {
            AppLanguage.TR -> "Katalogda olmayan bir oyun, film veya dizi aradığında canlı veritabanından posteri ve bilgisiyle anında karşına gelir."
            AppLanguage.EN -> "Search any game, movie, or series—live results pull official posters, release years, and metadata instantly."
            AppLanguage.DE -> "Suche nach beliebigen Spielen, Filmen oder Serien – Live-Ergebnisse liefern sofort Poster und Infos."
        },
        proTip = when (lang) {
            AppLanguage.TR -> "İpucu: Detay sayfasında canlı Oyun/İzleme Kronometresini başlatarak süreni otomatik kaydedebilirsin."
            AppLanguage.EN -> "Tip: On any detail page, start the live Play/Watch Timer to automatically log your time."
            AppLanguage.DE -> "Tipp: Starte auf jeder Detailseite den Live-Timer, um deine Zeit automatisch zu erfassen."
        }
    ),
    CoachStep(
        id = "quick_add",
        anchorKey = TourAnchorKeys.QUICK_ADD,
        targetTab = MainTab.DISCOVER,
        isCircularSpotlight = true,
        accent = StarGold,
        icon = Icons.Rounded.Add,
        badge = when (lang) {
            AppLanguage.TR -> "ADIM 3 • HIZLI KAYIT"
            AppLanguage.EN -> "STEP 3 • QUICK LOG"
            AppLanguage.DE -> "SCHRITT 3 • SCHNELL-EINTRAG"
        },
        title = when (lang) {
            AppLanguage.TR -> "5 Saniyede Arşivine Ekle"
            AppLanguage.EN -> "Log Anything in 5 Seconds"
            AppLanguage.DE -> "In 5 Sekunden archivieren"
        },
        description = when (lang) {
            AppLanguage.TR -> "Ortadaki parlayan '+' butonuna hangi ekranda olursan ol dokun; yapımı seç, durumunu işaretle, 10 üzerinden puanla ve kaydet."
            AppLanguage.EN -> "Tap the glowing center '+' button from anywhere to pick a title, set its status, rate it out of 10, and save."
            AppLanguage.DE -> "Tippe überall auf den '+'-Button, wähle einen Titel, Status und deine Bewertung aus 10."
        },
        proTip = when (lang) {
            AppLanguage.TR -> "İpucu: Kaydettiğin her yapım bulutta senkronize olur ve Zevk Galaksine yeni bir yıldız olarak eklenir."
            AppLanguage.EN -> "Tip: Every entry syncs to the cloud and blooms as a new star inside your Taste Galaxy."
            AppLanguage.DE -> "Tipp: Jeder Eintrag wird synchronisiert und erscheint als neuer Stern in deiner Galaxie."
        }
    ),
    CoachStep(
        id = "tier_list",
        anchorKey = TourAnchorKeys.TAB_TIER_LIST,
        targetTab = MainTab.TIER_LIST,
        isCircularSpotlight = false,
        accent = Color(0xFFFF6B7A),
        icon = Icons.Rounded.Layers,
        badge = when (lang) {
            AppLanguage.TR -> "ADIM 4 • TIER STUDIO"
            AppLanguage.EN -> "STEP 4 • TIER STUDIO"
            AppLanguage.DE -> "SCHRITT 4 • TIER-STUDIO"
        },
        title = when (lang) {
            AppLanguage.TR -> "S-D Tier Listeleri Yap & Paylaş"
            AppLanguage.EN -> "Rank S–D Tiers & Export"
            AppLanguage.DE -> "S–D Tier-Listen erstellen"
        },
        description = when (lang) {
            AppLanguage.TR -> "Favori oyun, film veya dizilerini S'den D'ye sırala. Hazır olduğunda sağ üstten 9:16 Hikaye veya 1:1 Kare PNG olarak paylaş."
            AppLanguage.EN -> "Rank your favorites from S down to D, move posters between tiers, and export crisp 9:16 Story or 1:1 Square cards."
            AppLanguage.DE -> "Sortiere Favoriten von S bis D und exportiere sie als 9:16 Story- oder 1:1-Quadrat-Grafik."
        },
        proTip = when (lang) {
            AppLanguage.TR -> "İpucu: Satır başlıklarına dokunarak kendi özel Tier isimlerini ve renklerini düzenleyebilirsin."
            AppLanguage.EN -> "Tip: Tap a tier card to quickly jump it into S, A, B, C, or D—or create multiple themed lists."
            AppLanguage.DE -> "Tipp: Tippe auf eine Karte, um sie blitzschnell zwischen S, A, B, C und D zu verschieben."
        }
    ),
    CoachStep(
        id = "profile",
        anchorKey = TourAnchorKeys.TAB_PROFILE,
        targetTab = MainTab.PROFILE,
        isCircularSpotlight = false,
        accent = Color(0xFF22D3EE),
        icon = Icons.Rounded.Person,
        badge = when (lang) {
            AppLanguage.TR -> "ADIM 5 • PROFİL & GALAKSİ"
            AppLanguage.EN -> "STEP 5 • PROFILE & GALAXY"
            AppLanguage.DE -> "SCHRITT 5 • PROFIL & GALAXIE"
        },
        title = when (lang) {
            AppLanguage.TR -> "İstatistikler, Yıl Özeti & Arkadaşlar"
            AppLanguage.EN -> "Stats, Year Recap & Friends"
            AppLanguage.DE -> "Statistiken, Rückblick & Freunde"
        },
        description = when (lang) {
            AppLanguage.TR -> "Üstteki '2026 Özeti' ve 'Galaksi' haplarıyla özel ekranlara geç; arkadaşlarınla haritalarını üst üste bindirip ortak uyumunu gör."
            AppLanguage.EN -> "Launch your Year Recap or Taste Galaxy from the top pills, inspect your heatmap, and overlay maps with friends."
            AppLanguage.DE -> "Starte den Jahresrückblick oder die Galaxie oben, sieh deine Heatmap und vergleiche dich mit Freunden."
        },
        proTip = when (lang) {
            AppLanguage.TR -> "İpucu: Arkadaşlar sayfasından QR kartını paylaşarak arkadaşlarının keşfetmediğin adalarını görebilirsin!"
            AppLanguage.EN -> "Tip: Share your QR card in Friends to overlay galaxies and uncover their uncharted islands!"
            AppLanguage.DE -> "Tipp: Teile deine QR-Karte unter Freunde, um Galaxien zu überlagern und neue Inseln zu finden!"
        }
    ),
    CoachStep(
        id = "ready",
        anchorKey = null,
        targetTab = MainTab.DISCOVER,
        isCircularSpotlight = false,
        accent = StatusCompleted,
        icon = Icons.Rounded.AutoAwesome,
        badge = when (lang) {
            AppLanguage.TR -> "HAZIRSIN!"
            AppLanguage.EN -> "ALL SET!"
            AppLanguage.DE -> "BEREIT!"
        },
        title = when (lang) {
            AppLanguage.TR -> "Arşivini Kurmaya Başla"
            AppLanguage.EN -> "Start Building Your Archive"
            AppLanguage.DE -> "Starte dein Archiv"
        },
        description = when (lang) {
            AppLanguage.TR -> "Temel her şeyi öğrendin! İstersen hemen ilk oyununu, filmini ya da dizini ekleyebilirsin; rehbere ihtiyacın olursa Keşfet'teki '?' simgesinden veya Ayarlar'dan tekrar açabilirsin."
            AppLanguage.EN -> "You're ready to go! Log your first title right now, or replay this guide anytime from the '?' icon in Discover or Settings."
            AppLanguage.DE -> "Du bist startklar! Füge direkt deinen ersten Titel hinzu oder starte diesen Guide jederzeit über '?' oder Einstellungen neu."
        },
        proTip = when (lang) {
            AppLanguage.TR -> "İstediğin zaman Ayarlar → Hızlı Kullanım Rehberi bölümünden bu turu yeniden başlatabilirsin."
            AppLanguage.EN -> "Replay this walkthrough anytime under Settings → Interactive App Guide."
            AppLanguage.DE -> "Starte diese Tour jederzeit neu unter Einstellungen → Schnellstart-Guide."
        }
    )
)

package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.TravelExplore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CatalogData
import com.example.data.MediaExternalLink
import com.example.data.MediaItem
import com.example.data.MediaLinkKind
import com.example.data.MediaLinksResolver
import com.example.data.MediaType
import com.example.data.SeriesProgressMath
import com.example.data.TrackingStatus
import com.example.data.UserMediaEntry
import com.example.ui.components.AnimatedDrawnCheckmark
import com.example.ui.components.BookmarkRibbonOverlay
import com.example.ui.components.HolographicStyle
import com.example.ui.components.HolographicTiltCard
import com.example.ui.components.InfiniteSpotlightCarousel
import com.example.ui.components.PlatformBrandLogo
import com.example.ui.components.PosterArtwork
import com.example.ui.components.PosterCard
import com.example.ui.components.statusIcon
import com.example.ui.components.trackDetailHeroPoster
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.appStrings
import com.example.ui.i18n.localizedLabel
import com.example.ui.i18n.localizedSingular
import com.example.ui.i18n.localizedTitle
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.LocalArsivimColors
import com.example.ui.theme.StarGold
import com.example.ui.theme.StatusInProgress
import com.example.ui.theme.TierAColor
import com.example.ui.theme.TierBColor
import com.example.ui.theme.TierCColor
import com.example.ui.theme.TierDColor
import com.example.ui.theme.TierSColor
import com.example.ui.theme.parseHexColor
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MediaDetailScreen(
    item: MediaItem,
    userEntry: UserMediaEntry?,
    catalog: List<MediaItem>,
    libraryMap: Map<String, UserMediaEntry>,
    isTimerRunningForThis: Boolean,
    activeTimerSeconds: Long,
    isLoadingSeriesMeta: Boolean = false,
    onEnsureSeriesMetadata: () -> Unit = {},
    onBack: () -> Unit,
    onSaveEntry: (
        status: TrackingStatus,
        rating: Double,
        minutesSpent: Long,
        currentSeason: Long,
        currentEpisode: Long,
        review: String
    ) -> Unit,
    onDeleteEntry: () -> Unit,
    onTogglePlayTimer: () -> Unit,
    onAddToTier: (String) -> Unit,
    onOpenSimilar: (MediaItem) -> Unit,
    onQuickStatusSimilar: (MediaItem, TrackingStatus) -> Unit = { _, _ -> },
    onQuickAddTierSimilar: (MediaItem) -> Unit = {},
    onGuideSignal: ((String) -> Unit)? = null,
    extraBottomPaddingDp: Int = 0
) {
    BackHandler(onBack = onBack)

    LaunchedEffect(item.id, item.type) {
        if (item.type == MediaType.SERIES && item.seasonEpisodeCounts.isEmpty()) {
            onEnsureSeriesMetadata()
        }
    }

    val ext = LocalArsivimColors.current
    val s = appStrings()
    val haptic = LocalHapticFeedback.current
    val ambientColor = remember(item.accentHex) {
        parseHexColor(item.accentHex, ElectricViolet)
    }

    var selectedStatus by remember(item.id, userEntry) {
        mutableStateOf(userEntry?.parsedStatus ?: TrackingStatus.COMPLETED)
    }
    var myRating by remember(item.id, userEntry) {
        mutableDoubleStateOf(userEntry?.rating ?: 0.0)
    }
    var hoursInput by remember(item.id, userEntry) {
        val mins = userEntry?.minutesSpent ?: if (item.type == MediaType.MOVIE) item.defaultRuntimeMinutes.toLong() else 0L
        mutableIntStateOf((mins / 60L).toInt())
    }
    var minutesInput by remember(item.id, userEntry) {
        val mins = userEntry?.minutesSpent ?: if (item.type == MediaType.MOVIE) item.defaultRuntimeMinutes.toLong() else 0L
        mutableIntStateOf((mins % 60L).toInt())
    }
    var seasonInput by remember(item.id, userEntry) {
        mutableIntStateOf((userEntry?.currentSeason ?: 1L).toInt().coerceAtLeast(1))
    }
    var episodeInput by remember(item.id, userEntry) {
        mutableIntStateOf((userEntry?.currentEpisode ?: 0L).toInt().coerceAtLeast(0))
    }

    // Once exact per-season episode counts arrive from TVMaze, keep saved season/episode safely within real bounds
    LaunchedEffect(item.id, item.seasonEpisodeCounts) {
        val counts = item.seasonEpisodeCounts.filter { it > 0 }
        if (counts.isNotEmpty()) {
            val clampedSeason = seasonInput.coerceIn(1, counts.size)
            if (clampedSeason != seasonInput) seasonInput = clampedSeason
            val maxEpInSeason = counts[clampedSeason - 1]
            if (episodeInput > maxEpInSeason) episodeInput = maxEpInSeason
        }
    }

    var movieRewatches by remember(item.id, userEntry) {
        val base = item.defaultRuntimeMinutes.coerceAtLeast(1)
        val count = ((userEntry?.minutesSpent ?: base.toLong()).toInt() / base).coerceAtLeast(1)
        mutableIntStateOf(count)
    }
    var reviewText by remember(item.id, userEntry) {
        mutableStateOf(userEntry?.review ?: "")
    }

    val seriesProgress = remember(
        item.id,
        item.seasonEpisodeCounts,
        item.totalSeasons,
        item.totalEpisodes,
        item.defaultRuntimeMinutes,
        seasonInput,
        episodeInput
    ) {
        SeriesProgressMath.calculate(
            item = item,
            currentSeason = seasonInput,
            currentEpisodeInSeason = episodeInput
        )
    }

    val computedTotalMinutes: Long = when (item.type) {
        MediaType.GAME -> (hoursInput * 60L) + minutesInput.toLong()
        MediaType.MOVIE -> (movieRewatches * item.defaultRuntimeMinutes).toLong()
        MediaType.SERIES -> seriesProgress.totalWatchMinutes
    }

    val similarItems = remember(item, catalog) {
        val exact = item.similarIds.mapNotNull { id -> catalog.firstOrNull { it.id == id } }
        exact.ifEmpty { catalog.filter { it.id != item.id && it.type == item.type }.take(5) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Full-bleed blurred poster backdrop with poster-derived ambient glow
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(430.dp)
        ) {
            PosterArtwork(
                item = item,
                modifier = Modifier
                    .fillMaxSize()
                    .blur(26.dp)
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                ambientColor.copy(alpha = 0.42f),
                                Color.Transparent
                            ),
                            radius = 750f
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color(0x660B0B10),
                            0.55f to MaterialTheme.colorScheme.background.copy(alpha = 0.82f),
                            1.0f to MaterialTheme.colorScheme.background
                        )
                    )
            )
        }

        LazyColumn(
            contentPadding = PaddingValues(bottom = (110 + extraBottomPaddingDp).dp),
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            // Top bar
            item(key = "top_bar") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color(0x9912121B))
                            .border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape)
                            .testTag("detail_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = s.back, tint = Color.White)
                    }

                    if (userEntry != null) {
                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onDeleteEntry()
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color(0x9912121B))
                                .border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape)
                                .testTag("detail_delete_button")
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = s.deleteFromArchive, tint = Color(0xFFFCA5A5))
                        }
                    }
                }
            }

            // Hero Poster + Title + Dual Score Gauge
            item(key = "hero_info") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    val heroPosterShape = RoundedCornerShape(14.dp)
                    HolographicTiltCard(
                        shape = heroPosterShape,
                        cornerRadius = 14.dp,
                        style = HolographicStyle.EDITORIAL_HERO,
                        accentColor = ambientColor,
                        maxTiltDegrees = 10f,
                        foilIntensity = 0.95f,
                        modifier = Modifier
                            .width(126.dp)
                            .aspectRatio(2f / 3f)
                            .trackDetailHeroPoster(item.id)
                            .border(1.5.dp, ambientColor.copy(alpha = 0.65f), heroPosterShape)
                    ) {
                        PosterArtwork(
                            item = item,
                            modifier = Modifier.fillMaxSize()
                        )
                        BookmarkRibbonOverlay(
                            visible = selectedStatus == TrackingStatus.WISHLIST,
                            width = 22.dp,
                            height = 34.dp,
                            contentDesc = TrackingStatus.WISHLIST.localizedLabel(item.type, s),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(end = 8.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Surface(
                            color = Color(0xCC0B0B10),
                            shape = CircleShape,
                            modifier = Modifier.border(1.dp, ambientColor.copy(alpha = 0.65f), CircleShape)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(ambientColor)
                                )
                                Text(
                                    text = "${item.type.localizedSingular(s).uppercase()} • ${item.year}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = item.localizedTitle(s),
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = item.creatorOrStudio,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = item.genres.joinToString(" • "),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Real Official Watch / Play / Buy Links (Steam, PlayStation, Xbox, Netflix, Apple TV+, Max, JustWatch, IMDb, YouTube)
            item(key = "external_links") {
                val context = LocalContext.current
                val platformLinks = remember(item.id, item.externalUrl, item.posterUrl, s.language) {
                    MediaLinksResolver.resolveLinks(item, s.language)
                }
                if (platformLinks.isNotEmpty()) {
                    MediaPlatformLinksSection(
                        mediaType = item.type,
                        links = platformLinks,
                        lang = s.language,
                        onOpenLink = { link ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            runCatching {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(link.url)).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                context.startActivity(intent)
                            }.onFailure {
                                val errMsg = when (s.language) {
                                    AppLanguage.TR -> "Bağlantı açılamadı"
                                    AppLanguage.EN -> "Could not open link"
                                    AppLanguage.DE -> "Link konnte nicht geöffnet werden"
                                }
                                Toast.makeText(context, errMsg, Toast.LENGTH_SHORT).show()
                            }
                        }
                    )
                }
            }

            // Animated Countdown-Style Dual Score Panel
            item(key = "score_rings") {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                        .border(1.dp, ext.borderSubtle, RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ScoreRingGauge(
                                label = "${s.communityLabel} (${item.ratingCountLabel})",
                                score = item.communityRating,
                                ringColor = StarGold
                            )
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(70.dp)
                                    .background(ext.borderSubtle)
                            )
                            ScoreRingGauge(
                                label = s.myRatingLabel,
                                score = myRating,
                                ringColor = ext.accentBright
                            )
                        }

                        Spacer(Modifier.height(16.dp))

                        // Interactive 10-point spring-animated stars
                        Text(
                            text = if (myRating > 0.0) "${s.yourScorePrefix}: ${String.format(Locale.US, "%.1f", myRating)} / 10" else s.tapStarsToRate,
                            style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            for (star in 1..10) {
                                val filled = myRating >= star.toDouble()
                                val scale by animateFloatAsState(
                                    targetValue = if (filled) 1.15f else 0.92f,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessMedium
                                    ),
                                    label = "star_$star"
                                )
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .scale(scale)
                                        .clip(CircleShape)
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            myRating = if (myRating == star.toDouble()) 0.0 else star.toDouble()
                                            onGuideSignal?.invoke("rating")
                                        }
                                        .testTag("rating_star_$star"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (filled) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                        contentDescription = "$star ${s.score}",
                                        tint = if (filled) StarGold else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Status Selector Pills (2x2 grid with 48dp touch height + icons so labels never clip)
            item(key = "status_selector") {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) {
                    Text(s.yourStatus, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                    Spacer(Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        TrackingStatus.entries.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                pair.forEach { st ->
                                    val active = selectedStatus == st
                                    val pillBg by animateColorAsState(
                                        targetValue = if (active) st.color.copy(alpha = 0.20f) else MaterialTheme.colorScheme.surface,
                                        animationSpec = tween(200),
                                        label = "detail_status_bg_${st.name}"
                                    )
                                    Surface(
                                        color = pillBg,
                                        shape = CircleShape,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .border(
                                                width = if (active) 1.5.dp else 1.dp,
                                                color = if (active) st.color else ext.borderSubtle,
                                                shape = CircleShape
                                            )
                                            .clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                selectedStatus = st
                                                onGuideSignal?.invoke("status")
                                            }
                                            .testTag("detail_status_${st.name.lowercase()}")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
                                        ) {
                                            if (st == TrackingStatus.COMPLETED) {
                                                AnimatedDrawnCheckmark(
                                                    checked = active,
                                                    size = 19.dp,
                                                    accentColor = if (active) st.color else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    checkColor = Color(0xFF0B0B10),
                                                    filledDisc = active
                                                )
                                            } else {
                                                Icon(
                                                    imageVector = statusIcon(st),
                                                    contentDescription = null,
                                                    tint = if (active) st.color else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(17.dp)
                                                )
                                            }
                                            Text(
                                                text = st.localizedLabel(item.type, s),
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                                ),
                                                color = if (active) st.color else MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Smart Time Entry Module (Screen 5: Game Picker + Live Stopwatch / Movie Auto / Series Episode Progress)
            item(key = "time_entry") {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                        .border(1.dp, ext.borderSubtle, RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.Schedule, contentDescription = null, tint = ext.accentBright)
                                Text(
                                    text = s.timeTracking,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = "${computedTotalMinutes / 60} ${s.hourShort} ${computedTotalMinutes % 60} ${s.minuteShort}",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = ext.accentBright
                            )
                        }

                        Spacer(Modifier.height(14.dp))

                        when (item.type) {
                            MediaType.GAME -> {
                                // Hours & Minutes steppers + Live "Oynuyorum" Stopwatch
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    NumberStepperBox(
                                        label = s.hoursLabel,
                                        value = hoursInput,
                                        onMinus = {
                                            hoursInput = (hoursInput - 1).coerceAtLeast(0)
                                            onGuideSignal?.invoke("time")
                                        },
                                        onPlus = {
                                            hoursInput = (hoursInput + 1).coerceAtMost(5000)
                                            onGuideSignal?.invoke("time")
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                    NumberStepperBox(
                                        label = s.minutesLabel,
                                        value = minutesInput,
                                        onMinus = {
                                            minutesInput = (minutesInput - 15).coerceAtLeast(0)
                                            onGuideSignal?.invoke("time")
                                        },
                                        onPlus = {
                                            if (minutesInput + 15 >= 60) {
                                                hoursInput += 1
                                                minutesInput = 0
                                            } else {
                                                minutesInput += 15
                                            }
                                            onGuideSignal?.invoke("time")
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                Spacer(Modifier.height(12.dp))

                                val timerText = formatTimer(activeTimerSeconds)
                                val stopSaveLabel = when (s.language) {
                                    AppLanguage.TR -> "${s.playingStopSavePrefix} • $timerText (Durdur & Kaydet)"
                                    AppLanguage.EN -> "${s.playingStopSavePrefix} • $timerText (Stop & Save)"
                                    AppLanguage.DE -> "${s.playingStopSavePrefix} • $timerText (Stopp & Speichern)"
                                }
                                Button(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onTogglePlayTimer()
                                    },
                                    shape = CircleShape,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isTimerRunningForThis) StatusInProgress else ext.elevatedSurface,
                                        contentColor = if (isTimerRunningForThis) Color.White else MaterialTheme.colorScheme.onSurface
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("game_stopwatch_button")
                                ) {
                                    Icon(
                                        imageVector = if (isTimerRunningForThis) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = null
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = if (isTimerRunningForThis) stopSaveLabel else s.startPlayTimer,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }

                            MediaType.MOVIE -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = s.movieRuntimeAuto,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${s.singleWatchLabel}: ${item.defaultRuntimeMinutes} ${s.minuteShort} • ${s.totalWatchesLabel} ${movieRewatches}x",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    NumberStepperBox(
                                        label = s.watchesLabel,
                                        value = movieRewatches,
                                        onMinus = {
                                            movieRewatches = (movieRewatches - 1).coerceAtLeast(1)
                                            onGuideSignal?.invoke("time")
                                        },
                                        onPlus = {
                                            movieRewatches = (movieRewatches + 1).coerceAtMost(50)
                                            onGuideSignal?.invoke("time")
                                        },
                                        modifier = Modifier.width(136.dp)
                                    )
                                }
                            }

                            MediaType.SERIES -> {
                                val avgEpMin = item.defaultRuntimeMinutes.takeIf { it in 5..240 } ?: 45
                                val percentInt = (seriesProgress.progressFraction * 100f).toInt().coerceIn(0, 100)
                                val epUnit = when (s.language) {
                                    AppLanguage.TR -> "bölüm"
                                    AppLanguage.EN -> "ep"
                                    AppLanguage.DE -> "Folgen"
                                }

                                if (isLoadingSeriesMeta) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.padding(bottom = 8.dp)
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(14.dp),
                                            strokeWidth = 2.dp,
                                            color = ext.accentBright
                                        )
                                        Text(
                                            text = when (s.language) {
                                                AppLanguage.TR -> "Gerçek sezon ve bölüm bilgileri alınıyor..."
                                                AppLanguage.EN -> "Fetching real seasons & episodes..."
                                                AppLanguage.DE -> "Staffeln & Folgen werden geladen..."
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val countSummary = if (seriesProgress.knownTotalEpisodes != null) {
                                        "${seriesProgress.totalWatchedEpisodes} / ${seriesProgress.knownTotalEpisodes} $epUnit"
                                    } else {
                                        "${seriesProgress.totalWatchedEpisodes} $epUnit"
                                    }
                                    Text(
                                        text = countSummary,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (seriesProgress.knownTotalEpisodes != null) {
                                        Text(
                                            text = if (s.language == AppLanguage.TR) "%$percentInt" else "$percentInt%",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            color = ext.accentBright
                                        )
                                    }
                                }

                                Spacer(Modifier.height(6.dp))

                                LinearProgressIndicator(
                                    progress = { seriesProgress.progressFraction },
                                    color = ElectricViolet,
                                    trackColor = ext.elevatedSurface,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(CircleShape)
                                )

                                Spacer(Modifier.height(12.dp))

                                val verifiedCounts = item.seasonEpisodeCounts.filter { it > 0 }
                                val seasonStepperLabel = if (seriesProgress.knownTotalSeasons != null) {
                                    "${s.seasonLabel} / ${seriesProgress.knownTotalSeasons}"
                                } else {
                                    s.seasonLabel
                                }
                                val episodeStepperLabel = if (seriesProgress.hasVerifiedSeasonBreakdown) {
                                    "${s.episodeLabel} (S$seasonInput) / ${seriesProgress.maxSelectableEpisodeInSeason}"
                                } else {
                                    "${s.episodeLabel} (S$seasonInput)"
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    NumberStepperBox(
                                        label = seasonStepperLabel,
                                        value = seasonInput,
                                        onMinus = {
                                            val next = (seasonInput - 1).coerceAtLeast(1)
                                            seasonInput = next
                                            verifiedCounts.getOrNull(next - 1)?.let { cap ->
                                                if (episodeInput > cap) episodeInput = cap
                                            }
                                            onGuideSignal?.invoke("time")
                                        },
                                        onPlus = {
                                            val next = (seasonInput + 1).coerceAtMost(seriesProgress.maxSelectableSeason)
                                            seasonInput = next
                                            verifiedCounts.getOrNull(next - 1)?.let { cap ->
                                                if (episodeInput > cap) episodeInput = cap
                                            }
                                            onGuideSignal?.invoke("time")
                                        },
                                        testTagPrefix = "series_season",
                                        modifier = Modifier.weight(1f)
                                    )
                                    NumberStepperBox(
                                        label = episodeStepperLabel,
                                        value = episodeInput,
                                        onMinus = {
                                            episodeInput = (episodeInput - 1).coerceAtLeast(0)
                                            onGuideSignal?.invoke("time")
                                        },
                                        onPlus = {
                                            episodeInput = (episodeInput + 1).coerceAtMost(seriesProgress.maxSelectableEpisodeInSeason)
                                            onGuideSignal?.invoke("time")
                                        },
                                        testTagPrefix = "series_episode",
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                Spacer(Modifier.height(8.dp))

                                val priorRange = when {
                                    seasonInput <= 1 -> null
                                    seasonInput == 2 -> "S1: ${seriesProgress.priorSeasonsEpisodes}"
                                    else -> "S1–S${seasonInput - 1}: ${seriesProgress.priorSeasonsEpisodes}"
                                }
                                val breakdownDetail = if (priorRange != null) {
                                    "$priorRange + S$seasonInput: ${seriesProgress.currentSeasonEpisodes}"
                                } else {
                                    "S1: ${seriesProgress.currentSeasonEpisodes}"
                                }
                                val estimatedSuffix = if (!seriesProgress.hasVerifiedSeasonBreakdown && !isLoadingSeriesMeta) {
                                    when (s.language) {
                                        AppLanguage.TR -> " • tahmini"
                                        AppLanguage.EN -> " • estimated"
                                        AppLanguage.DE -> " • geschätzt"
                                    }
                                } else ""
                                val breakdownLine = when (s.language) {
                                    AppLanguage.TR -> "Toplam ${seriesProgress.totalWatchedEpisodes} bölüm ($breakdownDetail) × $avgEpMin dk$estimatedSuffix"
                                    AppLanguage.EN -> "Total ${seriesProgress.totalWatchedEpisodes} ep ($breakdownDetail) × $avgEpMin min$estimatedSuffix"
                                    AppLanguage.DE -> "Gesamt ${seriesProgress.totalWatchedEpisodes} Folgen ($breakdownDetail) × $avgEpMin Min.$estimatedSuffix"
                                }
                                Text(
                                    text = breakdownLine,
                                    style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                if (verifiedCounts.isNotEmpty()) {
                                    val lastSeason = verifiedCounts.size
                                    val lastSeasonEps = verifiedCounts.last()
                                    val alreadyFinished = seasonInput == lastSeason && episodeInput == lastSeasonEps
                                    if (!alreadyFinished) {
                                        Spacer(Modifier.height(10.dp))
                                        Surface(
                                            color = ElectricViolet.copy(alpha = 0.14f),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .border(1.dp, ElectricViolet.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                                                .clickable {
                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    seasonInput = lastSeason
                                                    episodeInput = lastSeasonEps
                                                    selectedStatus = TrackingStatus.COMPLETED
                                                    onGuideSignal?.invoke("time")
                                                    onGuideSignal?.invoke("status")
                                                }
                                                .testTag("series_mark_all_watched_button")
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(horizontal = 14.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.DoneAll,
                                                    contentDescription = null,
                                                    tint = ext.accentBright,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                val markAllLabel = when (s.language) {
                                                    AppLanguage.TR -> "Tümünü Bitir (S$lastSeason • B$lastSeasonEps)"
                                                    AppLanguage.EN -> "Mark All Watched (S$lastSeason • E$lastSeasonEps)"
                                                    AppLanguage.DE -> "Alles gesehen (S$lastSeason • F$lastSeasonEps)"
                                                }
                                                Text(
                                                    text = markAllLabel,
                                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                                    color = ext.accentBright,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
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

            // Short Personal Review + Save CTA
            item(key = "review_and_save") {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) {
                    OutlinedTextField(
                        value = reviewText,
                        onValueChange = { if (it.length <= 600) reviewText = it },
                        label = { Text(s.reviewLabel) },
                        placeholder = { Text(s.reviewPlaceholder) },
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedBorderColor = ElectricViolet,
                            unfocusedBorderColor = ext.borderSubtle
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(12.dp))

                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onSaveEntry(
                                selectedStatus,
                                myRating,
                                computedTotalMinutes,
                                seasonInput.toLong(),
                                episodeInput.toLong(),
                                reviewText
                            )
                        },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("detail_save_entry_button")
                    ) {
                        Text(
                            text = if (userEntry != null) s.updateArchive else s.saveToArchive,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }
            }

            // Quick "Tier'a Ekle" Row
            item(key = "tier_quick_add") {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                        .border(1.dp, ext.borderSubtle, RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Layers, contentDescription = null, tint = ext.accentBright)
                            Text(s.quickAddToTier, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        }
                        Spacer(Modifier.height(10.dp))
                        val tiers = listOf(
                            "S" to TierSColor,
                            "A" to TierAColor,
                            "B" to TierBColor,
                            "C" to TierCColor,
                            "D" to TierDColor
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            tiers.forEach { (label, color) ->
                                Surface(
                                    color = color.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .border(1.dp, color.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onAddToTier(label)
                                        }
                                        .testTag("detail_add_tier_$label")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = color
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Synopsis
            item(key = "synopsis") {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                    Text(s.synopsisTitle, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = item.synopsisTr,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Friends Ratings Stack
            if (item.friendRatings.isNotEmpty()) {
                item(key = "friend_ratings") {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 10.dp)
                            .border(1.dp, ext.borderSubtle, RoundedCornerShape(16.dp))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(s.friendsRatingsTitle, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                // Overlapping Avatar Stack
                                Box(modifier = Modifier.height(30.dp)) {
                                    item.friendRatings.take(3).forEachIndexed { i, fr ->
                                        val c = parseHexColor(CatalogData.avatarPaletteHex[fr.avatarIndex % CatalogData.avatarPaletteHex.size])
                                        Box(
                                            modifier = Modifier
                                                .offset(x = (-i * 16).dp)
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(c)
                                                .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(fr.name.take(1), style = MaterialTheme.typography.labelSmall, color = Color.White)
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            item.friendRatings.forEach { fr ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(fr.name, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                        Text("\"${fr.shortNote}\"", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Surface(color = ElectricViolet.copy(alpha = 0.16f), shape = RoundedCornerShape(8.dp)) {
                                        Text(
                                            text = "★ ${String.format(Locale.US, "%.1f", fr.rating)}",
                                            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                            color = ext.accentBright,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Similar Content Carousel
            if (similarItems.isNotEmpty()) {
                item(key = "similar") {
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = s.similarContentTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                    Spacer(Modifier.height(4.dp))
                    InfiniteSpotlightCarousel(
                        items = similarItems,
                        cardWidth = 132.dp,
                        pageSpacing = 12.dp,
                        cornerRadius = 12.dp,
                        glowColorFor = { parseHexColor(it.accentHex) }
                    ) { sim, _, cardMod ->
                        PosterCard(
                            item = sim,
                            userEntry = libraryMap[sim.id],
                            onClick = { onOpenSimilar(sim) },
                            onQuickStatus = { st -> onQuickStatusSimilar(sim, st) },
                            onQuickRate = { onOpenSimilar(sim) },
                            onQuickAddTier = { onQuickAddTierSimilar(sim) },
                            modifier = cardMod
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MediaPlatformLinksSection(
    mediaType: MediaType,
    links: List<MediaExternalLink>,
    lang: AppLanguage,
    onOpenLink: (MediaExternalLink) -> Unit
) {
    val ext = LocalArsivimColors.current
    val sectionTitle = when (mediaType) {
        MediaType.GAME -> when (lang) {
            AppLanguage.TR -> "Satın Al & Oyna"
            AppLanguage.EN -> "Buy & Play"
            AppLanguage.DE -> "Kaufen & Spielen"
        }
        MediaType.MOVIE, MediaType.SERIES -> when (lang) {
            AppLanguage.TR -> "İzle & Satın Al"
            AppLanguage.EN -> "Watch & Buy"
            AppLanguage.DE -> "Ansehen & Kaufen"
        }
    }
    val sectionSubtitle = when (lang) {
        AppLanguage.TR -> "Resmî mağaza, yayın ve fragman bağlantıları"
        AppLanguage.EN -> "Official store, streaming & trailer links"
        AppLanguage.DE -> "Offizielle Store-, Stream- & Trailer-Links"
    }
    val directTag = when (lang) {
        AppLanguage.TR -> "DOĞRUDAN"
        AppLanguage.EN -> "DIRECT"
        AppLanguage.DE -> "DIREKT"
    }

    val primaryLink = links.first()
    val secondaryLinks = links.drop(1)

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp)
            .border(1.dp, ext.borderSubtle, RoundedCornerShape(16.dp))
            .testTag("detail_platform_links_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = sectionTitle,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = sectionSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Primary Spotlight Link (Direct Steam / Netflix / Apple TV+ / Max / JustWatch)
            val primaryBrand = parseHexColor(primaryLink.brandHex)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                primaryBrand.copy(alpha = if (ext.isDark) 0.26f else 0.16f),
                                primaryBrand.copy(alpha = if (ext.isDark) 0.10f else 0.06f)
                            )
                        )
                    )
                    .border(
                        width = 1.2.dp,
                        color = primaryBrand.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(14.dp)
                    )
                    .clickable { onOpenLink(primaryLink) }
                    .padding(horizontal = 14.dp)
                    .testTag("external_link_${primaryLink.id}"),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PlatformBrandLogo(
                        platform = primaryLink.platform,
                        size = 40.dp
                    )

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = primaryLink.platformName,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (primaryLink.isDirectPage) {
                                Surface(
                                    color = primaryBrand.copy(alpha = 0.22f),
                                    shape = CircleShape
                                ) {
                                    Text(
                                        text = directTag,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 0.6.sp
                                        ),
                                        color = if (ext.isDark) Color.White else primaryBrand,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = "${primaryLink.actionLabel} • ${primaryLink.domainLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = primaryLink.actionLabel,
                        tint = primaryBrand,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            // Secondary links in clean 2-column rows (min 56dp height for effortless 48dp+ touch targets)
            if (secondaryLinks.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    secondaryLinks.chunked(2).forEach { rowLinks ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowLinks.forEach { link ->
                                val brand = parseHexColor(link.brandHex)
                                Surface(
                                    color = ext.elevatedSurface,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(58.dp)
                                        .border(1.dp, brand.copy(alpha = 0.34f), RoundedCornerShape(12.dp))
                                        .clickable { onOpenLink(link) }
                                        .testTag("external_link_${link.id}")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                                    ) {
                                        PlatformBrandLogo(
                                            platform = link.platform,
                                            size = 34.dp
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = link.platformName,
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = link.actionLabel,
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                            contentDescription = link.actionLabel,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(14.dp)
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
}

@Composable
private fun ScoreRingGauge(
    label: String,
    score: Double,
    ringColor: Color
) {
    val ext = LocalArsivimColors.current
    val trackColor = if (ext.isDark) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.08f)
    val sweep by animateFloatAsState(
        targetValue = ((score / 10.0).toFloat().coerceIn(0f, 1f)) * 360f,
        animationSpec = tween(durationMillis = 550),
        label = "score_sweep"
    )
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier.size(84.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
                drawArc(
                    color = trackColor,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = stroke
                )
                drawArc(
                    color = ringColor,
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    style = stroke
                )
            }
            Text(
                text = if (score > 0.0) String.format(Locale.US, "%.1f", score) else "—",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum"
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun NumberStepperBox(
    label: String,
    value: Int,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    modifier: Modifier = Modifier,
    testTagPrefix: String? = null
) {
    val ext = LocalArsivimColors.current
    val haptic = LocalHapticFeedback.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(ext.elevatedSurface)
            .border(1.dp, ext.borderSubtle, RoundedCornerShape(14.dp))
            .padding(horizontal = 6.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(4.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onMinus()
                },
                modifier = Modifier
                    .size(48.dp)
                    .then(if (testTagPrefix != null) Modifier.testTag("${testTagPrefix}_minus") else Modifier)
            ) {
                Icon(Icons.Rounded.Remove, contentDescription = "$label -", modifier = Modifier.size(18.dp))
            }
            Text(
                text = "$value",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum"
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            IconButton(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onPlus()
                },
                modifier = Modifier
                    .size(48.dp)
                    .then(if (testTagPrefix != null) Modifier.testTag("${testTagPrefix}_plus") else Modifier)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "$label +", modifier = Modifier.size(18.dp))
            }
        }
    }
}

private fun formatTimer(totalSeconds: Long): String {
    val hrs = totalSeconds / 3600
    val mins = (totalSeconds % 3600) / 60
    val secs = totalSeconds % 60
    return if (hrs > 0) String.format(Locale.US, "%02d:%02d:%02d", hrs, mins, secs)
    else String.format(Locale.US, "%02d:%02d", mins, secs)
}

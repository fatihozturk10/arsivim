package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ActivityDoc
import com.example.data.CatalogData
import com.example.data.DiscoverCurationEngine
import com.example.data.LiveDiscoverFeed
import com.example.data.MediaItem
import com.example.data.MediaType
import com.example.data.TrackingStatus
import com.example.data.UserMediaEntry
import com.example.ui.components.BookmarkRibbonOverlay
import com.example.ui.components.HolographicStyle
import com.example.ui.components.HolographicTiltCard
import com.example.ui.components.InfiniteSpotlightCarousel
import com.example.ui.components.LocalPosterMorphController
import com.example.ui.components.PosterArtwork
import com.example.ui.components.PosterCard
import com.example.ui.components.trackPosterMorphSource
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.appStrings
import com.example.ui.i18n.localizedLabel
import com.example.ui.i18n.localizedSingular
import com.example.ui.i18n.localizedTitle
import com.example.ui.i18n.localizedVerb
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ElectricVioletBright
import com.example.ui.theme.LocalArsivimColors
import com.example.ui.theme.StarGold
import com.example.ui.theme.parseHexColor
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.absoluteValue
import kotlin.math.roundToInt

enum class DiscoverFilter(val labelTr: String) {
    ALL("Tümü"),
    GAME("Oyun"),
    MOVIE("Film"),
    SERIES("Dizi")
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DiscoverScreen(
    catalog: List<MediaItem>,
    upcomingReleases: List<CatalogData.UpcomingRelease> = CatalogData.upcomingReleases,
    liveFeed: LiveDiscoverFeed = LiveDiscoverFeed(),
    isRefreshingFeed: Boolean = false,
    libraryMap: Map<String, UserMediaEntry>,
    activities: List<ActivityDoc>,
    listState: LazyListState,
    onRefreshFeed: () -> Unit = {},
    onOpenSearch: () -> Unit,
    onOpenFriends: () -> Unit,
    onOpenVersusTournament: (MediaType?) -> Unit = {},
    onStartGuide: () -> Unit = {},
    onOpenMedia: (MediaItem) -> Unit,
    onQuickStatus: (MediaItem, TrackingStatus) -> Unit,
    onQuickAddTier: (MediaItem) -> Unit
) {
    val ext = LocalArsivimColors.current
    val s = appStrings()
    val haptic = LocalHapticFeedback.current
    var selectedFilter by remember { mutableStateOf(DiscoverFilter.ALL) }

    val curated = remember(catalog, liveFeed, libraryMap, selectedFilter, s.language) {
        DiscoverCurationEngine.buildShelves(
            catalog = catalog,
            liveFeed = liveFeed,
            libraryMap = libraryMap,
            filter = selectedFilter,
            lang = s.language
        )
    }

    val heroItems = curated.heroItems
    val editorsPick = curated.editorsPick
    val upcomingFiltered = remember(selectedFilter, upcomingReleases) {
        val nowMs = System.currentTimeMillis()
        val sorted = upcomingReleases.sortedWith(
            compareBy<CatalogData.UpcomingRelease>(
                { rel ->
                    when {
                        rel.remainingMillis(nowMs)?.let { it > 0L } == true -> 0
                        rel.exactReleaseEpochMillis == null -> 1
                        else -> 2
                    }
                },
                { rel -> rel.exactReleaseEpochMillis ?: Long.MAX_VALUE },
                { rel -> rel.releaseYear }
            )
        )
        val matching = when (selectedFilter) {
            DiscoverFilter.ALL -> sorted
            DiscoverFilter.GAME -> sorted.filter { it.item.type == MediaType.GAME }
            DiscoverFilter.MOVIE -> sorted.filter { it.item.type == MediaType.MOVIE }
            DiscoverFilter.SERIES -> sorted.filter { it.item.type == MediaType.SERIES }
        }
        matching.ifEmpty { sorted }
    }

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(bottom = 116.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Sticky-feel Glass Search Header + Segment Control
        item(key = "header") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = s.tabDiscover,
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (curated.liveSyncedCount > 0) Color(0xFF10B981) else ElectricVioletBright)
                            )
                            val liveStatusText = when (s.language) {
                                AppLanguage.TR -> if (curated.liveSyncedCount > 0) {
                                    "Canlı • ${catalog.size} yapım (${curated.liveSyncedCount} güncel akış)"
                                } else {
                                    "${catalog.size} yapım • Kürasyonlu katalog"
                                }
                                AppLanguage.EN -> if (curated.liveSyncedCount > 0) {
                                    "Live • ${catalog.size} titles (${curated.liveSyncedCount} real-time)"
                                } else {
                                    "${catalog.size} titles • Curated catalog"
                                }
                                AppLanguage.DE -> if (curated.liveSyncedCount > 0) {
                                    "Live • ${catalog.size} Titel (${curated.liveSyncedCount} aktuell)"
                                } else {
                                    "${catalog.size} Titel • Kuratierter Katalog"
                                }
                            }
                            Text(
                                text = liveStatusText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val refreshDesc = when (s.language) {
                            AppLanguage.TR -> "Canlı akışı yenile"
                            AppLanguage.EN -> "Refresh live feed"
                            AppLanguage.DE -> "Live-Feed aktualisieren"
                        }
                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onRefreshFeed()
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(ext.elevatedSurface)
                                .border(1.dp, ext.borderSubtle, CircleShape)
                                .testTag("discover_refresh_live_button")
                        ) {
                            if (isRefreshingFeed) {
                                CircularProgressIndicator(
                                    strokeWidth = 2.dp,
                                    color = ext.accentBright,
                                    modifier = Modifier.size(18.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = refreshDesc,
                                    tint = Color(0xFF10B981)
                                )
                            }
                        }
                        val guideDesc = when (s.language) {
                            AppLanguage.TR -> "Kullanım Rehberi"
                            AppLanguage.EN -> "App Guide"
                            AppLanguage.DE -> "App-Guide"
                        }
                        IconButton(
                            onClick = onStartGuide,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(ext.elevatedSurface)
                                .border(1.dp, ext.borderSubtle, CircleShape)
                                .testTag("discover_guide_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                                contentDescription = guideDesc,
                                tint = ext.accentBright
                            )
                        }
                        IconButton(
                            onClick = onOpenFriends,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(ext.elevatedSurface)
                                .border(1.dp, ext.borderSubtle, CircleShape)
                                .testTag("discover_friends_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Group,
                                contentDescription = s.friendsTitle,
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Glass search trigger bar
                Surface(
                    color = ext.elevatedSurface,
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .border(1.dp, ext.borderSubtle, CircleShape)
                        .clickable(onClick = onOpenSearch)
                        .testTag("discover_search_bar")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = s.tabSearch,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = s.discoverSearchPlaceholder,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Segmented Control (42dp touch height + animated state + haptic)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .background(ext.elevatedSurface)
                        .border(1.dp, ext.borderSubtle, CircleShape)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    DiscoverFilter.entries.forEach { filter ->
                        val active = filter == selectedFilter
                        val pillBg by animateColorAsState(
                            targetValue = if (active) ElectricViolet else Color.Transparent,
                            animationSpec = tween(220),
                            label = "segment_bg"
                        )
                        val textTint by animateColorAsState(
                            targetValue = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            animationSpec = tween(220),
                            label = "segment_text"
                        )
                        val filterLabel = when (filter) {
                            DiscoverFilter.ALL -> s.all
                            DiscoverFilter.GAME -> s.gameSingular
                            DiscoverFilter.MOVIE -> s.movieSingular
                            DiscoverFilter.SERIES -> s.seriesSingular
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .clip(CircleShape)
                                .background(pillBg)
                                .clickable {
                                    if (!active) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        selectedFilter = filter
                                    }
                                }
                                .testTag("discover_segment_${filter.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = filterLabel,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = textTint,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Auto-Advancing Infinite Parallax Hero Pager with Story-Style Progress Bar
        item(key = "hero") {
            if (heroItems.isNotEmpty()) {
                val loopEnabled = heroItems.size > 1
                val heroTotalPages = if (loopEnabled) 10_000 else 1
                val heroStartPage = if (loopEnabled) {
                    val mid = 5_000
                    mid - (mid % heroItems.size)
                } else 0
                key(heroItems.size, heroItems.firstOrNull()?.id) {
                    val pagerState = rememberPagerState(
                        initialPage = heroStartPage,
                        pageCount = { heroTotalPages }
                    )
                    val scope = rememberCoroutineScope()
                    val heroProgress = remember { Animatable(0f) }
                    val isHeroDragged by pagerState.interactionSource.collectIsDraggedAsState()
                    var isHeroTouched by remember { mutableStateOf(false) }
                    var lastProgressPage by remember { mutableStateOf(heroStartPage) }
                    val isHeroPaused = isHeroDragged || isHeroTouched

                    if (loopEnabled) {
                        LaunchedEffect(pagerState.currentPage, isHeroPaused) {
                            if (lastProgressPage != pagerState.currentPage) {
                                lastProgressPage = pagerState.currentPage
                                heroProgress.snapTo(0f)
                            }
                            if (isHeroPaused) return@LaunchedEffect

                            val totalDurationMs = 4_600
                            val remainingFraction = (1f - heroProgress.value).coerceIn(0f, 1f)
                            val remainingMs = (remainingFraction * totalDurationMs).roundToInt().coerceAtLeast(80)

                            heroProgress.animateTo(
                                targetValue = 1f,
                                animationSpec = tween(durationMillis = remainingMs, easing = LinearEasing)
                            )
                            if (isActive && !isHeroPaused) {
                                val nextPage = (pagerState.currentPage + 1).coerceAtMost(heroTotalPages - 1)
                                pagerState.animateScrollToPage(
                                    page = nextPage,
                                    animationSpec = tween(durationMillis = 680, easing = FastOutSlowInEasing)
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .padding(top = 6.dp)
                            .pointerInput(loopEnabled) {
                                if (!loopEnabled) return@pointerInput
                                awaitPointerEventScope {
                                    while (true) {
                                        val event = awaitPointerEvent(PointerEventPass.Initial)
                                        val anyPressed = event.changes.any { it.pressed }
                                        if (isHeroTouched != anyPressed) {
                                            isHeroTouched = anyPressed
                                        }
                                    }
                                }
                            }
                    ) {
                        HorizontalPager(
                            state = pagerState,
                            contentPadding = PaddingValues(horizontal = 24.dp),
                            pageSpacing = 14.dp,
                            beyondViewportPageCount = 1,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("discover_hero_pager")
                        ) { page ->
                            val actualIdx = if (loopEnabled) page % heroItems.size else 0
                            val item = heroItems[actualIdx]
                            val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue
                            FeaturedHeroCard(
                                item = item,
                                userEntry = libraryMap[item.id],
                                pageOffset = pageOffset,
                                onClick = { onOpenMedia(item) },
                                onWishlist = { onQuickStatus(item, TrackingStatus.WISHLIST) }
                            )
                        }

                        Spacer(Modifier.height(12.dp))
                        // Story-style live filling progress indicators synced modulo heroItems.size
                        val activeHeroIdx = if (loopEnabled) pagerState.currentPage % heroItems.size else 0
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("hero_story_indicators"),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            repeat(heroItems.size) { i ->
                                val isSelected = activeHeroIdx == i
                                val pillWidth by animateDpAsState(
                                    targetValue = if (isSelected) 42.dp else 7.dp,
                                    animationSpec = tween(260),
                                    label = "hero_dot_w"
                                )
                                Box(
                                    modifier = Modifier
                                        .padding(horizontal = 3.5.dp)
                                        .width(pillWidth)
                                        .height(6.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isSelected) {
                                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.24f)
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.26f)
                                            }
                                        )
                                        .clickable(enabled = loopEnabled && !isSelected) {
                                            val delta = i - activeHeroIdx
                                            val targetPage = (pagerState.currentPage + delta)
                                                .coerceIn(0, heroTotalPages - 1)
                                            scope.launch {
                                                pagerState.animateScrollToPage(
                                                    page = targetPage,
                                                    animationSpec = tween(480, easing = FastOutSlowInEasing)
                                                )
                                            }
                                        }
                                ) {
                                    if (isSelected) {
                                        val fillFraction = if (loopEnabled) heroProgress.value.coerceIn(0f, 1f) else 1f
                                        Box(
                                            modifier = Modifier
                                                .fillMaxHeight()
                                                .fillMaxWidth(fillFraction)
                                                .clip(CircleShape)
                                                .background(
                                                    Brush.horizontalGradient(
                                                        listOf(
                                                            ElectricViolet,
                                                            ElectricVioletBright,
                                                            Color(0xFF22D3EE)
                                                        )
                                                    )
                                                )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Versus Tournament Mode Entry Banner
        item(key = "versus_tournament_banner") {
            val activeMediaType = when (selectedFilter) {
                DiscoverFilter.ALL -> null
                DiscoverFilter.GAME -> MediaType.GAME
                DiscoverFilter.MOVIE -> MediaType.MOVIE
                DiscoverFilter.SERIES -> MediaType.SERIES
            }
            val badge = when (s.language) {
                AppLanguage.TR -> "TURNUVA MODU • VS"
                AppLanguage.EN -> "TOURNAMENT MODE • VS"
                AppLanguage.DE -> "TURNIERMODUS • VS"
            }
            val headline = when (s.language) {
                AppLanguage.TR -> "Bire Bir Kapışma Başlat"
                AppLanguage.EN -> "Start a 1v1 Versus Tournament"
                AppLanguage.DE -> "1-gegen-1 Turnier starten"
            }
            val desc = when (s.language) {
                AppLanguage.TR -> "Favorilerini ikişer ikişer seç; gerçek sıralaman ve Tier List'in otomatik çıksın."
                AppLanguage.EN -> "Pick favorites in head-to-head rounds to generate your true Tier List automatically."
                AppLanguage.DE -> "Wähle Favoriten im 1-gegen-1 und erstelle automatisch deine Tier List."
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                ElectricViolet.copy(alpha = if (ext.isDark) 0.22f else 0.12f),
                                MaterialTheme.colorScheme.surface,
                                StarGold.copy(alpha = if (ext.isDark) 0.16f else 0.10f)
                            )
                        )
                    )
                    .border(
                        1.dp,
                        Brush.linearGradient(
                            listOf(
                                ElectricViolet.copy(alpha = 0.55f),
                                StarGold.copy(alpha = 0.55f)
                            )
                        ),
                        RoundedCornerShape(18.dp)
                    )
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenVersusTournament(activeMediaType)
                    }
                    .padding(16.dp)
                    .testTag("discover_open_versus_card")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.2.sp
                            ),
                            color = StarGold
                        )
                        Text(
                            text = headline,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = desc,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(ElectricViolet, StarGold)
                                )
                            )
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = "VS",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

        // Section A: Auto-Gliding "Günün Seçkisi" (Editor's Picks Cinema Marquee)
        if (editorsPick.isNotEmpty()) {
            item(key = "section_editors_pick") {
                Spacer(Modifier.height(18.dp))
                EditorsPickMarqueeSection(
                    items = editorsPick,
                    libraryMap = libraryMap,
                    onOpenMedia = onOpenMedia,
                    onQuickStatus = onQuickStatus,
                    onQuickAddTier = onQuickAddTier
                )
            }
        }

        // Section B: Upcoming Releases Live Countdown Carousel
        if (upcomingFiltered.isNotEmpty()) {
            item(key = "section_upcoming_countdown") {
                Spacer(Modifier.height(24.dp))
                UpcomingCountdownSection(
                    releases = upcomingFiltered,
                    libraryMap = libraryMap,
                    onOpenMedia = onOpenMedia,
                    onQuickWishlist = { item -> onQuickStatus(item, TrackingStatus.WISHLIST) }
                )
            }
        }

        // Section 1: Live & Trending Now (Steam, Apple iTunes Top Movies & TVMaze Live)
        if (curated.liveTrendingShelf.items.isNotEmpty()) {
            item(key = "section_live_trending") {
                Spacer(Modifier.height(24.dp))
                SnappingPosterCarousel(
                    title = curated.liveTrendingShelf.title,
                    subtitle = curated.liveTrendingShelf.subtitle,
                    items = curated.liveTrendingShelf.items,
                    libraryMap = libraryMap,
                    isLiveBadge = curated.liveTrendingShelf.isLiveBadge,
                    onOpenMedia = onOpenMedia,
                    onQuickStatus = onQuickStatus,
                    onQuickAddTier = onQuickAddTier
                )
            }
        }

        // Sections 2..N: Non-Repeating Realistic Thematic Genre Shelves
        curated.thematicShelves.forEach { shelf ->
            item(key = "thematic_${shelf.id}") {
                Spacer(Modifier.height(26.dp))
                SnappingPosterCarousel(
                    title = shelf.title,
                    subtitle = shelf.subtitle,
                    items = shelf.items,
                    libraryMap = libraryMap,
                    isLiveBadge = shelf.isLiveBadge,
                    onOpenMedia = onOpenMedia,
                    onQuickStatus = onQuickStatus,
                    onQuickAddTier = onQuickAddTier
                )
            }
        }

        // Section 4: Friends Activity
        item(key = "section_activity") {
            Spacer(Modifier.height(26.dp))
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = s.friendsActivityTitle,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = s.friendsActivitySub,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = s.all,
                        style = MaterialTheme.typography.labelLarge,
                        color = ext.accentBright,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onOpenFriends)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
                Spacer(Modifier.height(12.dp))

                val displayActs = activities.ifEmpty { CatalogData.starterActivitySeeds }.take(8)
                InfiniteSpotlightCarousel(
                    items = displayActs,
                    cardWidth = 264.dp,
                    pageSpacing = 12.dp,
                    cornerRadius = 16.dp,
                    glowColorFor = { act ->
                        parseHexColor(
                            CatalogData.avatarPaletteHex[act.actorAvatarIndex.toInt().coerceIn(0, CatalogData.avatarPaletteHex.lastIndex)]
                        )
                    }
                ) { act, _, cardMod ->
                    ActivityFeedCard(
                        activity = act,
                        onClick = {
                            catalog.firstOrNull { it.id == act.mediaId }?.let(onOpenMedia)
                        },
                        modifier = cardMod
                    )
                }
            }
        }

        // Final Section: Personalized For You (Genre Affinity + Unseen Priority)
        if (curated.forYouShelf.items.isNotEmpty()) {
            item(key = "section_for_you") {
                Spacer(Modifier.height(26.dp))
                SnappingPosterCarousel(
                    title = curated.forYouShelf.title,
                    subtitle = curated.forYouShelf.subtitle,
                    items = curated.forYouShelf.items,
                    libraryMap = libraryMap,
                    onOpenMedia = onOpenMedia,
                    onQuickStatus = onQuickStatus,
                    onQuickAddTier = onQuickAddTier
                )
            }
        }
    }
}

@Composable
private fun FeaturedHeroCard(
    item: MediaItem,
    userEntry: UserMediaEntry?,
    pageOffset: Float,
    onClick: () -> Unit,
    onWishlist: () -> Unit
) {
    val s = appStrings()
    val haptic = LocalHapticFeedback.current
    val morph = LocalPosterMorphController.current
    val accent = parseHexColor(item.accentHex)
    val focus = (1f - pageOffset.coerceIn(0f, 1f)).coerceIn(0f, 1f)
    val scale = 0.93f + (focus * 0.09f)
    val cardShape = RoundedCornerShape(20.dp)
    val morphSlotKey = remember(item.id) { "hero_${item.id}" }

    val openWithMorph: () -> Unit = {
        morph.prepareOpen(item = item, slotKey = morphSlotKey, sourceCornerRadiusDp = 20f)
        onClick()
    }

    HolographicTiltCard(
        shape = cardShape,
        cornerRadius = 20.dp,
        style = HolographicStyle.EDITORIAL_HERO,
        accentColor = accent,
        maxTiltDegrees = 7.5f,
        foilIntensity = (0.30f + focus * 0.70f),
        enabled = focus > 0.35f,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .drawBehind {
                if (focus > 0.08f) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                accent.copy(alpha = 0.30f * focus),
                                ElectricVioletBright.copy(alpha = 0.14f * focus),
                                Color.Transparent
                            ),
                            center = Offset(size.width / 2f, size.height / 2f),
                            radius = size.maxDimension * 0.62f
                        ),
                        radius = size.maxDimension * 0.62f,
                        center = Offset(size.width / 2f, size.height / 2f)
                    )
                }
            }
            .height(344.dp)
            .trackPosterMorphSource(morphSlotKey)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = 0.80f + (focus * 0.20f)
            }
            .shadow(
                elevation = (8f + focus * 14f).dp,
                shape = cardShape,
                ambientColor = accent.copy(alpha = 0.55f),
                spotColor = accent.copy(alpha = 0.55f)
            )
            .border(
                width = (1.dp + (0.8f * focus).dp),
                brush = Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = 0.45f * focus),
                        accent.copy(alpha = 0.78f),
                        ElectricVioletBright.copy(alpha = 0.60f * focus)
                    )
                ),
                shape = cardShape
            )
            .clickable(onClick = openWithMorph)
            .testTag("hero_card_${item.id}")
    ) {
        PosterArtwork(
            item = item,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = pageOffset * 48f
                }
        )

        // Atmospheric ambient glow + bottom editorial scrim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0x420B0B10),
                        0.36f to Color.Transparent,
                        0.64f to Color(0xCC0B0B10),
                        1.0f to Color(0xFA0B0B10)
                    )
                )
        )

        val isHeroWishlisted = userEntry?.parsedStatus == TrackingStatus.WISHLIST
        val heroTopEndPad by animateDpAsState(
            targetValue = if (isHeroWishlisted) 48.dp else 16.dp,
            animationSpec = tween(240),
            label = "hero_ribbon_pad"
        )

        BookmarkRibbonOverlay(
            visible = isHeroWishlisted,
            width = 26.dp,
            height = 40.dp,
            contentDesc = s.inWishlist,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 14.dp)
        )

        // Top tags (contrast-safe glass pill with glowing accent dot)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 16.dp, bottom = 16.dp, end = heroTopEndPad)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = Color(0xC80B0B10),
                shape = CircleShape,
                modifier = Modifier.border(1.dp, accent.copy(alpha = 0.65f), CircleShape)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(accent)
                    )
                    Text(
                        text = "${s.featuredTag} • ${item.type.localizedSingular(s).uppercase()}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
            }

            Surface(
                color = Color(0xBF0B0B10),
                shape = CircleShape,
                modifier = Modifier.border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = StarGold, modifier = Modifier.size(14.dp))
                    Text(
                        text = String.format(Locale.US, "%.1f", item.communityRating),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                }
            }
        }

        // Bottom Editorial Details & Actions
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomStart)
                .padding(18.dp)
        ) {
            Text(
                text = item.localizedTitle(s),
                style = MaterialTheme.typography.headlineLarge.copy(fontSize = 26.sp),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${item.year} • ${item.genres.take(2).joinToString(" / ")} • ${item.creatorOrStudio}",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFC4C4D8),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(14.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        openWithMorph()
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                    modifier = Modifier.height(44.dp)
                ) {
                    Text(
                        text = if (userEntry != null) userEntry.parsedStatus.localizedLabel(item.type, s) else s.inspectAndRate,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                val isWishlisted = userEntry?.parsedStatus == TrackingStatus.WISHLIST
                Surface(
                    color = if (isWishlisted) TrackingStatus.WISHLIST.color.copy(alpha = 0.30f) else Color(0xB3161622),
                    shape = CircleShape,
                    modifier = Modifier
                        .height(44.dp)
                        .border(
                            1.dp,
                            if (isWishlisted) TrackingStatus.WISHLIST.color else Color.White.copy(alpha = 0.22f),
                            CircleShape
                        )
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onWishlist()
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 15.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (isWishlisted) Icons.Rounded.Check else Icons.Rounded.BookmarkAdd,
                            contentDescription = s.addToList,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (isWishlisted) s.inWishlist else s.addToList,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SnappingPosterCarousel(
    title: String,
    subtitle: String,
    items: List<MediaItem>,
    libraryMap: Map<String, UserMediaEntry>,
    isLiveBadge: Boolean = false,
    onOpenMedia: (MediaItem) -> Unit,
    onQuickStatus: (MediaItem, TrackingStatus) -> Unit,
    onQuickAddTier: (MediaItem) -> Unit
) {
    val s = appStrings()
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (isLiveBadge) {
                val liveLabel = when (s.language) {
                    AppLanguage.TR -> "CANLI"
                    AppLanguage.EN -> "LIVE"
                    AppLanguage.DE -> "LIVE"
                }
                Spacer(Modifier.width(8.dp))
                Surface(
                    color = Color(0xFF10B981).copy(alpha = 0.14f),
                    shape = CircleShape,
                    modifier = Modifier.border(1.dp, Color(0xFF10B981).copy(alpha = 0.55f), CircleShape)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF10B981))
                        )
                        Text(
                            text = liveLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.7.sp
                            ),
                            color = Color(0xFF10B981)
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(4.dp))

        InfiniteSpotlightCarousel(
            items = items,
            cardWidth = 146.dp,
            pageSpacing = 14.dp,
            cornerRadius = 12.dp,
            glowColorFor = { parseHexColor(it.accentHex) }
        ) { item, _, cardMod ->
            PosterCard(
                item = item,
                userEntry = libraryMap[item.id],
                onClick = { onOpenMedia(item) },
                onQuickStatus = { st -> onQuickStatus(item, st) },
                onQuickRate = { onOpenMedia(item) },
                onQuickAddTier = { onQuickAddTier(item) },
                modifier = cardMod
            )
        }
    }
}

@Composable
private fun ActivityFeedCard(
    activity: ActivityDoc,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalArsivimColors.current
    val s = appStrings()
    val avatarColor = parseHexColor(
        CatalogData.avatarPaletteHex[activity.actorAvatarIndex.toInt().coerceIn(0, CatalogData.avatarPaletteHex.lastIndex)]
    )

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .border(1.dp, ext.borderSubtle, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(avatarColor.copy(alpha = 0.25f))
                        .border(1.2.dp, avatarColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = activity.actorName.take(1).uppercase(),
                        style = MaterialTheme.typography.titleSmall,
                        color = avatarColor
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = activity.actorName,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${activity.mediaTitle} • ${activity.parsedAction.localizedVerb(s)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (activity.rating > 0.0) {
                    Surface(
                        color = ElectricViolet.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(Icons.Rounded.Star, contentDescription = null, tint = StarGold, modifier = Modifier.size(12.dp))
                            Text(
                                text = String.format(Locale.US, "%.1f", activity.rating),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
            if (activity.comment.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "\"${activity.comment}\"",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun EditorsPickMarqueeSection(
    items: List<MediaItem>,
    libraryMap: Map<String, UserMediaEntry>,
    onOpenMedia: (MediaItem) -> Unit,
    onQuickStatus: (MediaItem, TrackingStatus) -> Unit,
    onQuickAddTier: (MediaItem) -> Unit
) {
    val s = appStrings()
    val lang = s.language
    val title = when (lang) {
        AppLanguage.TR -> "Günün Seçkisi"
        AppLanguage.EN -> "Today's Selection"
        AppLanguage.DE -> "Auswahl des Tages"
    }
    val subtitle = when (lang) {
        AppLanguage.TR -> "Editörün seçtikleri • Kendi kendine süzülen vitrin"
        AppLanguage.EN -> "Editor's picks • Smooth auto-gliding showcase"
        AppLanguage.DE -> "Redaktionstipps • Sanft gleitendes Schaufenster"
    }
    val liveBadge = when (lang) {
        AppLanguage.TR -> "EDİTÖRÜN SEÇİMİ"
        AppLanguage.EN -> "EDITOR'S PICK"
        AppLanguage.DE -> "REDAKTION"
    }

    val pulseTransition = rememberInfiniteTransition(label = "editors_pulse")
    val dotAlpha by pulseTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(950, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "editors_dot_alpha"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("discover_editors_pick_section")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(10.dp))
            Surface(
                color = ElectricViolet.copy(alpha = 0.16f),
                shape = CircleShape,
                modifier = Modifier.border(
                    1.dp,
                    Brush.horizontalGradient(listOf(ElectricVioletBright.copy(alpha = 0.7f), Color(0xFF22D3EE).copy(alpha = 0.7f))),
                    CircleShape
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = Color(0xFF22D3EE).copy(alpha = dotAlpha),
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = liveBadge,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.6.sp
                        ),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }
        Spacer(Modifier.height(4.dp))

        InfiniteSpotlightCarousel(
            items = items,
            cardWidth = 152.dp,
            pageSpacing = 14.dp,
            cornerRadius = 14.dp,
            autoGlide = true,
            autoGlideSpeedDpPerSec = 28f,
            glowColorFor = { parseHexColor(it.accentHex) }
        ) { item, _, cardMod ->
            PosterCard(
                item = item,
                userEntry = libraryMap[item.id],
                onClick = { onOpenMedia(item) },
                onQuickStatus = { st -> onQuickStatus(item, st) },
                onQuickRate = { onOpenMedia(item) },
                onQuickAddTier = { onQuickAddTier(item) },
                modifier = cardMod
            )
        }
    }
}

@Composable
private fun UpcomingCountdownSection(
    releases: List<CatalogData.UpcomingRelease>,
    libraryMap: Map<String, UserMediaEntry>,
    onOpenMedia: (MediaItem) -> Unit,
    onQuickWishlist: (MediaItem) -> Unit
) {
    val s = appStrings()
    val lang = s.language
    val title = when (lang) {
        AppLanguage.TR -> "Yakında Çıkacaklar"
        AppLanguage.EN -> "Coming Soon"
        AppLanguage.DE -> "Demnächst"
    }
    val subtitle = when (lang) {
        AppLanguage.TR -> "Çıkışına gün sayılan büyük yapımlar • Canlı geri sayım"
        AppLanguage.EN -> "Anticipated premieres with live countdown timers"
        AppLanguage.DE -> "Erwartete Releases mit Live-Countdown"
    }
    val liveTag = when (lang) {
        AppLanguage.TR -> "CANLI SAYAÇ"
        AppLanguage.EN -> "LIVE TIMER"
        AppLanguage.DE -> "LIVE-TIMER"
    }

    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (isActive) {
            delay(1_000L)
            nowMillis = System.currentTimeMillis()
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "countdown_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "countdown_pulse_scale"
    )
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "countdown_pulse_alpha"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("discover_upcoming_countdown_section")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(10.dp))
            Surface(
                color = Color(0xFFFF4D8D).copy(alpha = 0.16f),
                shape = CircleShape,
                modifier = Modifier.border(1.dp, Color(0xFFFF4D8D).copy(alpha = 0.65f), CircleShape)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .graphicsLayer {
                                scaleX = pulseScale
                                scaleY = pulseScale
                                alpha = pulseAlpha
                            }
                            .clip(CircleShape)
                            .background(Color(0xFFFF4D8D))
                    )
                    Text(
                        text = liveTag,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.6.sp
                        ),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }
        Spacer(Modifier.height(4.dp))

        InfiniteSpotlightCarousel(
            items = releases,
            cardWidth = 182.dp,
            pageSpacing = 14.dp,
            cornerRadius = 18.dp,
            glowColorFor = { parseHexColor(it.item.accentHex) }
        ) { release, focus, cardMod ->
            UpcomingCountdownCard(
                release = release,
                nowMillis = nowMillis,
                pulseAlpha = pulseAlpha,
                focus = focus,
                isWishlisted = libraryMap[release.item.id]?.parsedStatus == TrackingStatus.WISHLIST,
                onClick = { onOpenMedia(release.item) },
                onToggleReminder = { onQuickWishlist(release.item) },
                modifier = cardMod
            )
        }
    }
}

@Composable
private fun UpcomingCountdownCard(
    release: CatalogData.UpcomingRelease,
    nowMillis: Long,
    pulseAlpha: Float,
    focus: Float,
    isWishlisted: Boolean,
    onClick: () -> Unit,
    onToggleReminder: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = appStrings()
    val haptic = LocalHapticFeedback.current
    val accent = parseHexColor(release.item.accentHex)
    val cardShape = RoundedCornerShape(18.dp)

    val remainingMs = release.remainingMillis(nowMillis)
    val alreadyReleased = release.isAlreadyReleased(nowMillis)
    val totalRemainingSecs = (remainingMs ?: 0L) / 1_000L
    val exactDays = (totalRemainingSecs / 86_400L).toInt()
    val hours = ((totalRemainingSecs % 86_400L) / 3_600L).toInt()
    val minutes = ((totalRemainingSecs % 3_600L) / 60L).toInt()
    val seconds = (totalRemainingSecs % 60L).toInt()

    val releaseDateLabel = when (s.language) {
        AppLanguage.TR -> release.releaseLabelTr
        AppLanguage.EN -> release.releaseLabelEn
        AppLanguage.DE -> release.releaseLabelDe
    }

    val statusBadgeLabel = when {
        alreadyReleased -> when (s.language) {
            AppLanguage.TR -> "YAYINDA"
            AppLanguage.EN -> "OUT NOW"
            AppLanguage.DE -> "JETZT DA"
        }
        remainingMs != null && remainingMs > 0L -> when {
            exactDays == 0 -> when (s.language) {
                AppLanguage.TR -> "Bugün çıkıyor!"
                AppLanguage.EN -> "Out today!"
                AppLanguage.DE -> "Heute!"
            }
            else -> when (s.language) {
                AppLanguage.TR -> "$exactDays gün kaldı"
                AppLanguage.EN -> "$exactDays days left"
                AppLanguage.DE -> "Noch $exactDays Tage"
            }
        }
        else -> when (s.language) {
            AppLanguage.TR -> "${release.releaseYear} • BEKLENİYOR"
            AppLanguage.EN -> "COMING ${release.releaseYear}"
            AppLanguage.DE -> "AB ${release.releaseYear}"
        }
    }

    val subClockText = when {
        alreadyReleased -> releaseDateLabel
        remainingMs != null && remainingMs > 0L ->
            String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
        else -> when (s.language) {
            AppLanguage.TR -> "TARİH BEKLENİYOR"
            AppLanguage.EN -> "DATE TBA"
            AppLanguage.DE -> "TERMIN OFFEN"
        }
    }

    val badgeDotColor = when {
        alreadyReleased -> Color(0xFF10B981)
        remainingMs != null -> accent
        else -> Color(0xFFD9B36C)
    }

    val hypeLabel = when (s.language) {
        AppLanguage.TR -> release.hypeTagTr
        AppLanguage.EN -> release.hypeTagEn
        AppLanguage.DE -> release.hypeTagDe
    }
    val remindLabel = when (s.language) {
        AppLanguage.TR -> if (isWishlisted) "Listede" else "Hatırlat"
        AppLanguage.EN -> if (isWishlisted) "Saved" else "Remind Me"
        AppLanguage.DE -> if (isWishlisted) "Gemerkt" else "Erinnern"
    }

    val morph = LocalPosterMorphController.current
    val upcomingSlotKey = remember(release.item.id) { "upcoming_${release.item.id}" }

    Box(
        modifier = modifier
            .height(266.dp)
            .trackPosterMorphSource(upcomingSlotKey)
            .clip(cardShape)
            .clickable {
                morph.prepareOpen(item = release.item, slotKey = upcomingSlotKey, sourceCornerRadiusDp = 18f)
                onClick()
            }
            .testTag("upcoming_countdown_card_${release.item.id}")
    ) {
        PosterArtwork(
            item = release.item,
            modifier = Modifier.fillMaxSize()
        )

        // Atmospheric top & bottom readability gradient
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0x88090910),
                        0.32f to Color(0x18090910),
                        0.58f to Color(0xC8090910),
                        1.0f to Color(0xFA090910)
                    )
                )
        )

        BookmarkRibbonOverlay(
            visible = isWishlisted,
            width = 20.dp,
            height = 32.dp,
            contentDesc = remindLabel,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 10.dp)
        )

        // Real calendar countdown pill + live ticking HH:MM:SS clock (or honest TBA/Released badge)
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                color = Color(0xDF0B0B14),
                shape = CircleShape,
                modifier = Modifier
                    .shadow(
                        elevation = (4f + focus * 10f).dp,
                        shape = CircleShape,
                        ambientColor = badgeDotColor,
                        spotColor = badgeDotColor
                    )
                    .border(
                        width = (1.1f + focus * 0.6f).dp,
                        brush = Brush.horizontalGradient(
                            listOf(badgeDotColor, Color.White.copy(alpha = 0.85f), badgeDotColor)
                        ),
                        shape = CircleShape
                    )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .graphicsLayer { alpha = if (remainingMs != null && !alreadyReleased) pulseAlpha else 1f }
                            .clip(CircleShape)
                            .background(badgeDotColor)
                    )
                    Text(
                        text = statusBadgeLabel,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.2.sp
                        ),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Surface(
                color = Color(0xB80B0B14),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.border(
                    1.dp,
                    badgeDotColor.copy(alpha = 0.35f + focus * 0.45f),
                    RoundedCornerShape(8.dp)
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = badgeDotColor,
                        modifier = Modifier.size(11.dp)
                    )
                    Text(
                        text = subClockText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            letterSpacing = 0.6.sp
                        ),
                        color = Color.White.copy(alpha = 0.92f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Bottom info + Reminder / Wishlist button
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "$hypeLabel • ${release.item.type.localizedSingular(s).uppercase()}",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 9.5.sp,
                    letterSpacing = 0.7.sp
                ),
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = release.item.localizedTitle(s),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 19.sp
                ),
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "$releaseDateLabel • ${release.item.creatorOrStudio}",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFC5C7DC),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(4.dp))

            Surface(
                color = if (isWishlisted) TrackingStatus.WISHLIST.color.copy(alpha = 0.32f) else accent.copy(alpha = 0.24f),
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .border(
                        1.dp,
                        if (isWishlisted) TrackingStatus.WISHLIST.color else accent.copy(alpha = 0.75f),
                        CircleShape
                    )
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleReminder()
                    }
                    .testTag("upcoming_remind_btn_${release.item.id}")
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isWishlisted) Icons.Rounded.Check else Icons.Rounded.NotificationsActive,
                        contentDescription = remindLabel,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = remindLabel,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

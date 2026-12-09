package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ActivityDoc
import com.example.data.CatalogData
import com.example.data.MediaItem
import com.example.data.MediaType
import com.example.data.TrackingStatus
import com.example.data.UserMediaEntry
import com.example.ui.components.PosterArtwork
import com.example.ui.components.PosterCard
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
import java.util.Locale
import kotlin.math.absoluteValue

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
    libraryMap: Map<String, UserMediaEntry>,
    activities: List<ActivityDoc>,
    listState: LazyListState,
    onOpenSearch: () -> Unit,
    onOpenFriends: () -> Unit,
    onOpenGalaxy: () -> Unit = {},
    onStartGuide: () -> Unit = {},
    onOpenMedia: (MediaItem) -> Unit,
    onQuickStatus: (MediaItem, TrackingStatus) -> Unit,
    onQuickAddTier: (MediaItem) -> Unit
) {
    val ext = LocalArsivimColors.current
    val s = appStrings()
    val haptic = LocalHapticFeedback.current
    var selectedFilter by remember { mutableStateOf(DiscoverFilter.ALL) }

    val filteredCatalog = remember(catalog, selectedFilter) {
        when (selectedFilter) {
            DiscoverFilter.ALL -> catalog
            DiscoverFilter.GAME -> catalog.filter { it.type == MediaType.GAME }
            DiscoverFilter.MOVIE -> catalog.filter { it.type == MediaType.MOVIE }
            DiscoverFilter.SERIES -> catalog.filter { it.type == MediaType.SERIES }
        }
    }

    val heroItems = remember(filteredCatalog) {
        filteredCatalog.filter { it.featuredHero }.ifEmpty { filteredCatalog.take(4) }
    }
    val trending = remember(filteredCatalog) { filteredCatalog.sortedBy { it.trendingRank } }
    val topGames = remember(catalog) { catalog.filter { it.type == MediaType.GAME }.sortedByDescending { it.communityRating } }
    val topWatched = remember(catalog) { catalog.filter { it.type != MediaType.GAME }.sortedByDescending { it.communityRating } }
    val forYou = remember(filteredCatalog, libraryMap) {
        val trackedIds = libraryMap.keys
        filteredCatalog.filterNot { it.id in trackedIds }.ifEmpty { filteredCatalog }.reversed()
    }

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(bottom = 116.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Sticky-feel Glass Search Header + Segment Control with subtle atmospheric glow
        item(key = "header") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            0f to ElectricViolet.copy(alpha = if (ext.isDark) 0.14f else 0.08f),
                            1f to Color.Transparent
                        )
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = s.tabDiscover,
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = s.discoverSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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

        // Featured Parallax Hero Pager
        item(key = "hero") {
            if (heroItems.isNotEmpty()) {
                val pagerState = rememberPagerState(pageCount = { heroItems.size })
                Column(modifier = Modifier.padding(top = 6.dp)) {
                    HorizontalPager(
                        state = pagerState,
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        pageSpacing = 14.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) { page ->
                        val item = heroItems[page]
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
                    // Animated pill page indicators
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(heroItems.size) { i ->
                            val isSelected = pagerState.currentPage == i
                            val dotWidth by animateDpAsState(
                                targetValue = if (isSelected) 24.dp else 6.dp,
                                animationSpec = tween(240),
                                label = "hero_dot_w"
                            )
                            val dotColor by animateColorAsState(
                                targetValue = if (isSelected) ElectricViolet else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.28f),
                                animationSpec = tween(240),
                                label = "hero_dot_c"
                            )
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 3.dp)
                                    .width(dotWidth)
                                    .height(6.dp)
                                    .clip(CircleShape)
                                    .background(dotColor)
                            )
                        }
                    }
                }
            }
        }

        // Taste Galaxy Spotlight Banner
        item(key = "discover_taste_galaxy_banner") {
            val lang = s.language
            val badgeText = when (lang) {
                AppLanguage.TR -> "YENİ • ZEVK GALAKSİSİ"
                AppLanguage.EN -> "NEW • TASTE GALAXY"
                AppLanguage.DE -> "NEU • GESCHMACKS-GALAXIE"
            }
            val headlineText = when (lang) {
                AppLanguage.TR -> "Arşivin 2B Yıldız Haritası"
                AppLanguage.EN -> "Your Archive in 2D Star Space"
                AppLanguage.DE -> "Dein Archiv als 2D-Sternenkarte"
            }
            val subText = when (lang) {
                AppLanguage.TR -> "Ton × Tempo haritanı arkadaşlarınla üst üste bindir, keşfetmediğin adaları gör ve paylaş."
                AppLanguage.EN -> "Overlay your Tone × Pace map with friends to uncover uncharted islands & share."
                AppLanguage.DE -> "Überlagere deine Ton × Tempo-Karte mit Freunden & entdecke neue Inseln."
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF0A0919), Color(0xFF1B1445), Color(0xFF092238))
                        )
                    )
                    .border(1.dp, Color(0xFF8B6EFF).copy(alpha = 0.44f), RoundedCornerShape(20.dp))
                    .clickable(onClick = onOpenGalaxy)
                    .padding(16.dp)
                    .testTag("discover_open_galaxy_card")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.1.sp
                            ),
                            color = Color(0xFF5EEAD4)
                        )
                        Text(
                            text = headlineText,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White
                        )
                        Text(
                            text = subText,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFC6CAE8),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    // Miniature live Taste Galaxy star-map preview
                    Box(
                        modifier = Modifier
                            .size(66.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF06060F))
                            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(16.dp))
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
                            val w = size.width
                            val h = size.height
                            drawCircle(
                                brush = Brush.radialGradient(
                                    listOf(Color(0xFF8B6EFF).copy(alpha = 0.45f), Color.Transparent),
                                    center = Offset(w * 0.34f, h * 0.44f),
                                    radius = w * 0.42f
                                ),
                                radius = w * 0.42f,
                                center = Offset(w * 0.34f, h * 0.44f)
                            )
                            drawCircle(
                                brush = Brush.radialGradient(
                                    listOf(Color(0xFF22D3EE).copy(alpha = 0.42f), Color.Transparent),
                                    center = Offset(w * 0.72f, h * 0.56f),
                                    radius = w * 0.38f
                                ),
                                radius = w * 0.38f,
                                center = Offset(w * 0.72f, h * 0.56f)
                            )
                            drawLine(Color(0x778B6EFF), Offset(w * 0.20f, h * 0.30f), Offset(w * 0.48f, h * 0.52f), strokeWidth = 1.dp.toPx())
                            drawLine(Color(0x88FFC857), Offset(w * 0.48f, h * 0.52f), Offset(w * 0.32f, h * 0.72f), strokeWidth = 1.dp.toPx())
                            drawLine(Color(0x8822D3EE), Offset(w * 0.48f, h * 0.52f), Offset(w * 0.78f, h * 0.32f), strokeWidth = 1.dp.toPx())
                            drawLine(Color(0x8822D3EE), Offset(w * 0.78f, h * 0.32f), Offset(w * 0.80f, h * 0.72f), strokeWidth = 1.dp.toPx())

                            drawCircle(Color(0xFF8B6EFF), radius = 2.6.dp.toPx(), center = Offset(w * 0.20f, h * 0.30f))
                            drawCircle(Color(0xFF8B6EFF), radius = 2.2.dp.toPx(), center = Offset(w * 0.32f, h * 0.72f))
                            drawCircle(StarGold, radius = 3.4.dp.toPx(), center = Offset(w * 0.48f, h * 0.52f))
                            drawCircle(Color.White, radius = 1.4.dp.toPx(), center = Offset(w * 0.48f, h * 0.52f))
                            drawCircle(Color(0xFF22D3EE), radius = 2.8.dp.toPx(), center = Offset(w * 0.78f, h * 0.32f))
                            drawCircle(Color(0xFF22D3EE), radius = 2.3.dp.toPx(), center = Offset(w * 0.80f, h * 0.72f))
                        }
                    }
                }
            }
        }

        // Section 1: Trending
        item(key = "section_trending") {
            Spacer(Modifier.height(22.dp))
            SnappingPosterCarousel(
                title = s.trendingNowTitle,
                subtitle = s.trendingNowSub,
                items = trending,
                libraryMap = libraryMap,
                onOpenMedia = onOpenMedia,
                onQuickStatus = onQuickStatus,
                onQuickAddTier = onQuickAddTier
            )
        }

        // Section 2: Most Played
        if (selectedFilter == DiscoverFilter.ALL || selectedFilter == DiscoverFilter.GAME) {
            item(key = "section_games") {
                Spacer(Modifier.height(26.dp))
                SnappingPosterCarousel(
                    title = s.mostPlayedTitle,
                    subtitle = s.mostPlayedSub,
                    items = topGames,
                    libraryMap = libraryMap,
                    onOpenMedia = onOpenMedia,
                    onQuickStatus = onQuickStatus,
                    onQuickAddTier = onQuickAddTier
                )
            }
        }

        // Section 3: Most Watched
        if (selectedFilter != DiscoverFilter.GAME) {
            item(key = "section_watched") {
                Spacer(Modifier.height(26.dp))
                SnappingPosterCarousel(
                    title = s.mostWatchedTitle,
                    subtitle = s.mostWatchedSub,
                    items = topWatched,
                    libraryMap = libraryMap,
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

                val displayActs = activities.ifEmpty { CatalogData.starterActivitySeeds }
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(displayActs.take(8), key = { it.id.ifBlank { "${it.actorName}_${it.mediaId}" } }) { act ->
                        ActivityFeedCard(
                            activity = act,
                            onClick = {
                                catalog.firstOrNull { it.id == act.mediaId }?.let(onOpenMedia)
                            }
                        )
                    }
                }
            }
        }

        // Section 5: For You
        item(key = "section_for_you") {
            Spacer(Modifier.height(26.dp))
            SnappingPosterCarousel(
                title = s.forYouTitle,
                subtitle = s.forYouSub,
                items = forYou,
                libraryMap = libraryMap,
                onOpenMedia = onOpenMedia,
                onQuickStatus = onQuickStatus,
                onQuickAddTier = onQuickAddTier
            )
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
    val accent = parseHexColor(item.accentHex)
    val scale = 1f - (pageOffset * 0.04f).coerceIn(0f, 0.08f)
    val cardShape = RoundedCornerShape(20.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(348.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = 14.dp,
                shape = cardShape,
                ambientColor = accent.copy(alpha = 0.45f),
                spotColor = accent.copy(alpha = 0.45f)
            )
            .clip(cardShape)
            .border(1.dp, accent.copy(alpha = 0.48f), cardShape)
            .clickable(onClick = onClick)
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

        // Top tags (contrast-safe glass pill with glowing accent dot)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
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
                        onClick()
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SnappingPosterCarousel(
    title: String,
    subtitle: String,
    items: List<MediaItem>,
    libraryMap: Map<String, UserMediaEntry>,
    onOpenMedia: (MediaItem) -> Unit,
    onQuickStatus: (MediaItem, TrackingStatus) -> Unit,
    onQuickAddTier: (MediaItem) -> Unit
) {
    val rowState = rememberLazyListState()
    val snapBehavior = rememberSnapFlingBehavior(lazyListState = rowState)

    Column(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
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
        Spacer(Modifier.height(12.dp))

        LazyRow(
            state = rowState,
            flingBehavior = snapBehavior,
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items, key = { it.id }) { item ->
                PosterCard(
                    item = item,
                    userEntry = libraryMap[item.id],
                    onClick = { onOpenMedia(item) },
                    onQuickStatus = { st -> onQuickStatus(item, st) },
                    onQuickRate = { onOpenMedia(item) },
                    onQuickAddTier = { onQuickAddTier(item) },
                    modifier = Modifier.width(142.dp)
                )
            }
        }
    }
}

@Composable
private fun ActivityFeedCard(
    activity: ActivityDoc,
    onClick: () -> Unit
) {
    val ext = LocalArsivimColors.current
    val s = appStrings()
    val avatarColor = parseHexColor(
        CatalogData.avatarPaletteHex[activity.actorAvatarIndex.toInt().coerceIn(0, CatalogData.avatarPaletteHex.lastIndex)]
    )

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .width(268.dp)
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

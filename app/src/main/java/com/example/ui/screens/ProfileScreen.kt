package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CatalogData
import com.example.data.MediaItem
import com.example.data.MediaType
import com.example.data.TierListDoc
import com.example.data.TrackingStatus
import com.example.data.UserMediaEntry
import com.example.data.UserProfile
import com.example.ui.StatsSummary
import com.example.ui.components.PosterArtwork
import com.example.ui.components.PosterCard
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.appStrings
import com.example.ui.i18n.localizedTitle
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.LocalArsivimColors
import com.example.ui.theme.StarGold
import com.example.ui.theme.parseHexColor
import java.util.Locale

enum class ProfileTab(val labelTr: String) {
    GAMES("Oyunlar"),
    MOVIES("Filmler"),
    SERIES("Diziler"),
    TIER_LISTS("Tier Listeler"),
    STATS("İstatistik")
}

@Composable
fun ProfileScreen(
    profile: UserProfile,
    library: List<UserMediaEntry>,
    tierLists: List<TierListDoc>,
    catalog: List<MediaItem>,
    stats: StatsSummary,
    friendCount: Int,
    listState: LazyListState,
    onOpenFriends: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenYearRecap: () -> Unit,
    onOpenGalaxy: () -> Unit = {},
    onOpenMedia: (MediaItem) -> Unit,
    onOpenTierTab: () -> Unit,
    onQuickStatus: (MediaItem, TrackingStatus) -> Unit = { _, _ -> },
    onQuickAddTier: (MediaItem) -> Unit = {},
    onUpdateProfile: (displayName: String, username: String, bio: String, avatarIndex: Long, favoriteIds: List<String>) -> Unit
) {
    val ext = LocalArsivimColors.current
    val s = appStrings()
    val haptic = LocalHapticFeedback.current
    var selectedTab by remember { mutableStateOf(ProfileTab.GAMES) }
    var showEditDialog by remember { mutableStateOf(false) }

    val catalogById = remember(catalog) { catalog.associateBy { it.id } }
    val libraryByMediaId = remember(library) { library.associateBy { it.mediaId } }
    val avatarColor = parseHexColor(
        CatalogData.avatarPaletteHex[profile.avatarIndex.toInt().coerceIn(0, CatalogData.avatarPaletteHex.lastIndex)]
    )

    val favItems = remember(profile.favoriteItemIds, catalogById) {
        val explicit = profile.favoriteItemIds.mapNotNull { catalogById[it] }
        if (explicit.size >= 4) explicit.take(4)
        else (explicit + catalog.filterNot { it.id in profile.favoriteItemIds }).take(4)
    }

    val animGameHours by animateIntAsState(targetValue = stats.gameHours, animationSpec = tween(700), label = "game_hrs")
    val animMovieHours by animateIntAsState(targetValue = stats.movieHours, animationSpec = tween(700), label = "movie_hrs")
    val animSeriesHours by animateIntAsState(targetValue = stats.seriesHours, animationSpec = tween(700), label = "series_hrs")

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(bottom = 120.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Cinematic Profile Header
        item(key = "profile_header") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                avatarColor.copy(alpha = 0.24f),
                                MaterialTheme.colorScheme.background
                            )
                        )
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Top action bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = ElectricViolet.copy(alpha = if (ext.isDark) 0.18f else 0.12f),
                                shape = CircleShape,
                                modifier = Modifier
                                    .border(1.dp, ext.accentBright.copy(alpha = 0.45f), CircleShape)
                                    .clickable(onClick = onOpenYearRecap)
                                    .testTag("profile_year_recap_pill")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = ext.accentBright, modifier = Modifier.size(15.dp))
                                    Text(
                                        text = s.yearRecapPill,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = ext.accentBright
                                    )
                                }
                            }

                            val galaxyPillLabel = when (s.language) {
                                AppLanguage.TR -> "Galaksi"
                                AppLanguage.EN -> "Galaxy"
                                AppLanguage.DE -> "Galaxie"
                            }
                            Surface(
                                color = Color(0xFF22D3EE).copy(alpha = if (ext.isDark) 0.16f else 0.12f),
                                shape = CircleShape,
                                modifier = Modifier
                                    .border(1.dp, Color(0xFF22D3EE).copy(alpha = 0.5f), CircleShape)
                                    .clickable(onClick = onOpenGalaxy)
                                    .testTag("profile_galaxy_pill")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.Explore,
                                        contentDescription = galaxyPillLabel,
                                        tint = if (ext.isDark) Color(0xFF22D3EE) else Color(0xFF0E7490),
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = galaxyPillLabel,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (ext.isDark) Color(0xFF67E8F9) else Color(0xFF0E7490)
                                    )
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconButton(
                                onClick = onOpenFriends,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(ext.elevatedSurface)
                                    .border(1.dp, ext.borderSubtle, CircleShape)
                                    .testTag("profile_friends_button")
                            ) {
                                Icon(Icons.Rounded.Group, contentDescription = s.friendsTitle, tint = MaterialTheme.colorScheme.onBackground)
                            }
                            IconButton(
                                onClick = onOpenSettings,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(ext.elevatedSurface)
                                    .border(1.dp, ext.borderSubtle, CircleShape)
                                    .testTag("profile_settings_button")
                            ) {
                                Icon(Icons.Rounded.Settings, contentDescription = s.settingsTitle, tint = MaterialTheme.colorScheme.onBackground)
                            }
                        }
                    }

                    Spacer(Modifier.height(18.dp))

                    // Avatar + Identity
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(listOf(avatarColor, ElectricViolet))
                                )
                                .border(2.5.dp, Color.White.copy(alpha = 0.4f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = profile.displayName.take(1).uppercase(),
                                style = MaterialTheme.typography.displaySmall,
                                color = Color.White
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = profile.displayName,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (profile.proSubscriber) {
                                    Surface(color = StarGold, shape = CircleShape) {
                                        Text(
                                            text = "PRO",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = Color(0xFF0B0B10),
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "@${profile.username} • $friendCount ${s.friendsWord}",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = ext.accentBright
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = profile.bio.ifBlank { s.defaultBio },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        IconButton(
                            onClick = { showEditDialog = true },
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(ext.elevatedSurface)
                                .border(1.dp, ext.borderSubtle, CircleShape)
                                .testTag("profile_edit_button")
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = s.editProfileTitle, modifier = Modifier.size(18.dp))
                        }
                    }

                    Spacer(Modifier.height(18.dp))

                    // Big Tabular-Nums Hour Counters with icons & top accent bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        BigHourStatTile(
                            value = "$animGameHours ${s.hourShort}",
                            label = s.gameSingular.lowercase(),
                            accent = ext.accentBright,
                            icon = Icons.Rounded.SportsEsports,
                            modifier = Modifier.weight(1f)
                        )
                        BigHourStatTile(
                            value = "$animMovieHours ${s.hourShort}",
                            label = s.movieSingular.lowercase(),
                            accent = Color(0xFF0284C7),
                            icon = Icons.Rounded.Movie,
                            modifier = Modifier.weight(1f)
                        )
                        BigHourStatTile(
                            value = "$animSeriesHours ${s.hourShort}",
                            label = s.seriesSingular.lowercase(),
                            accent = Color(0xFF10B981),
                            icon = Icons.Rounded.LiveTv,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // "Favori 4" Showcase Grid
        item(key = "fav_4_showcase") {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = s.favFourShowcase,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = s.edit,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = ext.accentBright,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { showEditDialog = true }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    favItems.forEachIndexed { idx, item ->
                        val favShape = RoundedCornerShape(12.dp)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(2f / 3f)
                                .shadow(6.dp, favShape, ambientColor = Color.Black.copy(alpha = 0.25f), spotColor = Color.Black.copy(alpha = 0.25f))
                                .clip(favShape)
                                .border(1.dp, ext.borderSubtle, favShape)
                                .clickable { onOpenMedia(item) }
                                .testTag("fav4_poster_${item.id}")
                        ) {
                            PosterArtwork(item = item, modifier = Modifier.fillMaxSize())
                            Surface(
                                color = Color(0xCC0B0B10),
                                shape = CircleShape,
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(5.dp)
                                    .border(0.75.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                            ) {
                                Text(
                                    text = "#${idx + 1}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .align(Alignment.BottomCenter)
                                    .background(
                                        Brush.verticalGradient(listOf(Color.Transparent, Color(0xEB0B0B10)))
                                    )
                                    .padding(6.dp)
                            ) {
                                Text(
                                    text = item.localizedTitle(s),
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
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

        // Profile Tabs Strip
        item(key = "profile_tabs") {
            Spacer(Modifier.height(12.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(ProfileTab.entries) { tab ->
                    val active = selectedTab == tab
                    val tabBg by animateColorAsState(
                        targetValue = if (active) ElectricViolet else MaterialTheme.colorScheme.surface,
                        animationSpec = tween(200),
                        label = "profile_tab_bg"
                    )
                    val tabLabel = when (tab) {
                        ProfileTab.GAMES -> s.gamePlural
                        ProfileTab.MOVIES -> s.moviePlural
                        ProfileTab.SERIES -> s.seriesPlural
                        ProfileTab.TIER_LISTS -> s.profileTabTierLists
                        ProfileTab.STATS -> s.profileTabStats
                    }
                    Surface(
                        color = tabBg,
                        shape = CircleShape,
                        modifier = Modifier
                            .border(1.dp, if (active) ext.accentBright else ext.borderSubtle, CircleShape)
                            .clickable {
                                if (!active) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selectedTab = tab
                                }
                            }
                            .testTag("profile_tab_${tab.name.lowercase()}")
                    ) {
                        Text(
                            text = tabLabel,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
        }

        // Tab Body
        when (selectedTab) {
            ProfileTab.GAMES, ProfileTab.MOVIES, ProfileTab.SERIES -> {
                val targetType = when (selectedTab) {
                    ProfileTab.GAMES -> MediaType.GAME
                    ProfileTab.MOVIES -> MediaType.MOVIE
                    else -> MediaType.SERIES
                }
                val filteredEntries = library.filter { it.parsedType == targetType }
                if (filteredEntries.isEmpty()) {
                    item(key = "empty_tab") {
                        ProfileEmptyStateCard(
                            title = s.emptyLibraryTitlePrefix,
                            subtitle = s.emptyLibrarySubPrefix
                        )
                    }
                } else {
                    val rows = filteredEntries.chunked(2)
                    items(rows.size, key = { "grid_row_${selectedTab.name}_$it" }) { rowIdx ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rows[rowIdx].forEach { entry ->
                                val item = catalogById[entry.mediaId] ?: MediaItem(
                                    id = entry.mediaId,
                                    title = entry.mediaTitle,
                                    type = entry.parsedType,
                                    year = entry.year.toInt(),
                                    genres = entry.genres,
                                    communityRating = entry.rating,
                                    ratingCountLabel = "",
                                    creatorOrStudio = "",
                                    synopsisTr = entry.review,
                                    defaultRuntimeMinutes = entry.minutesSpent.toInt(),
                                    posterKey = entry.posterKey
                                )
                                PosterCard(
                                    item = item,
                                    userEntry = libraryByMediaId[item.id],
                                    onClick = { onOpenMedia(item) },
                                    onQuickStatus = { st -> onQuickStatus(item, st) },
                                    onQuickRate = { onOpenMedia(item) },
                                    onQuickAddTier = { onQuickAddTier(item) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (rows[rowIdx].size == 1) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            ProfileTab.TIER_LISTS -> {
                if (tierLists.isEmpty()) {
                    item(key = "empty_tiers") {
                        ProfileEmptyStateCard(
                            title = s.emptyTiersTitle,
                            subtitle = s.emptyTiersSub
                        )
                    }
                } else {
                    items(tierLists, key = { it.id }) { doc ->
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 6.dp)
                                .border(1.dp, ext.borderSubtle, RoundedCornerShape(16.dp))
                                .clickable(onClick = onOpenTierTab)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(doc.title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                                Spacer(Modifier.height(6.dp))
                                val parsed = doc.parsedRows()
                                val count = parsed.sumOf { it.itemIds.size }
                                Text(
                                    text = "${parsed.size} ${s.rowSuffix} • $count ${s.rowsRankedSuffix}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            ProfileTab.STATS -> {
                item(key = "embedded_stats") {
                    StatsDashboardContent(
                        stats = stats,
                        onOpenYearRecap = onOpenYearRecap,
                        onOpenGalaxy = onOpenGalaxy,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            }
        }
    }

    if (showEditDialog) {
        EditProfileDialog(
            profile = profile,
            catalog = catalog,
            onDismiss = { showEditDialog = false },
            onSave = { name, handle, bio, avatarIdx, favs ->
                onUpdateProfile(name, handle, bio, avatarIdx, favs)
                showEditDialog = false
            }
        )
    }
}

@Composable
private fun BigHourStatTile(
    value: String,
    label: String,
    accent: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    val ext = LocalArsivimColors.current
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.border(1.dp, ext.borderSubtle, RoundedCornerShape(16.dp))
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(accent.copy(alpha = 0.85f))
            )
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ProfileEmptyStateCard(title: String, subtitle: String) {
    val ext = LocalArsivimColors.current
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .border(1.dp, ext.borderSubtle, RoundedCornerShape(18.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(ElectricViolet.copy(alpha = 0.14f))
                    .border(1.dp, ElectricViolet.copy(alpha = 0.28f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Star, contentDescription = null, tint = ext.accentBright, modifier = Modifier.size(28.dp))
            }
            Spacer(Modifier.height(12.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center)
            Spacer(Modifier.height(4.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun EditProfileDialog(
    profile: UserProfile,
    catalog: List<MediaItem>,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Long, List<String>) -> Unit
) {
    val s = appStrings()
    var name by remember { mutableStateOf(profile.displayName) }
    var handle by remember { mutableStateOf(profile.username) }
    var bio by remember { mutableStateOf(profile.bio) }
    var avatarIdx by remember { mutableLongStateOf(profile.avatarIndex) }
    val favs = remember { mutableStateListOf<String>().apply { addAll(profile.favoriteItemIds) } }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(s.editProfileTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = name, onValueChange = { if (it.length <= 40) name = it }, label = { Text(s.displayNameLabel) }, singleLine = true)
                OutlinedTextField(value = handle, onValueChange = { if (it.length <= 24) handle = it }, label = { Text(s.usernameLabel) }, singleLine = true)
                OutlinedTextField(value = bio, onValueChange = { if (it.length <= 160) bio = it }, label = { Text(s.bioLabel) }, maxLines = 2)

                Text(s.avatarColorLabel, style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CatalogData.avatarPaletteHex.forEachIndexed { idx, hex ->
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(parseHexColor(hex))
                                .border(
                                    if (avatarIdx == idx.toLong()) 2.5.dp else 0.dp,
                                    MaterialTheme.colorScheme.onSurface,
                                    CircleShape
                                )
                                .clickable { avatarIdx = idx.toLong() }
                        )
                    }
                }

                Text("${s.favFourShowcase} (${favs.size}/4)", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(catalog.take(12), key = { it.id }) { item ->
                        val picked = item.id in favs
                        Surface(
                            color = if (picked) ElectricViolet else LocalArsivimColors.current.elevatedSurface,
                            shape = CircleShape,
                            modifier = Modifier.clickable {
                                if (picked) favs.remove(item.id)
                                else if (favs.size < 4) favs.add(item.id)
                            }
                        ) {
                            Text(
                                text = item.localizedTitle(s),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (picked) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, handle, bio, avatarIdx, favs.toList()) },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet)
            ) {
                Text(s.save, color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(s.cancel) }
        }
    )
}

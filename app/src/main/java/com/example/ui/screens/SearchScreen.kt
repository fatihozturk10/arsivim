package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.MediaItem
import com.example.data.MediaType
import com.example.data.TrackingStatus
import com.example.data.UserMediaEntry
import com.example.ui.components.AnimatedDrawnCheckmark
import com.example.ui.components.BookmarkRibbonOverlay
import com.example.ui.components.LocalPosterMorphController
import com.example.ui.components.PosterArtwork
import com.example.ui.components.trackPosterMorphSource
import com.example.ui.i18n.appStrings
import com.example.ui.i18n.localizedLabel
import com.example.ui.i18n.localizedPlural
import com.example.ui.i18n.localizedSingular
import com.example.ui.i18n.localizedTitle
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ElectricVioletBright
import com.example.ui.theme.LocalArsivimColors
import com.example.ui.theme.StarGold
import kotlinx.coroutines.delay
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    catalog: List<MediaItem>,
    remoteResults: List<MediaItem>,
    isSearchingRemote: Boolean,
    recentSearches: List<String>,
    libraryMap: Map<String, UserMediaEntry>,
    listState: LazyListState,
    onQueryChange: (String) -> Unit,
    onClearRecent: () -> Unit,
    onOpenMedia: (MediaItem) -> Unit,
    onQuickStatus: (MediaItem, TrackingStatus) -> Unit
) {
    val ext = LocalArsivimColors.current
    val s = appStrings()
    var query by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf<MediaType?>(null) }
    var selectedGenre by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(query) {
        if (query.trim().length >= 2) {
            delay(350)
            onQueryChange(query)
        } else {
            onQueryChange("")
        }
    }

    val allGenres = remember(catalog) {
        catalog.flatMap { it.genres }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .map { it.key }
            .take(18)
    }

    val combinedResults = remember(query, selectedType, selectedGenre, catalog, remoteResults) {
        val remoteIds = remoteResults.map { it.id }.toSet()
        val merged = (catalog + remoteResults).distinctBy { it.id }
        merged.filter { item ->
            val matchesQuery = query.isBlank() ||
                item.id in remoteIds ||
                item.title.contains(query, ignoreCase = true) ||
                item.originalTitle.contains(query, ignoreCase = true) ||
                item.creatorOrStudio.contains(query, ignoreCase = true) ||
                item.genres.any { it.contains(query, ignoreCase = true) }
            val matchesType = selectedType == null || item.type == selectedType
            val matchesGenre = selectedGenre == null || item.genres.any { it.equals(selectedGenre, ignoreCase = true) }
            matchesQuery && matchesType && matchesGenre
        }
    }

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(bottom = 116.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        item(key = "search_header") {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
                Text(
                    text = s.tabSearch,
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(s.searchPlaceholder) },
                    leadingIcon = {
                        Icon(Icons.Rounded.Search, contentDescription = null, tint = ext.accentBright)
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = s.clear)
                            }
                        }
                    },
                    singleLine = true,
                    shape = CircleShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = ext.elevatedSurface,
                        unfocusedContainerColor = ext.elevatedSurface,
                        focusedBorderColor = ElectricViolet,
                        unfocusedBorderColor = ext.borderSubtle
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_input_field")
                )

                if (isSearchingRemote) {
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        color = ElectricViolet,
                        trackColor = ext.elevatedSurface,
                        modifier = Modifier.fillMaxWidth().clip(CircleShape)
                    )
                }

                Spacer(Modifier.height(12.dp))

                // Type filters
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterPill(
                            label = s.all,
                            selected = selectedType == null,
                            onClick = { selectedType = null }
                        )
                    }
                    items(MediaType.entries) { mt ->
                        FilterPill(
                            label = mt.localizedPlural(s),
                            selected = selectedType == mt,
                            onClick = { selectedType = if (selectedType == mt) null else mt }
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Genre filters
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(allGenres) { g ->
                        val active = selectedGenre == g
                        val chipBg by animateColorAsState(
                            targetValue = if (active) ElectricViolet.copy(alpha = 0.18f) else ext.elevatedSurface,
                            animationSpec = tween(180),
                            label = "genre_bg"
                        )
                        Surface(
                            color = chipBg,
                            shape = CircleShape,
                            modifier = Modifier
                                .border(
                                    1.dp,
                                    if (active) ext.accentBright else ext.borderSubtle,
                                    CircleShape
                                )
                                .clickable { selectedGenre = if (active) null else g }
                        ) {
                            Text(
                                text = g,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (active) ext.accentBright else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        }

        // Recent Searches when query is empty
        if (query.isBlank() && recentSearches.isNotEmpty()) {
            item(key = "recent_searches") {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = s.recentSearches,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = s.clear,
                            style = MaterialTheme.typography.labelMedium,
                            color = ext.accentBright,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable(onClick = onClearRecent)
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        recentSearches.forEach { term ->
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = CircleShape,
                                modifier = Modifier
                                    .border(1.dp, ext.borderSubtle, CircleShape)
                                    .clickable { query = term }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.History,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(term, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Results header
        item(key = "results_count") {
            Text(
                text = if (query.isBlank()) "${s.catalogCountPrefix} (${combinedResults.size})" else "${s.resultsCountPrefix} (${combinedResults.size})",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            )
        }

        if (combinedResults.isEmpty()) {
            item(key = "empty_search") {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 28.dp)
                        .border(1.dp, ext.borderSubtle, RoundedCornerShape(20.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 36.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(ElectricViolet.copy(alpha = 0.14f))
                                .border(1.dp, ElectricViolet.copy(alpha = 0.3f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.Search,
                                contentDescription = null,
                                tint = ext.accentBright,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = s.emptySearchTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = s.emptySearchSub,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(combinedResults, key = { it.id }) { item ->
                SearchResultRow(
                    item = item,
                    userEntry = libraryMap[item.id],
                    onOpen = { onOpenMedia(item) },
                    onQuickStatus = { st -> onQuickStatus(item, st) }
                )
            }
        }
    }
}

@Composable
private fun FilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val ext = LocalArsivimColors.current
    val bg by animateColorAsState(
        targetValue = if (selected) ElectricViolet else MaterialTheme.colorScheme.surface,
        animationSpec = tween(200),
        label = "filter_pill_bg"
    )
    Surface(
        color = bg,
        shape = CircleShape,
        modifier = Modifier
            .border(
                1.dp,
                if (selected) ext.accentBright else ext.borderSubtle,
                CircleShape
            )
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SearchResultRow(
    item: MediaItem,
    userEntry: UserMediaEntry?,
    onOpen: () -> Unit,
    onQuickStatus: (TrackingStatus) -> Unit
) {
    val ext = LocalArsivimColors.current
    val s = appStrings()
    val haptic = LocalHapticFeedback.current
    val currentStatus = userEntry?.parsedStatus

    val morph = LocalPosterMorphController.current
    val searchSlotKey = remember(item.id) { "search_${item.id}" }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .border(1.dp, ext.borderSubtle, RoundedCornerShape(16.dp))
            .clickable {
                morph.prepareOpen(item = item, slotKey = searchSlotKey, sourceCornerRadiusDp = 10f)
                onOpen()
            }
            .testTag("search_result_${item.id}")
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(64.dp)
                    .aspectRatio(2f / 3f)
                    .trackPosterMorphSource(searchSlotKey)
                    .clip(RoundedCornerShape(10.dp))
            ) {
                PosterArtwork(
                    item = item,
                    modifier = Modifier.fillMaxSize()
                )
                BookmarkRibbonOverlay(
                    visible = currentStatus == TrackingStatus.WISHLIST,
                    width = 16.dp,
                    height = 24.dp,
                    contentDesc = s.inWishlist,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(end = 4.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = item.type.localizedSingular(s).uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = ext.accentBright
                    )
                    Text(
                        text = "• ${item.year}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.weight(1f))
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = StarGold, modifier = Modifier.size(13.dp))
                    Text(
                        text = String.format(Locale.US, "%.1f", item.communityRating),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Spacer(Modifier.height(3.dp))
                Text(
                    text = item.localizedTitle(s),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.genres.take(2).joinToString(" • "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(8.dp))

                // Responsive FlowRow prevents chip truncation on compact screens across TR/EN/DE
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OneTapStatusChip(
                        status = TrackingStatus.COMPLETED,
                        label = TrackingStatus.COMPLETED.localizedLabel(item.type, s),
                        active = currentStatus == TrackingStatus.COMPLETED,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onQuickStatus(TrackingStatus.COMPLETED)
                        }
                    )
                    OneTapStatusChip(
                        status = TrackingStatus.IN_PROGRESS,
                        label = TrackingStatus.IN_PROGRESS.localizedLabel(item.type, s),
                        active = currentStatus == TrackingStatus.IN_PROGRESS,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onQuickStatus(TrackingStatus.IN_PROGRESS)
                        }
                    )
                    OneTapStatusChip(
                        status = TrackingStatus.WISHLIST,
                        label = s.listShort,
                        active = currentStatus == TrackingStatus.WISHLIST,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onQuickStatus(TrackingStatus.WISHLIST)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun OneTapStatusChip(
    status: TrackingStatus,
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    val icon = when (status) {
        TrackingStatus.COMPLETED -> Icons.Rounded.CheckCircle
        TrackingStatus.IN_PROGRESS -> Icons.Rounded.PlayArrow
        TrackingStatus.WISHLIST -> Icons.Rounded.BookmarkAdd
        TrackingStatus.DROPPED -> Icons.Rounded.Close
    }
    val bg by animateColorAsState(
        targetValue = if (active) status.color.copy(alpha = 0.20f) else LocalArsivimColors.current.elevatedSurface,
        animationSpec = tween(180),
        label = "status_chip_bg"
    )
    Surface(
        color = bg,
        shape = CircleShape,
        modifier = Modifier
            .border(
                1.dp,
                if (active) status.color else Color.Transparent,
                CircleShape
            )
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (status == TrackingStatus.COMPLETED) {
                AnimatedDrawnCheckmark(
                    checked = active,
                    size = 15.dp,
                    accentColor = if (active) status.color else MaterialTheme.colorScheme.onSurfaceVariant,
                    checkColor = Color(0xFF0B0B10),
                    filledDisc = active,
                    contentDesc = label
                )
            } else {
                Icon(icon, contentDescription = label, tint = if (active) status.color else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(13.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (active) status.color else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

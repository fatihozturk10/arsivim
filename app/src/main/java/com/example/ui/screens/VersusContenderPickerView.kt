package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MediaItem
import com.example.data.MediaType
import com.example.data.UserMediaEntry
import com.example.ui.components.PosterArtwork
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.appStrings
import com.example.ui.i18n.localizedSingular
import com.example.ui.i18n.localizedTitle
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ElectricVioletBright
import com.example.ui.theme.LocalArsivimColors
import com.example.ui.theme.StarGold
import java.util.Locale

private enum class PickerSubFilter {
    ALL,
    SELECTED_ONLY,
    GAMES,
    MOVIES,
    SERIES
}

@Composable
internal fun VersusContenderPickerView(
    lang: AppLanguage,
    pool: List<Pair<MediaItem, UserMediaEntry?>>,
    initialSelectedIds: Set<String>,
    onConfirmSelection: (Set<String>) -> Unit,
    onConfirmAndStart: (Set<String>) -> Unit,
    onBack: () -> Unit
) {
    val ext = LocalArsivimColors.current
    val s = appStrings()
    val haptic = LocalHapticFeedback.current

    var selectedIds by remember(initialSelectedIds, pool) {
        val validIds = pool.mapTo(hashSetOf()) { it.first.id }
        mutableStateOf(initialSelectedIds.filterTo(linkedSetOf()) { it in validIds } as Set<String>)
    }
    var searchQuery by remember { mutableStateOf("") }
    var subFilter by remember { mutableStateOf(PickerSubFilter.ALL) }

    val availableTypes = remember(pool) { pool.map { it.first.type }.toSet() }
    val hasMultipleTypes = availableTypes.size > 1
    val ratedIds = remember(pool) {
        pool.filter { (_, entry) -> (entry?.rating ?: 0.0) > 0.0 }.map { it.first.id }.toSet()
    }

    val filteredPool = remember(pool, searchQuery, subFilter, selectedIds, s) {
        val q = searchQuery.trim().lowercase(Locale.ROOT)
        pool.filter { (item, _) ->
            val passesFilter = when (subFilter) {
                PickerSubFilter.ALL -> true
                PickerSubFilter.SELECTED_ONLY -> item.id in selectedIds
                PickerSubFilter.GAMES -> item.type == MediaType.GAME
                PickerSubFilter.MOVIES -> item.type == MediaType.MOVIE
                PickerSubFilter.SERIES -> item.type == MediaType.SERIES
            }
            if (!passesFilter) return@filter false
            if (q.isEmpty()) return@filter true
            item.title.lowercase(Locale.ROOT).contains(q) ||
                item.localizedTitle(s).lowercase(Locale.ROOT).contains(q) ||
                item.creatorOrStudio.lowercase(Locale.ROOT).contains(q) ||
                item.genres.any { it.lowercase(Locale.ROOT).contains(q) }
        }
    }

    val canConfirm = selectedIds.size >= 2

    BackHandler(onBack = onBack)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(ext.elevatedSurface)
                        .border(1.dp, ext.borderSubtle, CircleShape)
                        .testTag("versus_picker_back")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = when (lang) {
                            AppLanguage.TR -> "Geri"
                            AppLanguage.EN -> "Back"
                            AppLanguage.DE -> "Zurück"
                        },
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when (lang) {
                            AppLanguage.TR -> "KATILIMCILARI SEÇ"
                            AppLanguage.EN -> "PICK CONTENDERS"
                            AppLanguage.DE -> "TEILNEHMER WÄHLEN"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.1.sp
                        ),
                        color = StarGold
                    )
                    Text(
                        text = when (lang) {
                            AppLanguage.TR -> "Turnuvada Kimler Olsun?"
                            AppLanguage.EN -> "Who Enters the Bracket?"
                            AppLanguage.DE -> "Wer tritt im Turnier an?"
                        },
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    color = if (canConfirm) ElectricViolet else ext.elevatedSurface,
                    shape = CircleShape,
                    modifier = Modifier.border(
                        1.dp,
                        if (canConfirm) ElectricVioletBright else ext.borderSubtle,
                        CircleShape
                    )
                ) {
                    Text(
                        text = "${selectedIds.size} / ${pool.size}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = if (canConfirm) Color.White else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            // Search Input
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                singleLine = true,
                placeholder = {
                    Text(
                        text = when (lang) {
                            AppLanguage.TR -> "Yapım, tür veya stüdyo ara (${pool.size} yapım)..."
                            AppLanguage.EN -> "Search title, genre, or studio (${pool.size} titles)..."
                            AppLanguage.DE -> "Titel, Genre oder Studio suchen (${pool.size})..."
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = when (lang) {
                                    AppLanguage.TR -> "Aramayı temizle"
                                    AppLanguage.EN -> "Clear search"
                                    AppLanguage.DE -> "Suche löschen"
                                }
                            )
                        }
                    }
                },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ElectricVioletBright,
                    unfocusedBorderColor = ext.borderSubtle,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .testTag("versus_picker_search")
            )

            Spacer(Modifier.height(10.dp))

            // Sub-filter Chips Row
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                val filterChips = buildList {
                    add(
                        PickerSubFilter.ALL to when (lang) {
                            AppLanguage.TR -> "Tümü (${pool.size})"
                            AppLanguage.EN -> "All (${pool.size})"
                            AppLanguage.DE -> "Alle (${pool.size})"
                        }
                    )
                    add(
                        PickerSubFilter.SELECTED_ONLY to when (lang) {
                            AppLanguage.TR -> "Seçililer (${selectedIds.size})"
                            AppLanguage.EN -> "Selected (${selectedIds.size})"
                            AppLanguage.DE -> "Gewählt (${selectedIds.size})"
                        }
                    )
                    if (hasMultipleTypes) {
                        if (MediaType.GAME in availableTypes) {
                            add(
                                PickerSubFilter.GAMES to when (lang) {
                                    AppLanguage.TR -> "Oyunlar"
                                    AppLanguage.EN -> "Games"
                                    AppLanguage.DE -> "Spiele"
                                }
                            )
                        }
                        if (MediaType.MOVIE in availableTypes) {
                            add(
                                PickerSubFilter.MOVIES to when (lang) {
                                    AppLanguage.TR -> "Filmler"
                                    AppLanguage.EN -> "Movies"
                                    AppLanguage.DE -> "Filme"
                                }
                            )
                        }
                        if (MediaType.SERIES in availableTypes) {
                            add(
                                PickerSubFilter.SERIES to when (lang) {
                                    AppLanguage.TR -> "Diziler"
                                    AppLanguage.EN -> "Series"
                                    AppLanguage.DE -> "Serien"
                                }
                            )
                        }
                    }
                }
                items(filterChips, key = { it.first.name }) { (filter, label) ->
                    val active = subFilter == filter
                    Surface(
                        color = if (active) ElectricViolet else ext.elevatedSurface,
                        shape = CircleShape,
                        modifier = Modifier
                            .border(1.dp, if (active) ElectricVioletBright else ext.borderSubtle, CircleShape)
                            .clip(CircleShape)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                subFilter = filter
                            }
                            .testTag("versus_picker_filter_${filter.name.lowercase()}")
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Quick Bulk Actions Row (Select All Visible / Clear / Rated Only)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item(key = "bulk_select_all") {
                    PickerQuickActionPill(
                        icon = Icons.Rounded.DoneAll,
                        label = when (lang) {
                            AppLanguage.TR -> "Görünenleri Seç (${filteredPool.size})"
                            AppLanguage.EN -> "Select Shown (${filteredPool.size})"
                            AppLanguage.DE -> "Sichtbare wählen (${filteredPool.size})"
                        },
                        tint = StarGold,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedIds = selectedIds + filteredPool.map { it.first.id }
                        },
                        modifier = Modifier.testTag("versus_picker_select_all")
                    )
                }
                if (ratedIds.size >= 2) {
                    item(key = "bulk_rated") {
                        PickerQuickActionPill(
                            icon = Icons.Rounded.Star,
                            label = when (lang) {
                                AppLanguage.TR -> "Sadece Puanladıklarım (${ratedIds.size})"
                                AppLanguage.EN -> "Rated Only (${ratedIds.size})"
                                AppLanguage.DE -> "Nur Bewertete (${ratedIds.size})"
                            },
                            tint = ElectricVioletBright,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedIds = ratedIds
                            },
                            modifier = Modifier.testTag("versus_picker_select_rated")
                        )
                    }
                }
                item(key = "bulk_clear") {
                    PickerQuickActionPill(
                        icon = Icons.Rounded.DeleteSweep,
                        label = when (lang) {
                            AppLanguage.TR -> "Temizle"
                            AppLanguage.EN -> "Clear All"
                            AppLanguage.DE -> "Leeren"
                        },
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedIds = emptySet()
                        },
                        modifier = Modifier.testTag("versus_picker_clear_all")
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // Scrollable Contender List
            LazyColumn(
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 128.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                if (filteredPool.isEmpty()) {
                    item(key = "picker_empty") {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp)
                                .border(1.dp, ext.borderSubtle, RoundedCornerShape(16.dp))
                        ) {
                            Text(
                                text = when (lang) {
                                    AppLanguage.TR -> "Aramana uygun yapım bulunamadı."
                                    AppLanguage.EN -> "No matching titles found."
                                    AppLanguage.DE -> "Keine passenden Titel gefunden."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(20.dp)
                            )
                        }
                    }
                } else {
                    items(filteredPool, key = { it.first.id }) { (item, entry) ->
                        val isChecked = item.id in selectedIds
                        ContenderSelectableRow(
                            item = item,
                            entry = entry,
                            checked = isChecked,
                            onToggle = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedIds = if (isChecked) {
                                    selectedIds - item.id
                                } else {
                                    selectedIds + item.id
                                }
                            }
                        )
                    }
                }
            }
        }

        // Sticky Bottom Confirm Bar
        Surface(
            color = MaterialTheme.colorScheme.background.copy(alpha = 0.96f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .border(0.5.dp, ext.borderSubtle, RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                if (!canConfirm) {
                    Text(
                        text = when (lang) {
                            AppLanguage.TR -> "Turnuva için en az 2 yapım seçmelisin"
                            AppLanguage.EN -> "Select at least 2 titles to run a tournament"
                            AppLanguage.DE -> "Wähle mindestens 2 Titel für das Turnier"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                ) {
                    OutlinedButton(
                        onClick = { onConfirmSelection(selectedIds) },
                        enabled = canConfirm,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(0.9f)
                            .height(52.dp)
                            .testTag("versus_picker_apply")
                    ) {
                        Text(
                            text = when (lang) {
                                AppLanguage.TR -> "Onayla"
                                AppLanguage.EN -> "Apply"
                                AppLanguage.DE -> "Übernehmen"
                            },
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1
                        )
                    }

                    Button(
                        onClick = { onConfirmAndStart(selectedIds) },
                        enabled = canConfirm,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                        modifier = Modifier
                            .weight(1.35f)
                            .height(52.dp)
                            .testTag("versus_picker_start_now")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            tint = StarGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = when (lang) {
                                AppLanguage.TR -> "Başlat (${selectedIds.size})"
                                AppLanguage.EN -> "Start (${selectedIds.size})"
                                AppLanguage.DE -> "Start (${selectedIds.size})"
                            },
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PickerQuickActionPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalArsivimColors.current
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .border(1.dp, ext.borderSubtle, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun ContenderSelectableRow(
    item: MediaItem,
    entry: UserMediaEntry?,
    checked: Boolean,
    onToggle: () -> Unit
) {
    val ext = LocalArsivimColors.current
    val s = appStrings()
    val containerColor by animateColorAsState(
        targetValue = if (checked) {
            ElectricViolet.copy(alpha = if (ext.isDark) 0.18f else 0.10f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        animationSpec = tween(180),
        label = "contender_row_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (checked) ElectricVioletBright else ext.borderSubtle,
        animationSpec = tween(180),
        label = "contender_row_border"
    )

    Surface(
        color = containerColor,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(if (checked) 1.5.dp else 1.dp, borderColor, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onToggle)
            .testTag("versus_pick_item_${item.id}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(42.dp)
                    .aspectRatio(2f / 3f)
                    .clip(RoundedCornerShape(8.dp))
                    .border(0.8.dp, ext.borderSubtle, RoundedCornerShape(8.dp))
            ) {
                PosterArtwork(
                    item = item,
                    contentDescription = item.localizedTitle(s),
                    modifier = Modifier.fillMaxSize()
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = item.localizedTitle(s),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val metaParts = buildList {
                    add(item.type.localizedSingular(s))
                    if (item.year > 0) add("${item.year}")
                    val userRating = entry?.rating ?: 0.0
                    if (userRating > 0.0) {
                        add("★ ${String.format(Locale.US, "%.1f", userRating)}")
                    } else if (item.communityRating > 0.0) {
                        add("★ ${String.format(Locale.US, "%.1f", item.communityRating)}")
                    }
                    if (entry != null && entry.minutesSpent > 0L) {
                        add(entry.hoursFormatted)
                    }
                }
                Text(
                    text = metaParts.joinToString(" • "),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(if (checked) ElectricViolet else Color.Transparent)
                    .border(
                        width = 1.8.dp,
                        color = if (checked) ElectricVioletBright else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                        shape = CircleShape
                    )
            ) {
                if (checked) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

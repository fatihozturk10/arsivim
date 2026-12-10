package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FormatListNumbered
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MediaItem
import com.example.data.MediaType
import com.example.data.TierRow
import com.example.data.TournamentRankedEntry
import com.example.data.TournamentResult
import com.example.ui.components.PosterArtwork
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.appStrings
import com.example.ui.i18n.localizedTitle
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ElectricVioletBright
import com.example.ui.theme.LocalArsivimColors
import com.example.ui.theme.StarGold
import com.example.ui.theme.parseHexColor

@Composable
internal fun VersusTournamentResultsView(
    lang: AppLanguage,
    result: TournamentResult,
    category: MediaType?,
    onSaveAsTierList: (title: String) -> Unit,
    onPlayAgain: () -> Unit,
    onBack: () -> Unit
) {
    val ext = LocalArsivimColors.current
    val haptic = LocalHapticFeedback.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Tier List Preview, 1 = Full Ranking

    val itemsById = remember(result) {
        result.rankedEntries.associate { it.contender.item.id to it.contender.item }
    }

    val generatedTitle = remember(category, lang) {
        when (category) {
            MediaType.GAME -> when (lang) {
                AppLanguage.TR -> "Oyun Kapışması Tier List"
                AppLanguage.EN -> "Game Versus Tier List"
                AppLanguage.DE -> "Spiele-Turnier Tier List"
            }
            MediaType.MOVIE -> when (lang) {
                AppLanguage.TR -> "Film Kapışması Tier List"
                AppLanguage.EN -> "Movie Versus Tier List"
                AppLanguage.DE -> "Film-Turnier Tier List"
            }
            MediaType.SERIES -> when (lang) {
                AppLanguage.TR -> "Dizi Kapışması Tier List"
                AppLanguage.EN -> "Series Versus Tier List"
                AppLanguage.DE -> "Serien-Turnier Tier List"
            }
            null -> when (lang) {
                AppLanguage.TR -> "Kapışma Şampiyonlar Listesi"
                AppLanguage.EN -> "Versus Champions Tier List"
                AppLanguage.DE -> "Turnier-Champions Tier List"
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        LazyColumn(
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter)
        ) {
            // Top bar
            item(key = "results_topbar") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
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
                            .testTag("versus_results_back")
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
                                AppLanguage.TR -> "TURNUVA TAMAMLANDI"
                                AppLanguage.EN -> "TOURNAMENT COMPLETE"
                                AppLanguage.DE -> "TURNIER ABGESCHLOSSEN"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.2.sp
                            ),
                            color = StarGold
                        )
                        Text(
                            text = when (lang) {
                                AppLanguage.TR -> "Gerçek Sıralaman Hazır"
                                AppLanguage.EN -> "Your True Ranking Is Ready"
                                AppLanguage.DE -> "Dein echtes Ranking ist bereit"
                            },
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }

            // Champion Spotlight Card
            item(key = "results_champion") {
                ChampionSpotlightCard(
                    champion = result.champion,
                    runnerUps = result.rankedEntries.drop(1).take(2),
                    totalMatches = result.totalMatchesPlayed,
                    lang = lang
                )
            }

            // Segmented Toggle: Tier List Preview vs Full Ranking
            item(key = "results_tabs") {
                Surface(
                    color = ext.elevatedSurface,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, ext.borderSubtle, RoundedCornerShape(16.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ResultViewTabChip(
                            selected = selectedTab == 0,
                            icon = Icons.Rounded.GridView,
                            label = when (lang) {
                                AppLanguage.TR -> "Tier List Önizleme"
                                AppLanguage.EN -> "Tier List Preview"
                                AppLanguage.DE -> "Tier-List-Vorschau"
                            },
                            onClick = { selectedTab = 0 },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("versus_tab_tierlist")
                        )
                        ResultViewTabChip(
                            selected = selectedTab == 1,
                            icon = Icons.Rounded.FormatListNumbered,
                            label = when (lang) {
                                AppLanguage.TR -> "Tam Sıralama (${result.rankedEntries.size})"
                                AppLanguage.EN -> "Full Ranking (${result.rankedEntries.size})"
                                AppLanguage.DE -> "Ranking (${result.rankedEntries.size})"
                            },
                            onClick = { selectedTab = 1 },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("versus_tab_ranking")
                        )
                    }
                }
            }

            if (selectedTab == 0) {
                items(result.tierRows.filter { it.itemIds.isNotEmpty() }, key = { it.id }) { row ->
                    GeneratedTierPreviewRow(
                        row = row,
                        itemsById = itemsById,
                        lang = lang
                    )
                }
            } else {
                items(result.rankedEntries, key = { it.contender.item.id }) { entry ->
                    RankedLeaderboardRow(
                        entry = entry,
                        lang = lang
                    )
                }
            }
        }

        // Bottom Sticky Save + Replay Bar
        Surface(
            color = MaterialTheme.colorScheme.background.copy(alpha = 0.95f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .border(0.5.dp, ext.borderSubtle, RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onPlayAgain()
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .height(54.dp)
                        .testTag("versus_play_again_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Replay,
                        contentDescription = when (lang) {
                            AppLanguage.TR -> "Yeni Turnuva"
                            AppLanguage.EN -> "New Tournament"
                            AppLanguage.DE -> "Neues Turnier"
                        },
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = when (lang) {
                            AppLanguage.TR -> "Tekrar"
                            AppLanguage.EN -> "Again"
                            AppLanguage.DE -> "Neu"
                        },
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }

                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onSaveAsTierList(generatedTitle)
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .testTag("versus_save_tierlist_button")
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = when (lang) {
                            AppLanguage.TR -> "Tier List Olarak Kaydet"
                            AppLanguage.EN -> "Save as Tier List"
                            AppLanguage.DE -> "Als Tier List speichern"
                        },
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun ChampionSpotlightCard(
    champion: TournamentRankedEntry,
    runnerUps: List<TournamentRankedEntry>,
    totalMatches: Int,
    lang: AppLanguage
) {
    val ext = LocalArsivimColors.current
    val champItem = champion.contender.item

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .shadow(16.dp, RoundedCornerShape(24.dp), ambientColor = StarGold, spotColor = ElectricViolet)
            .border(
                1.5.dp,
                Brush.linearGradient(listOf(StarGold, ElectricVioletBright)),
                RoundedCornerShape(24.dp)
            )
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        StarGold.copy(alpha = if (ext.isDark) 0.24f else 0.16f),
                        MaterialTheme.colorScheme.surface,
                        ElectricViolet.copy(alpha = if (ext.isDark) 0.24f else 0.12f)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(92.dp)
                        .aspectRatio(2f / 3f)
                        .clip(RoundedCornerShape(14.dp))
                        .border(2.dp, StarGold, RoundedCornerShape(14.dp))
                ) {
                    PosterArtwork(
                        item = champItem,
                        contentDescription = champItem.localizedTitle(appStrings()),
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = StarGold,
                        shape = CircleShape
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = Color(0xFF1F1400),
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = when (lang) {
                                    AppLanguage.TR -> "#1 ŞAMPİYON"
                                    AppLanguage.EN -> "#1 CHAMPION"
                                    AppLanguage.DE -> "#1 CHAMPION"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.6.sp
                                ),
                                color = Color(0xFF1F1400)
                            )
                        }
                    }

                    Text(
                        text = champItem.localizedTitle(appStrings()),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = when (lang) {
                            AppLanguage.TR -> "${champion.contender.wins} galibiyet • $totalMatches kapışma sonucu S Tier lideri"
                            AppLanguage.EN -> "${champion.contender.wins} wins • S-Tier leader across $totalMatches duels"
                            AppLanguage.DE -> "${champion.contender.wins} Siege • S-Tier-Sieger nach $totalMatches Duellen"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (runnerUps.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    runnerUps.forEach { runner ->
                        Surface(
                            color = ext.elevatedSurface.copy(alpha = 0.85f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .border(1.dp, ext.borderSubtle, RoundedCornerShape(14.dp))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(34.dp)
                                        .aspectRatio(2f / 3f)
                                        .clip(RoundedCornerShape(8.dp))
                                ) {
                                    PosterArtwork(
                                        item = runner.contender.item,
                                        contentDescription = runner.contender.item.localizedTitle(appStrings()),
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "#${runner.rank} • ${runner.tierLabel} Tier",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (runner.rank == 2) Color(0xFFE2E8F0) else Color(0xFFD97706)
                                    )
                                    Text(
                                        text = runner.contender.item.localizedTitle(appStrings()),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface,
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

@Composable
private fun ResultViewTabChip(
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (selected) ElectricViolet else Color.Transparent,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun GeneratedTierPreviewRow(
    row: TierRow,
    itemsById: Map<String, MediaItem>,
    lang: AppLanguage
) {
    val ext = LocalArsivimColors.current
    val tierColor = parseHexColor(row.colorHex)

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, ext.borderSubtle, RoundedCornerShape(16.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(84.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .width(56.dp)
                    .height(84.dp)
                    .clip(RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp))
                    .background(tierColor)
            ) {
                Text(
                    text = row.label,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                    color = Color(0xFF0B0B10)
                )
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                items(row.itemIds, key = { it }) { id ->
                    val item = itemsById[id] ?: return@items
                    Box(
                        modifier = Modifier
                            .width(46.dp)
                            .aspectRatio(2f / 3f)
                            .clip(RoundedCornerShape(9.dp))
                            .border(1.dp, ext.borderSubtle, RoundedCornerShape(9.dp))
                    ) {
                        PosterArtwork(
                            item = item,
                            contentDescription = item.localizedTitle(appStrings()),
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RankedLeaderboardRow(
    entry: TournamentRankedEntry,
    lang: AppLanguage
) {
    val ext = LocalArsivimColors.current
    val item = entry.contender.item
    val tierColor = when (entry.tierLabel) {
        "S" -> parseHexColor("#FF4D5E")
        "A" -> parseHexColor("#FF914D")
        "B" -> parseHexColor("#FACC15")
        "C" -> parseHexColor("#22C55E")
        else -> parseHexColor("#3B82F6")
    }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, ext.borderSubtle, RoundedCornerShape(16.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "#${entry.rank}",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                color = if (entry.rank == 1) StarGold else MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(34.dp)
            )

            Box(
                modifier = Modifier
                    .width(42.dp)
                    .aspectRatio(2f / 3f)
                    .clip(RoundedCornerShape(9.dp))
            ) {
                PosterArtwork(
                    item = item,
                    contentDescription = item.localizedTitle(appStrings()),
                    modifier = Modifier.fillMaxSize()
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.localizedTitle(appStrings()),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val recordText = when (lang) {
                    AppLanguage.TR -> "${entry.contender.wins}G - ${entry.contender.losses}M"
                    AppLanguage.EN -> "${entry.contender.wins}W - ${entry.contender.losses}L"
                    AppLanguage.DE -> "${entry.contender.wins}S - ${entry.contender.losses}N"
                }
                val stageText = entry.eliminatedRoundSize?.let { localizedRoundName(it, lang) } ?: when (lang) {
                    AppLanguage.TR -> "Şampiyon"
                    AppLanguage.EN -> "Champion"
                    AppLanguage.DE -> "Champion"
                }
                Text(
                    text = "$stageText • $recordText",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Surface(
                color = tierColor,
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = entry.tierLabel,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                    color = Color(0xFF0B0B10),
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                )
            }
        }
    }
}

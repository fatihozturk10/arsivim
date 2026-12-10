package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CatalogData
import com.example.data.CategoryAlignment
import com.example.data.ExportShareHelper
import com.example.data.FriendCompatibilityReport
import com.example.data.FriendTasteCompatibilityEngine
import com.example.data.MatchArchetype
import com.example.data.MediaItem
import com.example.data.MediaType
import com.example.data.UserMediaEntry
import com.example.ui.components.PosterArtwork
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.appStrings
import com.example.ui.i18n.localizedPlural
import com.example.ui.i18n.localizedSingular
import com.example.ui.i18n.localizedTitle
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ElectricVioletBright
import com.example.ui.theme.LocalArsivimColors
import com.example.ui.theme.StarGold
import com.example.ui.theme.StatusCompleted
import com.example.ui.theme.parseHexColor
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun FriendCompatibilityDetailScreen(
    myDisplayName: String,
    myUsername: String,
    myAvatarIndex: Int,
    myLibraryMap: Map<String, UserMediaEntry>,
    report: FriendCompatibilityReport,
    onBack: () -> Unit,
    onOpenMedia: (MediaItem) -> Unit,
    onQuickWishlist: (MediaItem) -> Unit,
    onRemoveFriend: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    val ext = LocalArsivimColors.current
    val s = appStrings()
    val lang = s.language
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val friend = report.friend

    var revealTrigger by remember(friend.id) { mutableStateOf(false) }
    LaunchedEffect(friend.id) { revealTrigger = true }

    val animatedProgress by animateFloatAsState(
        targetValue = if (revealTrigger) (report.overallScore / 100f).coerceIn(0f, 1f) else 0f,
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "compat_hero_ring"
    )

    var showRemoveConfirm by remember { mutableStateOf(false) }

    val accentPair = archetypeAccentColors(report.archetype)
    val archetypeTitle = FriendTasteCompatibilityEngine.archetypeTitle(report.archetype, lang)
    val archetypeSummary = FriendTasteCompatibilityEngine.archetypeSummary(
        report.archetype,
        report.sharedItems.size,
        lang
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            contentPadding = PaddingValues(bottom = 52.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Atmospheric Editorial Top Bar + Dual-Avatar Resonance Hero
            item(key = "compat_hero") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    accentPair.first.copy(alpha = if (ext.isDark) 0.28f else 0.14f),
                                    accentPair.second.copy(alpha = if (ext.isDark) 0.12f else 0.06f),
                                    Color.Transparent
                                )
                            )
                        )
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Top bar row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(ext.elevatedSurface.copy(alpha = 0.9f))
                                    .border(1.dp, ext.borderSubtle, CircleShape)
                                    .testTag("compat_detail_back")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = s.back)
                            }

                            Surface(
                                color = accentPair.second.copy(alpha = 0.18f),
                                shape = CircleShape,
                                modifier = Modifier.border(1.dp, accentPair.second.copy(alpha = 0.55f), CircleShape)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = accentPair.second,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.TR -> "ZEVK UYUMU RAPORU"
                                            AppLanguage.EN -> "TASTE MATCH REPORT"
                                            AppLanguage.DE -> "GESCHMACKS-BERICHT"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 1.sp
                                        ),
                                        color = accentPair.second
                                    )
                                }
                            }

                            IconButton(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    ExportShareHelper.shareFriendCompatibilityCard(
                                        context = context,
                                        myDisplayName = myDisplayName,
                                        myUsername = myUsername,
                                        friendDisplayName = friend.friendDisplayName,
                                        friendUsername = friend.friendUsername,
                                        scorePercent = report.overallScore,
                                        archetypeTitle = archetypeTitle,
                                        topGenres = report.sharedGenres.map { it.genre },
                                        sharedCount = report.sharedItems.size
                                    )
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(ElectricViolet)
                                    .testTag("compat_share_card_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.IosShare,
                                    contentDescription = s.share,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Spacer(Modifier.height(18.dp))

                        // Overlapping Dual Avatars + Resonance Ring
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(214.dp)
                        ) {
                            val trackColor = if (ext.isDark) Color.White.copy(alpha = 0.09f) else Color.Black.copy(alpha = 0.08f)
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val pad = 14.dp.toPx()
                                val arcSize = Size(size.width - pad * 2, size.height - pad * 2)
                                val topLeft = Offset(pad, pad)

                                // Subtle outer decorative dashed/halo ring
                                drawCircle(
                                    color = accentPair.first.copy(alpha = 0.14f),
                                    radius = size.minDimension * 0.49f,
                                    style = Stroke(width = 1.dp.toPx())
                                )
                                // Main track
                                drawArc(
                                    color = trackColor,
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(width = 13.dp.toPx(), cap = StrokeCap.Round)
                                )
                                // Animated Gradient Resonance Arc
                                drawArc(
                                    brush = Brush.sweepGradient(
                                        listOf(accentPair.first, accentPair.second, accentPair.first)
                                    ),
                                    startAngle = -90f,
                                    sweepAngle = animatedProgress * 360f,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(width = 13.dp.toPx(), cap = StrokeCap.Round)
                                )
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                // Dual overlapping avatars inside center
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.height(44.dp)
                                ) {
                                    AuraAvatarBadge(
                                        name = myDisplayName,
                                        avatarIndex = myAvatarIndex,
                                        sizeDp = 40,
                                        modifier = Modifier.offset(x = (-14).dp)
                                    )
                                    AuraAvatarBadge(
                                        name = friend.friendDisplayName,
                                        avatarIndex = friend.friendAvatarIndex.toInt(),
                                        sizeDp = 40,
                                        modifier = Modifier.offset(x = 14.dp)
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "${(animatedProgress * 100).toInt()}%",
                                    style = MaterialTheme.typography.displaySmall.copy(
                                        fontWeight = FontWeight.Black,
                                        fontSize = 44.sp,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = archetypeTitle.uppercase(),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 1.1.sp
                                    ),
                                    color = accentPair.second
                                )
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        Text(
                            text = "$myDisplayName × ${friend.friendDisplayName}",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "@$myUsername  •  @${friend.friendUsername}",
                            style = MaterialTheme.typography.labelMedium,
                            color = ext.accentBright
                        )
                        if (friend.friendBio.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "“${friend.friendBio}”",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = archetypeSummary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )

                        Spacer(Modifier.height(16.dp))

                        // Quick Comparison Stat Trio
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CompatStatPill(
                                value = "${report.sharedItems.size}",
                                label = when (lang) {
                                    AppLanguage.TR -> "Ortak Yapım"
                                    AppLanguage.EN -> "Shared Titles"
                                    AppLanguage.DE -> "Gemeinsam"
                                },
                                accent = accentPair.second,
                                modifier = Modifier.weight(1f)
                            )
                            CompatStatPill(
                                value = "${report.myTotalHours} ${s.hourShort}",
                                label = when (lang) {
                                    AppLanguage.TR -> "Senin Süren"
                                    AppLanguage.EN -> "Your Hours"
                                    AppLanguage.DE -> "Deine Zeit"
                                },
                                accent = ElectricVioletBright,
                                modifier = Modifier.weight(1f)
                            )
                            CompatStatPill(
                                value = "${report.friendTotalHours} ${s.hourShort}",
                                label = friend.friendDisplayName.substringBefore(" "),
                                accent = Color(0xFF38BDF8),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Section 1: Medium-by-Medium Alignment Bars (Games / Movies / Series)
            item(key = "compat_categories") {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                        .border(1.dp, ext.borderSubtle, RoundedCornerShape(22.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = when (lang) {
                                AppLanguage.TR -> "Kategori Bazlı Uyum"
                                AppLanguage.EN -> "Category Breakdown"
                                AppLanguage.DE -> "Kategorie-Match"
                            },
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        report.categoryAlignments.forEach { alignment ->
                            CategoryAlignmentBarRow(
                                alignment = alignment,
                                reveal = revealTrigger
                            )
                        }
                    }
                }
            }

            // Section 2: Shared Genre DNA Chips
            if (report.sharedGenres.isNotEmpty()) {
                item(key = "compat_genre_dna") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = when (lang) {
                                AppLanguage.TR -> "Ortak Tür DNA'sı"
                                AppLanguage.EN -> "Shared Genre DNA"
                                AppLanguage.DE -> "Gemeinsame Genre-DNA"
                            },
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            report.sharedGenres.forEachIndexed { idx, pulse ->
                                val isLead = idx == 0
                                Surface(
                                    color = if (isLead) accentPair.first.copy(alpha = 0.22f) else ext.elevatedSurface,
                                    shape = CircleShape,
                                    modifier = Modifier.border(
                                        1.dp,
                                        if (isLead) accentPair.second.copy(alpha = 0.65f) else ext.borderSubtle,
                                        CircleShape
                                    )
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(if (isLead) accentPair.second else ext.accentBright)
                                        )
                                        Text(
                                            text = pulse.genre,
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontWeight = if (isLead) FontWeight.Bold else FontWeight.Medium
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Section 3: "Bu Gece Birlikte" Co-Watch / Co-Play Spotlight
            val tonightPick = report.tonightTogetherPick
            if (tonightPick != null) {
                item(key = "compat_tonight_pick") {
                    val alreadyLogged = myLibraryMap[tonightPick.id] != null
                    Surface(
                        color = Color.Transparent,
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 10.dp)
                            .border(
                                1.2.dp,
                                Brush.linearGradient(listOf(accentPair.first, accentPair.second)),
                                RoundedCornerShape(22.dp)
                            )
                            .clip(RoundedCornerShape(22.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        accentPair.first.copy(alpha = if (ext.isDark) 0.22f else 0.12f),
                                        MaterialTheme.colorScheme.surface,
                                        accentPair.second.copy(alpha = if (ext.isDark) 0.16f else 0.08f)
                                    )
                                )
                            )
                            .clickable { onOpenMedia(tonightPick) }
                            .testTag("compat_tonight_pick_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(84.dp)
                                    .aspectRatio(2f / 3f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(1.dp, accentPair.second.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                            ) {
                                PosterArtwork(
                                    item = tonightPick,
                                    contentDescription = tonightPick.localizedTitle(s),
                                    modifier = Modifier.fillMaxSize()
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = when (lang) {
                                        AppLanguage.TR -> "BU GECE BİRLİKTE SEÇİMİ"
                                        AppLanguage.EN -> "TONIGHT TOGETHER PICK"
                                        AppLanguage.DE -> "HEUTE ABEND ZUSAMMEN"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 1.sp
                                    ),
                                    color = accentPair.second
                                )
                                Text(
                                    text = tonightPick.localizedTitle(s),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = buildString {
                                        append(tonightPick.type.localizedSingular(s))
                                        if (tonightPick.genres.isNotEmpty()) {
                                            append(" • ")
                                            append(tonightPick.genres.take(2).joinToString(", "))
                                        }
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onQuickWishlist(tonightPick)
                                        },
                                        shape = CircleShape,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (alreadyLogged) StatusCompleted else ElectricViolet
                                        ),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                        modifier = Modifier
                                            .height(40.dp)
                                            .testTag("compat_tonight_wishlist")
                                    ) {
                                        Icon(
                                            imageVector = if (alreadyLogged) Icons.Rounded.Check else Icons.Rounded.BookmarkAdd,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(5.dp))
                                        Text(
                                            text = if (alreadyLogged) {
                                                when (lang) {
                                                    AppLanguage.TR -> "Listende"
                                                    AppLanguage.EN -> "In Library"
                                                    AppLanguage.DE -> "Gespeichert"
                                                }
                                            } else {
                                                when (lang) {
                                                    AppLanguage.TR -> "Listeme Ekle"
                                                    AppLanguage.EN -> "Wishlist"
                                                    AppLanguage.DE -> "Merken"
                                                }
                                            },
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Section 4: Shared Masterpieces Carousel
            if (report.sharedItems.isNotEmpty()) {
                item(key = "compat_shared_section") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = s.sharedWatchedPlayed,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "${report.sharedItems.size}",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = ext.accentBright
                            )
                        }

                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(report.sharedItems, key = { it.id }) { item ->
                                val myEntry = myLibraryMap[item.id]
                                Column(
                                    modifier = Modifier
                                        .width(106.dp)
                                        .clickable { onOpenMedia(item) }
                                        .testTag("compat_shared_${item.id}")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(2f / 3f)
                                            .clip(RoundedCornerShape(14.dp))
                                            .border(1.dp, ext.borderSubtle, RoundedCornerShape(14.dp))
                                    ) {
                                        PosterArtwork(
                                            item = item,
                                            contentDescription = item.localizedTitle(s),
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        val ratingVal = myEntry?.rating?.takeIf { it > 0.0 }
                                            ?: item.communityRating.takeIf { it > 0.0 }
                                        if (ratingVal != null) {
                                            Surface(
                                                color = Color.Black.copy(alpha = 0.72f),
                                                shape = CircleShape,
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .padding(6.dp)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                                ) {
                                                    Icon(
                                                        Icons.Rounded.Star,
                                                        contentDescription = null,
                                                        tint = StarGold,
                                                        modifier = Modifier.size(11.dp)
                                                    )
                                                    Text(
                                                        text = String.format(Locale.US, "%.1f", ratingVal),
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                        color = Color.White
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = item.localizedTitle(s),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onBackground,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Section 5: Discover From Friend's Taste (Unseen Picks)
            val discoverPicks = report.friendPicksForYou.drop(if (tonightPick != null) 1 else 0)
            if (discoverPicks.isNotEmpty()) {
                item(key = "compat_discover_from_friend") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = when (lang) {
                                AppLanguage.TR -> "${friend.friendDisplayName.substringBefore(" ")} Zevkinden Sana Öneriler"
                                AppLanguage.EN -> "Picked From ${friend.friendDisplayName.substringBefore(" ")}'s Taste"
                                AppLanguage.DE -> "Empfehlungen von ${friend.friendDisplayName.substringBefore(" ")}"
                            },
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(discoverPicks, key = { it.id }) { item ->
                                val isWishlisted = myLibraryMap[item.id] != null
                                Column(
                                    modifier = Modifier
                                        .width(106.dp)
                                        .clickable { onOpenMedia(item) }
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(2f / 3f)
                                            .clip(RoundedCornerShape(14.dp))
                                            .border(1.dp, ext.borderSubtle, RoundedCornerShape(14.dp))
                                    ) {
                                        PosterArtwork(
                                            item = item,
                                            contentDescription = item.localizedTitle(s),
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        IconButton(
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onQuickWishlist(item)
                                            },
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .padding(4.dp)
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(if (isWishlisted) StatusCompleted else ElectricViolet)
                                        ) {
                                            Icon(
                                                imageVector = if (isWishlisted) Icons.Rounded.Check else Icons.Rounded.BookmarkAdd,
                                                contentDescription = when (lang) {
                                                    AppLanguage.TR -> "Listeme Ekle"
                                                    AppLanguage.EN -> "Add to Wishlist"
                                                    AppLanguage.DE -> "Auf die Merkliste"
                                                },
                                                tint = Color.White,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = item.localizedTitle(s),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onBackground,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Section 6: Share Full Card + Remove Friend Footer
            item(key = "compat_footer_actions") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 22.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            ExportShareHelper.shareFriendCompatibilityCard(
                                context = context,
                                myDisplayName = myDisplayName,
                                myUsername = myUsername,
                                friendDisplayName = friend.friendDisplayName,
                                friendUsername = friend.friendUsername,
                                scorePercent = report.overallScore,
                                archetypeTitle = archetypeTitle,
                                topGenres = report.sharedGenres.map { it.genre },
                                sharedCount = report.sharedItems.size
                            )
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("compat_share_footer_button")
                    ) {
                        Icon(Icons.Rounded.IosShare, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = when (lang) {
                                AppLanguage.TR -> "Uyum Kartını Paylaş"
                                AppLanguage.EN -> "Share Match Card"
                                AppLanguage.DE -> "Match-Karte teilen"
                            },
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }

                    OutlinedButton(
                        onClick = { showRemoveConfirm = true },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("compat_remove_friend_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(s.removeFriend, color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }

    if (showRemoveConfirm) {
        AlertDialog(
            onDismissRequest = { showRemoveConfirm = false },
            title = { Text(s.removeFriend) },
            text = {
                Text(
                    when (lang) {
                        AppLanguage.TR -> "${friend.friendDisplayName} (@${friend.friendUsername}) arkadaş listenden çıkarılsın mı?"
                        AppLanguage.EN -> "Remove ${friend.friendDisplayName} (@${friend.friendUsername}) from your friends?"
                        AppLanguage.DE -> "${friend.friendDisplayName} (@${friend.friendUsername}) aus deiner Freundesliste entfernen?"
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showRemoveConfirm = false
                        onRemoveFriend(friend.id)
                    }
                ) {
                    Text(s.removeFriend, color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRemoveConfirm = false }) { Text(s.cancel) }
            }
        )
    }
}

@Composable
private fun CategoryAlignmentBarRow(
    alignment: CategoryAlignment,
    reveal: Boolean
) {
    val ext = LocalArsivimColors.current
    val s = appStrings()
    val progress by animateFloatAsState(
        targetValue = if (reveal) (alignment.percent / 100f).coerceIn(0f, 1f) else 0f,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "cat_bar_${alignment.type.name}"
    )

    val (icon, barColor) = when (alignment.type) {
        MediaType.GAME -> Icons.Rounded.SportsEsports to ElectricVioletBright
        MediaType.MOVIE -> Icons.Rounded.Movie to StarGold
        MediaType.SERIES -> Icons.Rounded.LiveTv to Color(0xFF38BDF8)
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(icon, contentDescription = null, tint = barColor, modifier = Modifier.size(18.dp))
                Text(
                    text = alignment.type.localizedPlural(s),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = "${alignment.percent}%",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontFeatureSettings = "tnum"
                ),
                color = barColor
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(9.dp)
                .clip(CircleShape)
                .background(ext.elevatedSurface)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .height(9.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.horizontalGradient(
                            listOf(barColor.copy(alpha = 0.72f), barColor)
                        )
                    )
            )
        }
    }
}

@Composable
private fun CompatStatPill(
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val ext = LocalArsivimColors.current
    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.border(1.dp, ext.borderSubtle, RoundedCornerShape(16.dp))
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontFeatureSettings = "tnum"
                ),
                color = accent,
                maxLines = 1
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
internal fun AuraAvatarBadge(
    name: String,
    avatarIndex: Int,
    sizeDp: Int = 46,
    modifier: Modifier = Modifier
) {
    val color = parseHexColor(CatalogData.avatarPaletteHex[avatarIndex.coerceIn(0, CatalogData.avatarPaletteHex.lastIndex)])
    Box(
        modifier = modifier
            .size(sizeDp.dp)
            .shadow(8.dp, CircleShape, ambientColor = color, spotColor = color)
            .clip(CircleShape)
            .background(Color(0xFF141422))
            .background(color.copy(alpha = 0.28f))
            .border(2.dp, color, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = name.take(1).uppercase(),
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = (sizeDp * 0.4f).sp
            ),
            color = color
        )
    }
}

internal fun archetypeAccentColors(archetype: MatchArchetype): Pair<Color, Color> = when (archetype) {
    MatchArchetype.TASTE_TWIN -> ElectricViolet to StarGold
    MatchArchetype.SAME_WAVELENGTH -> ElectricViolet to Color(0xFF38BDF8)
    MatchArchetype.COMPLEMENTARY_DUO -> Color(0xFF0EA5E9) to Color(0xFF34D399)
    MatchArchetype.OPPOSITE_POLES -> Color(0xFFF97316) to Color(0xFFEC4899)
}

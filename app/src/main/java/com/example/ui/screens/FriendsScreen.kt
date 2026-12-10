package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import androidx.compose.ui.zIndex
import com.example.data.ExportShareHelper
import com.example.data.FriendCompatibilityReport
import com.example.data.FriendTasteCompatibilityEngine
import com.example.data.FriendshipDoc
import com.example.data.FriendshipStatus
import com.example.data.MediaItem
import com.example.data.UserMediaEntry
import com.example.ui.components.PosterArtwork
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.appStrings
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ElectricVioletBright
import com.example.ui.theme.LocalArsivimColors
import com.example.ui.theme.StarGold
import com.example.ui.theme.StatusCompleted

@Composable
fun FriendsScreen(
    myDisplayName: String = "Oyuncu",
    myUsername: String,
    myAvatarIndex: Int = 0,
    myLibrary: List<UserMediaEntry> = emptyList(),
    friends: List<FriendshipDoc>,
    catalog: List<MediaItem>,
    onBack: () -> Unit,
    onAddFriend: (String) -> Unit,
    onAcceptRequest: (String) -> Unit,
    onRemoveFriend: (String) -> Unit,
    onOpenMedia: (MediaItem) -> Unit,
    onQuickWishlist: (MediaItem) -> Unit = {}
) {
    val ext = LocalArsivimColors.current
    val s = appStrings()
    val lang = s.language
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    var usernameInput by remember { mutableStateOf("") }
    var showQrDialog by remember { mutableStateOf(false) }
    var selectedFriendId by remember { mutableStateOf<String?>(null) }

    val myLibraryMap = remember(myLibrary) { myLibrary.associateBy { it.mediaId } }
    val incomingRequests = remember(friends) { friends.filter { it.parsedStatus == FriendshipStatus.PENDING_INCOMING } }
    val acceptedFriends = remember(friends) { friends.filter { it.parsedStatus == FriendshipStatus.ACCEPTED } }

    val reportsSorted = remember(acceptedFriends, myLibrary, catalog) {
        acceptedFriends
            .map { friend ->
                FriendTasteCompatibilityEngine.buildReport(
                    friend = friend,
                    myLibrary = myLibrary,
                    catalog = catalog
                )
            }
            .sortedByDescending { it.overallScore }
    }

    val activeReport = remember(selectedFriendId, reportsSorted) {
        reportsSorted.firstOrNull { it.friend.id == selectedFriendId }
    }

    BackHandler(enabled = activeReport == null) { onBack() }

    AnimatedContent(
        targetState = activeReport,
        transitionSpec = {
            (fadeIn(tween(220)) + scaleIn(initialScale = 0.97f, animationSpec = tween(220))) togetherWith
                fadeOut(tween(180))
        },
        label = "friends_compat_transition",
        modifier = Modifier.fillMaxSize()
    ) { detailReport ->
        if (detailReport != null) {
            FriendCompatibilityDetailScreen(
                myDisplayName = myDisplayName,
                myUsername = myUsername,
                myAvatarIndex = myAvatarIndex,
                myLibraryMap = myLibraryMap,
                report = detailReport,
                onBack = { selectedFriendId = null },
                onOpenMedia = onOpenMedia,
                onQuickWishlist = onQuickWishlist,
                onRemoveFriend = { id ->
                    onRemoveFriend(id)
                    selectedFriendId = null
                }
            )
        } else {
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
                    // Atmospheric Editorial Header
                    item(key = "friends_top_bar") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            ElectricViolet.copy(alpha = if (ext.isDark) 0.18f else 0.10f),
                                            Color.Transparent
                                        )
                                    )
                                )
                                .padding(horizontal = 20.dp, vertical = 14.dp)
                        ) {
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
                                        .testTag("friends_back_button")
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = s.back)
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.TR -> "SOSYAL • ZEVK UYUMU"
                                            AppLanguage.EN -> "SOCIAL • TASTE MATCH"
                                            AppLanguage.DE -> "SOZIAL • GESCHMACKS-MATCH"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 1.2.sp
                                        ),
                                        color = StarGold
                                    )
                                    Text(
                                        text = s.friendsTitle,
                                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                }

                                IconButton(
                                    onClick = { showQrDialog = true },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(ext.elevatedSurface)
                                        .border(1.dp, ext.borderSubtle, CircleShape)
                                        .testTag("friends_qr_button")
                                ) {
                                    Icon(Icons.Rounded.QrCode2, contentDescription = s.myQrCard, tint = ext.accentBright)
                                }
                            }
                        }
                    }

                    // Top Soulmate Blend Hero Card (when at least 1 friend exists)
                    val soulmate = reportsSorted.firstOrNull()
                    if (soulmate != null) {
                        item(key = "friends_soulmate_hero") {
                            SoulmateSpotlightHeroCard(
                                myDisplayName = myDisplayName,
                                myAvatarIndex = myAvatarIndex,
                                report = soulmate,
                                lang = lang,
                                onOpenReport = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selectedFriendId = soulmate.friend.id
                                }
                            )
                        }
                    }

                    // Sleek Add Friend + Invite Bar
                    item(key = "add_friend_card") {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 8.dp)
                                .border(1.dp, ext.borderSubtle, RoundedCornerShape(20.dp))
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = s.addFriendTitle,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = usernameInput,
                                        onValueChange = { if (it.length <= 32) usernameInput = it },
                                        placeholder = { Text(s.usernamePlaceholder) },
                                        singleLine = true,
                                        shape = CircleShape,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedContainerColor = ext.elevatedSurface,
                                            unfocusedContainerColor = ext.elevatedSurface,
                                            focusedBorderColor = ElectricViolet,
                                            unfocusedBorderColor = ext.borderSubtle
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("add_friend_input")
                                    )
                                    Button(
                                        onClick = {
                                            if (usernameInput.isNotBlank()) {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onAddFriend(usernameInput)
                                                usernameInput = ""
                                            }
                                        },
                                        shape = CircleShape,
                                        colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                                        modifier = Modifier
                                            .height(52.dp)
                                            .testTag("add_friend_submit")
                                    ) {
                                        Icon(Icons.Rounded.PersonAdd, contentDescription = s.addFriendTitle, tint = Color.White)
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = { showQrDialog = true },
                                        shape = CircleShape,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(44.dp)
                                    ) {
                                        Icon(Icons.Rounded.QrCode2, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(s.myQrCard, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                                    }
                                    OutlinedButton(
                                        onClick = { ExportShareHelper.shareInviteLink(context, myUsername) },
                                        shape = CircleShape,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(44.dp)
                                            .testTag("friends_invite_link")
                                    ) {
                                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(s.inviteLink, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                                    }
                                }
                            }
                        }
                    }

                    // Incoming Friend Requests
                    if (incomingRequests.isNotEmpty()) {
                        item(key = "requests_header") {
                            Text(
                                text = "${s.incomingRequests} (${incomingRequests.size})",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = ext.accentBright,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                            )
                        }
                        itemsIndexed(incomingRequests, key = { _, req -> req.id }) { _, req ->
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 4.dp)
                                    .border(1.dp, ElectricViolet.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    AuraAvatarBadge(req.friendDisplayName, req.friendAvatarIndex.toInt(), sizeDp = 46)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(req.friendDisplayName, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                        Text(
                                            text = "@${req.friendUsername} • ${req.compatibilityScore}% ${s.compatibilityWord}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onAcceptRequest(req.id)
                                        },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(StatusCompleted.copy(alpha = 0.2f))
                                            .testTag("accept_friend_${req.id}")
                                    ) {
                                        Icon(Icons.Rounded.Check, contentDescription = s.apply, tint = StatusCompleted)
                                    }
                                    IconButton(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onRemoveFriend(req.id)
                                        },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(ext.elevatedSurface)
                                    ) {
                                        Icon(Icons.Rounded.Close, contentDescription = s.close, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }

                    // Compatibility Leaderboard Header
                    item(key = "friends_list_header") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = when (lang) {
                                    AppLanguage.TR -> "Uyum Sıralaması (${reportsSorted.size})"
                                    AppLanguage.EN -> "Compatibility Ranking (${reportsSorted.size})"
                                    AppLanguage.DE -> "Match-Rangliste (${reportsSorted.size})"
                                },
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            if (reportsSorted.isNotEmpty()) {
                                Text(
                                    text = when (lang) {
                                        AppLanguage.TR -> "Detay için dokun"
                                        AppLanguage.EN -> "Tap for report"
                                        AppLanguage.DE -> "Tippen für Bericht"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.accentBright
                                )
                            }
                        }
                    }

                    if (reportsSorted.isEmpty()) {
                        item(key = "friends_empty") {
                            val emptyTitle = when (lang) {
                                AppLanguage.TR -> "Henüz arkadaşın yok"
                                AppLanguage.EN -> "No friends yet"
                                AppLanguage.DE -> "Noch keine Freunde"
                            }
                            val emptySub = when (lang) {
                                AppLanguage.TR -> "Kullanıcı adı yazarak veya QR kodunu paylaşarak arkadaş ekle, detaylı zevk uyumunuzu keşfet."
                                AppLanguage.EN -> "Add friends by username or share your QR code to unlock full taste compatibility reports."
                                AppLanguage.DE -> "Füge Freunde per Nutzername hinzu oder teile deinen QR-Code für detaillierte Geschmacks-Berichte."
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(22.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 6.dp)
                                    .border(1.dp, ext.borderSubtle, RoundedCornerShape(22.dp))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(62.dp)
                                            .clip(CircleShape)
                                            .background(ElectricViolet.copy(alpha = 0.16f))
                                            .border(1.dp, ElectricViolet.copy(alpha = 0.35f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.Group, contentDescription = null, tint = ext.accentBright, modifier = Modifier.size(30.dp))
                                    }
                                    Spacer(Modifier.height(14.dp))
                                    Text(
                                        text = emptyTitle,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = emptySub,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    } else {
                        itemsIndexed(reportsSorted, key = { _, r -> r.friend.id }) { index, report ->
                            FriendCompatibilityLeaderboardCard(
                                rank = index + 1,
                                report = report,
                                lang = lang,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selectedFriendId = report.friend.id
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // QR Code Profile Dialog
    if (showQrDialog) {
        AlertDialog(
            onDismissRequest = { showQrDialog = false },
            title = { Text(s.qrDialogTitle) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.size(188.dp)
                    ) {
                        DeterministicQrMatrix(seed = myUsername, modifier = Modifier.fillMaxSize().padding(16.dp))
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("@$myUsername", style = MaterialTheme.typography.titleMedium, color = ext.accentBright)
                    Text(
                        text = s.qrDialogDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { ExportShareHelper.shareInviteLink(context, myUsername) },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet)
                ) {
                    Text(s.shareLink, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showQrDialog = false }) { Text(s.close) }
            }
        )
    }
}

@Composable
private fun SoulmateSpotlightHeroCard(
    myDisplayName: String,
    myAvatarIndex: Int,
    report: FriendCompatibilityReport,
    lang: AppLanguage,
    onOpenReport: () -> Unit
) {
    val ext = LocalArsivimColors.current
    val friend = report.friend
    val accents = archetypeAccentColors(report.archetype)
    val archetypeTitle = FriendTasteCompatibilityEngine.archetypeTitle(report.archetype, lang)

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .border(
                1.4.dp,
                Brush.linearGradient(listOf(accents.first, accents.second)),
                RoundedCornerShape(24.dp)
            )
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        accents.first.copy(alpha = if (ext.isDark) 0.28f else 0.14f),
                        MaterialTheme.colorScheme.surface,
                        accents.second.copy(alpha = if (ext.isDark) 0.20f else 0.10f)
                    )
                )
            )
            .clickable(onClick = onOpenReport)
            .testTag("friends_soulmate_hero_card")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = accents.second,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = when (lang) {
                            AppLanguage.TR -> "EN YÜKSEK UYUMUN"
                            AppLanguage.EN -> "YOUR TOP MATCH"
                            AppLanguage.DE -> "DEIN TOP-MATCH"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.1.sp
                        ),
                        color = accents.second
                    )
                }

                Surface(
                    color = accents.second.copy(alpha = 0.20f),
                    shape = CircleShape,
                    modifier = Modifier.border(1.dp, accents.second.copy(alpha = 0.55f), CircleShape)
                ) {
                    Text(
                        text = archetypeTitle,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = accents.second,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Overlapping dual avatars
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.width(86.dp).height(54.dp)
                ) {
                    AuraAvatarBadge(
                        name = myDisplayName,
                        avatarIndex = myAvatarIndex,
                        sizeDp = 48,
                        modifier = Modifier.offset(x = (-16).dp).zIndex(1f)
                    )
                    AuraAvatarBadge(
                        name = friend.friendDisplayName,
                        avatarIndex = friend.friendAvatarIndex.toInt(),
                        sizeDp = 48,
                        modifier = Modifier.offset(x = 16.dp).zIndex(2f)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = friend.friendDisplayName,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val topGenreLine = report.sharedGenres.take(3).joinToString(" • ") { it.genre }
                    Text(
                        text = topGenreLine.ifBlank { "@${friend.friendUsername}" },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = "${report.overallScore}%",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Black,
                        fontFeatureSettings = "tnum"
                    ),
                    color = accents.second
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when (lang) {
                        AppLanguage.TR -> "${report.sharedItems.size} ortak yapım • Kategori analizi ve öneriler"
                        AppLanguage.EN -> "${report.sharedItems.size} shared titles • Breakdown & tonight's pick"
                        AppLanguage.DE -> "${report.sharedItems.size} gemeinsame Titel • Analyse & Empfehlung"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Surface(
                    color = ElectricViolet,
                    shape = CircleShape
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = when (lang) {
                                AppLanguage.TR -> "Raporu Aç"
                                AppLanguage.EN -> "Open Report"
                                AppLanguage.DE -> "Öffnen"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FriendCompatibilityLeaderboardCard(
    rank: Int,
    report: FriendCompatibilityReport,
    lang: AppLanguage,
    onClick: () -> Unit
) {
    val ext = LocalArsivimColors.current
    val s = appStrings()
    val friend = report.friend
    val accents = archetypeAccentColors(report.archetype)
    val archetypeTitle = FriendTasteCompatibilityEngine.archetypeTitle(report.archetype, lang)

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .border(
                width = if (rank == 1) 1.3.dp else 1.dp,
                color = if (rank == 1) accents.second.copy(alpha = 0.55f) else ext.borderSubtle,
                shape = RoundedCornerShape(20.dp)
            )
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("friend_card_${friend.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box {
                    AuraAvatarBadge(friend.friendDisplayName, friend.friendAvatarIndex.toInt(), sizeDp = 50)
                    Surface(
                        color = if (rank == 1) StarGold else ext.elevatedSurface,
                        shape = CircleShape,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = 3.dp, y = 3.dp)
                            .border(1.5.dp, MaterialTheme.colorScheme.surface, CircleShape)
                    ) {
                        Text(
                            text = "#$rank",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Black,
                                fontSize = 10.sp
                            ),
                            color = if (rank == 1) Color(0xFF1A1200) else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = friend.friendDisplayName,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Surface(
                            color = accents.first.copy(alpha = 0.16f),
                            shape = CircleShape
                        ) {
                            Text(
                                text = archetypeTitle,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                ),
                                color = accents.second,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = friend.recentActivityText.ifBlank { friend.friendBio.ifBlank { "@${friend.friendUsername}" } },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${friend.totalHours} ${s.hourShort} • ${report.sharedItems.size} ${s.sharedTitlesSuffix}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = ext.accentBright
                    )
                }

                // Mini Animated Arc Compatibility Ring
                val ringTrack = if (ext.isDark) Color.White.copy(alpha = 0.09f) else Color.Black.copy(alpha = 0.08f)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(56.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val st = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
                        val pad = 3.dp.toPx()
                        val sz = Size(size.width - pad * 2, size.height - pad * 2)
                        drawArc(ringTrack, -90f, 360f, false, Offset(pad, pad), sz, style = st)
                        drawArc(
                            brush = Brush.sweepGradient(listOf(accents.first, accents.second, accents.first)),
                            startAngle = -90f,
                            sweepAngle = (report.overallScore / 100f) * 360f,
                            useCenter = false,
                            topLeft = Offset(pad, pad),
                            size = sz,
                            style = st
                        )
                    }
                    Text(
                        text = "${report.overallScore}%",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Black,
                            fontFeatureSettings = "tnum"
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Bottom Strip: Overlapping Mini Shared Posters + Tap hint
            if (report.sharedItems.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ext.elevatedSurface.copy(alpha = 0.7f))
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val preview = report.sharedItems.take(4)
                        Row(horizontalArrangement = Arrangement.spacedBy((-8).dp)) {
                            preview.forEachIndexed { idx, item ->
                                Box(
                                    modifier = Modifier
                                        .zIndex((preview.size - idx).toFloat())
                                        .width(24.dp)
                                        .aspectRatio(2f / 3f)
                                        .clip(RoundedCornerShape(5.dp))
                                        .border(1.dp, MaterialTheme.colorScheme.surface, RoundedCornerShape(5.dp))
                                ) {
                                    PosterArtwork(
                                        item = item,
                                        contentDescription = null,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                        }
                        Text(
                            text = report.sharedItems.take(2).joinToString(", ") { it.title },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.widthIn(max = 180.dp)
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = ext.accentBright,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DeterministicQrMatrix(seed: String, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val cells = 11
        val cellSize = size.minDimension / cells
        val hash = seed.hashCode()
        for (r in 0 until cells) {
            for (c in 0 until cells) {
                val isFinder = (r < 3 && c < 3) || (r < 3 && c >= cells - 3) || (r >= cells - 3 && c < 3)
                val bit = ((hash ushr ((r * 3 + c * 5) % 24)) xor (r * 7 + c * 11)) and 1 == 1
                if (isFinder || bit) {
                    drawRect(
                        color = Color(0xFF0B0B10),
                        topLeft = Offset(c * cellSize, r * cellSize),
                        size = Size(cellSize * 0.88f, cellSize * 0.88f)
                    )
                }
            }
        }
    }
}

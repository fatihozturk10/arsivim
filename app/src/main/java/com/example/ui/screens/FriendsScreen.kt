package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Explore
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
import com.example.data.CatalogData
import com.example.data.ExportShareHelper
import com.example.data.FriendshipDoc
import com.example.data.FriendshipStatus
import com.example.data.MediaItem
import com.example.ui.components.PosterArtwork
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.appStrings
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.LocalArsivimColors
import com.example.ui.theme.StatusCompleted
import com.example.ui.theme.parseHexColor

@Composable
fun FriendsScreen(
    myUsername: String,
    friends: List<FriendshipDoc>,
    catalog: List<MediaItem>,
    onBack: () -> Unit,
    onAddFriend: (String) -> Unit,
    onAcceptRequest: (String) -> Unit,
    onRemoveFriend: (String) -> Unit,
    onOpenMedia: (MediaItem) -> Unit,
    onOpenGalaxy: (String?) -> Unit = {}
) {
    BackHandler(onBack = onBack)

    val ext = LocalArsivimColors.current
    val s = appStrings()
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var usernameInput by remember { mutableStateOf("") }
    var showQrDialog by remember { mutableStateOf(false) }
    var inspectedFriend by remember { mutableStateOf<FriendshipDoc?>(null) }

    val incomingRequests = remember(friends) { friends.filter { it.parsedStatus == FriendshipStatus.PENDING_INCOMING } }
    val acceptedFriends = remember(friends) { friends.filter { it.parsedStatus == FriendshipStatus.ACCEPTED } }
    val catalogById = remember(catalog) { catalog.associateBy { it.id } }

    LazyColumn(
        contentPadding = PaddingValues(bottom = 48.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        item(key = "friends_top_bar") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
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
                Text(
                    text = s.friendsTitle,
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f)
                )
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

        // Add Friend + Invite Link Card
        item(key = "add_friend_card") {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp)
                    .border(1.dp, ext.borderSubtle, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(s.addFriendTitle, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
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
                            modifier = Modifier.weight(1f).testTag("add_friend_input")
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
                            modifier = Modifier.height(52.dp).testTag("add_friend_submit")
                        ) {
                            Icon(Icons.Rounded.PersonAdd, contentDescription = s.addFriendTitle, tint = Color.White)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { showQrDialog = true },
                            shape = CircleShape,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.QrCode2, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(s.myQrCard, style = MaterialTheme.typography.labelLarge)
                        }
                        OutlinedButton(
                            onClick = { ExportShareHelper.shareInviteLink(context, myUsername) },
                            shape = CircleShape,
                            modifier = Modifier.weight(1f).testTag("friends_invite_link")
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(s.inviteLink, style = MaterialTheme.typography.labelLarge)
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
                    style = MaterialTheme.typography.titleMedium,
                    color = ext.accentBright,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                )
            }
            items(incomingRequests, key = { it.id }) { req ->
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 4.dp)
                        .border(1.dp, ElectricViolet.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        FriendAvatarCircle(req.friendDisplayName, req.friendAvatarIndex.toInt())
                        Column(modifier = Modifier.weight(1f)) {
                            Text(req.friendDisplayName, style = MaterialTheme.typography.titleMedium)
                            Text("@${req.friendUsername} • ${req.compatibilityScore}% ${s.compatibilityWord}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onAcceptRequest(req.id)
                            },
                            modifier = Modifier
                                .size(44.dp)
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
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(ext.elevatedSurface)
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = s.close, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        // Accepted Friends List
        if (acceptedFriends.isNotEmpty()) {
            item(key = "friends_galaxy_cta") {
                val gTitle = when (s.language) {
                    AppLanguage.TR -> "Zevk Galaksilerini Üst Üste Bindir"
                    AppLanguage.EN -> "Overlay Your Taste Galaxies"
                    AppLanguage.DE -> "Geschmacks-Galaxien überlagern"
                }
                val gSub = when (s.language) {
                    AppLanguage.TR -> "Ortak bölgelerini ve senin göremediğin ama arkadaşının yaşadığı adaları keşfet."
                    AppLanguage.EN -> "See shared territories and uncharted islands only your friend lives in."
                    AppLanguage.DE -> "Entdecke gemeinsame Zonen und unentdeckte Inseln deiner Freunde."
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 6.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            androidx.compose.ui.graphics.Brush.linearGradient(
                                listOf(Color(0xFF0E0B26), Color(0xFF1F1654), Color(0xFF0A2438))
                            )
                        )
                        .border(1.dp, Color(0xFF22D3EE).copy(alpha = 0.42f), RoundedCornerShape(18.dp))
                        .clickable { onOpenGalaxy(acceptedFriends.first().id) }
                        .padding(14.dp)
                        .testTag("friends_open_galaxy_banner")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF22D3EE).copy(alpha = 0.18f))
                                .border(1.dp, Color(0xFF22D3EE).copy(alpha = 0.55f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Explore, contentDescription = null, tint = Color(0xFF22D3EE), modifier = Modifier.size(22.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(gTitle, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
                            Text(gSub, style = MaterialTheme.typography.bodySmall, color = Color(0xFFC4C8E8))
                        }
                    }
                }
            }
        }

        item(key = "friends_list_header") {
            Text(
                text = "${s.yourFriends} (${acceptedFriends.size})",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
            )
        }

        if (acceptedFriends.isEmpty()) {
            item(key = "friends_empty") {
                val emptyTitle = when (s.language) {
                    AppLanguage.TR -> "Henüz arkadaşın yok"
                    AppLanguage.EN -> "No friends yet"
                    AppLanguage.DE -> "Noch keine Freunde"
                }
                val emptySub = when (s.language) {
                    AppLanguage.TR -> "Kullanıcı adı yazarak veya QR kodunu paylaşarak arkadaş ekle, zevk uyumunu gör."
                    AppLanguage.EN -> "Add friends by username or share your QR code to compare taste compatibility."
                    AppLanguage.DE -> "Füge Freunde per Nutzername hinzu oder teile deinen QR-Code für den Geschmacks-Match."
                }
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp)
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
                                .size(58.dp)
                                .clip(CircleShape)
                                .background(ElectricViolet.copy(alpha = 0.14f))
                                .border(1.dp, ElectricViolet.copy(alpha = 0.28f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Group, contentDescription = null, tint = ext.accentBright, modifier = Modifier.size(28.dp))
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(emptyTitle, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(4.dp))
                        Text(emptySub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                    }
                }
            }
        } else {
            items(acceptedFriends, key = { it.id }) { friend ->
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 6.dp)
                        .border(1.dp, ext.borderSubtle, RoundedCornerShape(16.dp))
                        .clickable { inspectedFriend = friend }
                        .testTag("friend_card_${friend.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        FriendAvatarCircle(friend.friendDisplayName, friend.friendAvatarIndex.toInt())
                        Column(modifier = Modifier.weight(1f)) {
                            Text(friend.friendDisplayName, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                            Text(
                                text = friend.recentActivityText.ifBlank { friend.friendBio },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${friend.totalHours} ${s.hourShort} • ${friend.sharedMediaIds.size} ${s.sharedTitlesSuffix}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                color = ext.accentBright
                            )
                        }

                        // Compatibility % Badge
                        Surface(
                            color = ElectricViolet.copy(alpha = if (ext.isDark) 0.18f else 0.12f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.border(1.dp, ext.accentBright.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "${friend.compatibilityScore}%",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = ext.accentBright
                                )
                                Text(s.compatibilityWord, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }

    // Friend Profile & Compatibility Comparison Dialog
    inspectedFriend?.let { friend ->
        val sharedItems = friend.sharedMediaIds.mapNotNull { catalogById[it] }
        AlertDialog(
            onDismissRequest = { inspectedFriend = null },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FriendAvatarCircle(friend.friendDisplayName, friend.friendAvatarIndex.toInt())
                    Column {
                        Text(friend.friendDisplayName, style = MaterialTheme.typography.titleLarge)
                        Text("@${friend.friendUsername}", style = MaterialTheme.typography.bodySmall, color = ext.accentBright)
                    }
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(friend.friendBio, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    // Compatibility Gauge (Light & Dark Mode safe ring track)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(ext.elevatedSurface)
                            .border(1.dp, ext.borderSubtle, RoundedCornerShape(14.dp))
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        val gaugeTrack = if (ext.isDark) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.08f)
                        Box(modifier = Modifier.size(64.dp), contentAlignment = Alignment.Center) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val st = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                                drawArc(gaugeTrack, -90f, 360f, false, style = st)
                                drawArc(ext.accentBright, -90f, (friend.compatibilityScore / 100f) * 360f, false, style = st)
                            }
                            Text(
                                text = "${friend.compatibilityScore}%",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = ext.accentBright
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(s.tasteCompatibilityTitle, style = MaterialTheme.typography.titleSmall)
                            val compatDesc = when (s.language) {
                                AppLanguage.TR -> "Ortak ${sharedItems.size} içerikte benzer yüksek puanlar verdiniz."
                                AppLanguage.EN -> "You gave similar high ratings across ${sharedItems.size} shared titles."
                                AppLanguage.DE -> "Ihr habt bei ${sharedItems.size} gemeinsamen Titeln ähnlich hoch gewertet."
                            }
                            Text(
                                text = compatDesc,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Direct CTA: Overlay Galaxies with this friend
                    val galaxyBtnLabel = when (s.language) {
                        AppLanguage.TR -> "Galaksileri Üst Üste Bindir"
                        AppLanguage.EN -> "Overlay Taste Galaxies"
                        AppLanguage.DE -> "Galaxien überlagern"
                    }
                    Button(
                        onClick = {
                            val targetId = friend.id
                            inspectedFriend = null
                            onOpenGalaxy(targetId)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("friend_dialog_open_galaxy")
                    ) {
                        Icon(Icons.Rounded.Explore, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(galaxyBtnLabel, color = Color.White, fontWeight = FontWeight.Bold)
                    }

                    if (sharedItems.isNotEmpty()) {
                        Text(s.sharedWatchedPlayed, style = MaterialTheme.typography.titleSmall)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(sharedItems, key = { it.id }) { item ->
                                PosterArtwork(
                                    item = item,
                                    modifier = Modifier
                                        .width(68.dp)
                                        .aspectRatio(2f / 3f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            inspectedFriend = null
                                            onOpenMedia(item)
                                        }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { inspectedFriend = null }) { Text(s.close) }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        onRemoveFriend(friend.id)
                        inspectedFriend = null
                    }
                ) {
                    Text(s.removeFriend, color = MaterialTheme.colorScheme.error)
                }
            }
        )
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
                        color = MaterialTheme.colorScheme.onSurfaceVariant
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
private fun FriendAvatarCircle(name: String, avatarIndex: Int) {
    val color = parseHexColor(CatalogData.avatarPaletteHex[avatarIndex.coerceIn(0, CatalogData.avatarPaletteHex.lastIndex)])
    Box(
        modifier = Modifier
            .size(46.dp)
            .clip(CircleShape)
            .background(color.copy(alpha = 0.24f))
            .border(1.5.dp, color, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = name.take(1).uppercase(),
            style = MaterialTheme.typography.titleMedium,
            color = color
        )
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

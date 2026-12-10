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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.MediaPlatform
import com.example.data.ProfileVisibility
import com.example.data.SteamLinkedAccount
import com.example.data.ThemePreference
import com.example.data.UserProfile
import com.example.ui.components.PlatformBrandLogo
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.appStrings
import com.example.ui.i18n.localizedLabel
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.LocalArsivimColors
import com.example.ui.theme.StarGold
import com.example.ui.theme.StatusCompleted

@Composable
fun SettingsScreen(
    profile: UserProfile,
    currentTheme: ThemePreference,
    currentLanguage: AppLanguage,
    linkedSteamAccount: SteamLinkedAccount? = null,
    onSelectLanguage: (AppLanguage) -> Unit,
    onBack: () -> Unit,
    onReplayIntro: () -> Unit = {},
    onReplayTour: () -> Unit = {},
    onOpenSteamConnect: () -> Unit = {},
    onUpdateSettings: (
        theme: ThemePreference,
        visibility: ProfileVisibility,
        notifications: Boolean,
        proSubscriber: Boolean,
        steamConnected: Boolean
    ) -> Unit,
    onSignOut: () -> Unit
) {
    BackHandler(onBack = onBack)

    val ext = LocalArsivimColors.current
    val s = appStrings()
    val haptic = LocalHapticFeedback.current
    val visibility = ProfileVisibility.fromRaw(profile.profileVisibility)
    var showProModal by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(bottom = 48.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        item(key = "settings_header") {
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
                        .testTag("settings_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = s.back)
                }
                Text(s.settingsTitle, style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onBackground)
            }
        }

        // Pro Subscription Banner
        item(key = "pro_banner") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(listOf(Color(0xFF3E22B8), ElectricViolet, Color(0xFF1A1432)))
                    )
                    .border(1.dp, StarGold.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                    .clickable { showProModal = true }
                    .padding(18.dp)
                    .testTag("settings_pro_card")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = StarGold, modifier = Modifier.size(18.dp))
                            Text(
                                text = if (profile.proSubscriber) s.proActiveTitle else s.proUpgradeTitle,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = StarGold
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = s.proBannerDesc,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFE4E0FF)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f))
                            .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = Color.White
                        )
                    }
                }
            }
        }

        // Language Selector (TR / EN / DE)
        item(key = "language_section") {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .border(1.dp, ext.borderSubtle, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Language, contentDescription = null, tint = ext.accentBright)
                        Column {
                            Text(s.appLanguageTitle, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = s.appLanguageSub,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppLanguage.entries.forEach { lang ->
                            val active = currentLanguage == lang
                            val pillBg by animateColorAsState(
                                targetValue = if (active) ElectricViolet else ext.elevatedSurface,
                                animationSpec = tween(200),
                                label = "lang_pill_bg_${lang.code}"
                            )
                            Surface(
                                color = pillBg,
                                shape = CircleShape,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .border(
                                        width = 1.dp,
                                        color = if (active) ext.accentBright else ext.borderSubtle,
                                        shape = CircleShape
                                    )
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSelectLanguage(lang)
                                    }
                                    .testTag("language_option_${lang.code}")
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
                                    Text(
                                        text = lang.nativeLabel,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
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

        // Theme Selector
        item(key = "theme_section") {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .border(1.dp, ext.borderSubtle, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Palette, contentDescription = null, tint = ext.accentBright)
                        Text(s.appearanceThemeTitle, style = MaterialTheme.typography.titleMedium)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ThemePreference.entries.forEach { mode ->
                            val active = currentTheme == mode
                            val pillBg by animateColorAsState(
                                targetValue = if (active) ElectricViolet else ext.elevatedSurface,
                                animationSpec = tween(200),
                                label = "theme_pill_bg_${mode.name}"
                            )
                            Surface(
                                color = pillBg,
                                shape = CircleShape,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .border(
                                        width = 1.dp,
                                        color = if (active) ext.accentBright else ext.borderSubtle,
                                        shape = CircleShape
                                    )
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onUpdateSettings(mode, visibility, profile.notificationsEnabled, profile.proSubscriber, profile.steamConnected)
                                    }
                                    .testTag("theme_option_${mode.name.lowercase()}")
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
                                    Text(
                                        text = mode.localizedLabel(s),
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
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

        // Privacy Selector
        item(key = "privacy_section") {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .border(1.dp, ext.borderSubtle, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = ext.accentBright)
                        Text(s.profilePrivacyTitle, style = MaterialTheme.typography.titleMedium)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        ProfileVisibility.entries.forEach { vis ->
                            val active = visibility == vis
                            val pillBg by animateColorAsState(
                                targetValue = if (active) ElectricViolet else ext.elevatedSurface,
                                animationSpec = tween(200),
                                label = "privacy_pill_bg_${vis.name}"
                            )
                            Surface(
                                color = pillBg,
                                shape = CircleShape,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .border(
                                        width = 1.dp,
                                        color = if (active) ext.accentBright else ext.borderSubtle,
                                        shape = CircleShape
                                    )
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onUpdateSettings(currentTheme, vis, profile.notificationsEnabled, profile.proSubscriber, profile.steamConnected)
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                                    Text(
                                        text = vis.localizedLabel(s),
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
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

        // Notifications & Account Linking (Steam)
        item(key = "toggles_section") {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .border(1.dp, ext.borderSubtle, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Notifications, contentDescription = null, tint = ext.accentBright)
                            Column {
                                Text(s.notificationsTitle, style = MaterialTheme.typography.titleMedium)
                                Text(s.notificationsSub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Switch(
                            checked = profile.notificationsEnabled,
                            onCheckedChange = { checked ->
                                onUpdateSettings(currentTheme, visibility, checked, profile.proSubscriber, profile.steamConnected)
                            },
                            colors = SwitchDefaults.colors(checkedTrackColor = ElectricViolet)
                        )
                    }

                    val isSteamLinked = linkedSteamAccount != null || profile.steamConnected
                    val steamSubText = when {
                        linkedSteamAccount != null -> when (s.language) {
                            AppLanguage.TR -> "${linkedSteamAccount.personaName} • ${linkedSteamAccount.syncedGamesCount} oyun eşitlendi"
                            AppLanguage.EN -> "${linkedSteamAccount.personaName} • ${linkedSteamAccount.syncedGamesCount} games synced"
                            AppLanguage.DE -> "${linkedSteamAccount.personaName} • ${linkedSteamAccount.syncedGamesCount} Spiele"
                        }
                        else -> s.steamAccountSub
                    }
                    val steamBadgeLabel = if (isSteamLinked) {
                        when (s.language) {
                            AppLanguage.TR -> "Bağlı"
                            AppLanguage.EN -> "Linked"
                            AppLanguage.DE -> "Aktiv"
                        }
                    } else {
                        when (s.language) {
                            AppLanguage.TR -> "Bağla"
                            AppLanguage.EN -> "Connect"
                            AppLanguage.DE -> "Verbinden"
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onOpenSteamConnect()
                            }
                            .padding(vertical = 4.dp)
                            .testTag("settings_steam_connect_row"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            PlatformBrandLogo(
                                platform = MediaPlatform.STEAM,
                                size = 34.dp
                            )
                            Column {
                                Text(s.steamAccountTitle, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = steamSubText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isSteamLinked) Color(0xFF66C0F4) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Surface(
                                color = if (isSteamLinked) StatusCompleted.copy(alpha = 0.16f) else Color(0xFF66C0F4).copy(alpha = 0.16f),
                                shape = CircleShape
                            ) {
                                Text(
                                    text = steamBadgeLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (isSteamLinked) StatusCompleted else Color(0xFF66C0F4),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Replay Interactive Usage Guide
        item(key = "replay_tour_section") {
            val tourTitle = when (s.language) {
                AppLanguage.TR -> "Uygulamayı Kullanmayı Öğret"
                AppLanguage.EN -> "Teach Me How to Use"
                AppLanguage.DE -> "App-Nutzung üben"
            }
            val tourSub = when (s.language) {
                AppLanguage.TR -> "Film, dizi veya oyun seç; süre ayarla, puanla ve Tier List'e sırala."
                AppLanguage.EN -> "Practice picking a title, logging time, rating & ranking on Tier List."
                AppLanguage.DE -> "Übe Auswählen, Zeit erfassen, Bewerten & Tier List Schritt für Schritt."
            }
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp)
                    .border(1.dp, ext.borderSubtle, RoundedCornerShape(16.dp))
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onReplayTour()
                    }
                    .testTag("settings_replay_tour_button")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.HelpOutline, contentDescription = null, tint = ext.accentBright)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(tourTitle, style = MaterialTheme.typography.titleMedium)
                        Text(tourSub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Replay App Intro Showcase
        item(key = "replay_intro_section") {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .border(1.dp, ext.borderSubtle, RoundedCornerShape(16.dp))
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onReplayIntro()
                    }
                    .testTag("settings_replay_intro_button")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Rounded.PlayCircleOutline, contentDescription = null, tint = ext.accentBright)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(s.introReplayTitle, style = MaterialTheme.typography.titleMedium)
                        Text(s.introReplaySub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Sign Out Button
        item(key = "sign_out_btn") {
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = onSignOut,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.16f),
                    contentColor = MaterialTheme.colorScheme.error
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(52.dp)
                    .testTag("settings_sign_out_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(s.signOut, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
            }
        }
    }

    if (showProModal) {
        AlertDialog(
            onDismissRequest = { showProModal = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = StarGold)
                    Text("Arşivim Pro")
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    s.proPerks.forEach { perk ->
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = ext.accentBright, modifier = Modifier.size(18.dp))
                            Text(perk, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = s.proPriceLabel,
                        style = MaterialTheme.typography.titleSmall,
                        color = StarGold
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateSettings(currentTheme, visibility, profile.notificationsEnabled, !profile.proSubscriber, profile.steamConnected)
                        showProModal = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet)
                ) {
                    Text(if (profile.proSubscriber) s.proDisableBtn else s.proEnableBtn, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showProModal = false }) { Text(s.close) }
            }
        )
    }
}

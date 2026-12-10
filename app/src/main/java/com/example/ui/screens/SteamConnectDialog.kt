package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.MediaPlatform
import com.example.data.MediaType
import com.example.data.SteamInputParser
import com.example.data.SteamLinkedAccount
import com.example.data.SteamOwnedGame
import com.example.data.TrackingStatus
import com.example.data.UserMediaEntry
import com.example.ui.SteamSyncUiState
import com.example.ui.components.PlatformBrandLogo
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.appStrings
import com.example.ui.i18n.localizedLabel
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.LocalArsivimColors
import com.example.ui.theme.StatusCompleted
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val SteamNavy = Color(0xFF1B2838)
private val SteamCyan = Color(0xFF66C0F4)
private val SteamThumbBg = Color(0xFF171D28)

private enum class SteamPreviewFilter { PLAYED, ALL, NEW_ONLY }
private enum class SteamStatusMode { SMART_SUGGEST, MANUAL }

private val STEAM_STATUS_OPTIONS = listOf(
    TrackingStatus.IN_PROGRESS,
    TrackingStatus.COMPLETED,
    TrackingStatus.WISHLIST,
    TrackingStatus.DROPPED
)

@Composable
fun SteamConnectSheet(
    linkedAccount: SteamLinkedAccount?,
    syncState: SteamSyncUiState,
    lastSteamInput: String = "",
    existingLibraryMap: Map<String, UserMediaEntry>,
    onFetch: (String) -> Unit,
    onResync: () -> Unit,
    onImportSelected: (SteamLinkedAccount, List<SteamOwnedGame>) -> Unit,
    onDisconnect: () -> Unit,
    onResetState: () -> Unit,
    onDismiss: () -> Unit
) {
    val ext = LocalArsivimColors.current
    val s = appStrings()
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    var inputText by remember(linkedAccount?.steamId64, lastSteamInput) {
        mutableStateOf(
            linkedAccount?.profileUrl
                ?: linkedAccount?.steamId64
                ?: lastSteamInput
        )
    }
    var showSwitchInput by remember { mutableStateOf(false) }

    val openSteamPrivacySettings = {
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(SteamInputParser.STEAM_PRIVACY_SETTINGS_URL))
            context.startActivity(intent)
        }
        Unit
    }

    val handleDismiss = {
        if (syncState !is SteamSyncUiState.Importing) {
            // Keep Preview & Fetching intact if user closes briefly so they never lose their fetched list or nick!
            if (syncState is SteamSyncUiState.Completed || syncState is SteamSyncUiState.Error) {
                onResetState()
            }
            onDismiss()
        }
    }

    val isPreviewState = syncState is SteamSyncUiState.Preview

    Dialog(
        onDismissRequest = handleDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnClickOutside = false,
            dismissOnBackPress = syncState !is SteamSyncUiState.Importing,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.62f))
                .imePadding(),
            contentAlignment = Alignment.BottomCenter
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                tonalElevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .then(
                        if (isPreviewState) Modifier.fillMaxHeight(0.92f)
                        else Modifier
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (isPreviewState) Modifier.fillMaxHeight() else Modifier)
                        .navigationBarsPadding()
                ) {
                    // Steam Atmospheric Header Banner
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        SteamNavy.copy(alpha = if (ext.isDark) 0.95f else 0.92f),
                                        Color(0xFF172235),
                                        ElectricViolet.copy(alpha = 0.42f)
                                    )
                                )
                            )
                            .padding(horizontal = 20.dp, vertical = 14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                PlatformBrandLogo(
                                    platform = MediaPlatform.STEAM,
                                    size = 36.dp
                                )
                                Column {
                                    Text(
                                        text = when (s.language) {
                                            AppLanguage.TR -> "Steam Kütüphane Bağlantısı"
                                            AppLanguage.EN -> "Steam Library Sync"
                                            AppLanguage.DE -> "Steam-Bibliothek verbinden"
                                        },
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = when (s.language) {
                                            AppLanguage.TR -> "Oyunlarını ve oynama sürelerini tek dokunuşla çek"
                                            AppLanguage.EN -> "Import your owned games & exact playtime"
                                            AppLanguage.DE -> "Importiere Spiele & exakte Spielzeiten"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SteamCyan.copy(alpha = 0.92f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            IconButton(
                                onClick = handleDismiss,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("steam_sheet_close_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = s.back,
                                    tint = Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }

                    // Dynamic State Content
                    AnimatedContent(
                        targetState = syncState,
                        transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                        label = "steam_sync_state",
                        modifier = if (isPreviewState) Modifier.fillMaxWidth().weight(1f) else Modifier.fillMaxWidth()
                    ) { state ->
                        when (state) {
                            SteamSyncUiState.Idle -> {
                                Box(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                    if (linkedAccount != null && !showSwitchInput) {
                            SteamConnectedOverviewBody(
                                account = linkedAccount,
                                lang = s.language,
                                onResync = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onResync()
                                },
                                onSwitchAccount = {
                                    inputText = ""
                                    showSwitchInput = true
                                },
                                onDisconnect = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onDisconnect()
                                }
                            )
                        } else {
                            SteamInputFormBody(
                                inputText = inputText,
                                onInputChange = { inputText = it },
                                lang = s.language,
                                canCancelSwitch = linkedAccount != null && showSwitchInput,
                                onCancelSwitch = { showSwitchInput = false },
                                onOpenPrivacySettings = openSteamPrivacySettings,
                                onSubmit = {
                                    if (inputText.isNotBlank()) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        showSwitchInput = false
                                        onFetch(inputText)
                                    }
                                }
                            )
                                    }
                                }
                            }

                            is SteamSyncUiState.Fetching -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 40.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            CircularProgressIndicator(
                                color = SteamCyan,
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(44.dp)
                            )
                            Text(
                                text = when (s.language) {
                                    AppLanguage.TR -> "Steam kütüphanesi taranıyor..."
                                    AppLanguage.EN -> "Scanning Steam library..."
                                    AppLanguage.DE -> "Steam-Bibliothek wird geladen..."
                                },
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = state.query,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    is SteamSyncUiState.Preview -> {
                        SteamPreviewSelectionBody(
                            account = state.account,
                            games = state.games,
                            existingLibraryMap = existingLibraryMap,
                            lang = s.language,
                            onChangeProfile = {
                                showSwitchInput = true
                                onResetState()
                            },
                            onImport = { chosen ->
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onImportSelected(state.account, chosen)
                            }
                        )
                    }

                    is SteamSyncUiState.Importing -> {
                        val progress = if (state.total > 0) state.done.toFloat() / state.total.toFloat() else 0f
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 36.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CloudDownload,
                                contentDescription = null,
                                tint = SteamCyan,
                                modifier = Modifier.size(40.dp)
                            )
                            Text(
                                text = when (s.language) {
                                    AppLanguage.TR -> "Oyunlar arşivine aktarılıyor..."
                                    AppLanguage.EN -> "Importing games to your archive..."
                                    AppLanguage.DE -> "Spiele werden importiert..."
                                },
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            LinearProgressIndicator(
                                progress = { progress.coerceIn(0f, 1f) },
                                color = SteamCyan,
                                trackColor = SteamNavy,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(CircleShape)
                            )
                            Text(
                                text = "${state.done} / ${state.total}",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = SteamCyan
                            )
                        }
                    }

                    is SteamSyncUiState.Completed -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = StatusCompleted,
                                modifier = Modifier.size(52.dp)
                            )
                            Text(
                                text = when (s.language) {
                                    AppLanguage.TR -> "Steam Eşitlemesi Tamamlandı!"
                                    AppLanguage.EN -> "Steam Sync Complete!"
                                    AppLanguage.DE -> "Steam-Sync abgeschlossen!"
                                },
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = when (s.language) {
                                    AppLanguage.TR -> "${state.account.personaName} hesabından ${state.importedCount} oyun (${state.totalHours} saat) arşivine eklendi."
                                    AppLanguage.EN -> "${state.importedCount} games (${state.totalHours} hrs) from ${state.account.personaName} are now in your archive."
                                    AppLanguage.DE -> "${state.importedCount} Spiele (${state.totalHours} Std.) von ${state.account.personaName} wurden importiert."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(6.dp))
                            Button(
                                onClick = {
                                    onResetState()
                                    onDismiss()
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("steam_done_button")
                            ) {
                                Text(
                                    text = when (s.language) {
                                        AppLanguage.TR -> "Arşivime Dön"
                                        AppLanguage.EN -> "Back to Archive"
                                        AppLanguage.DE -> "Zurück zum Archiv"
                                    },
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                            }
                        }
                    }

                    is SteamSyncUiState.PrivateProfile -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    color = Color(0xFFF59E0B).copy(alpha = 0.16f),
                                    shape = CircleShape,
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Lock,
                                            contentDescription = null,
                                            tint = Color(0xFFF59E0B)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = when (s.language) {
                                            AppLanguage.TR -> "Oyun Detayları Gizli Görünüyor"
                                            AppLanguage.EN -> "Game Details Are Private"
                                            AppLanguage.DE -> "Spieldetails sind privat"
                                        },
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    state.account?.let { acc ->
                                        Text(
                                            text = "${acc.personaName} (${acc.steamId64})",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = SteamCyan
                                        )
                                    }
                                }
                            }

                            Text(
                                text = when (s.language) {
                                    AppLanguage.TR -> "Oyunlarını otomatik çekebilmek için Steam'de Gizlilik Ayarları → \"Oyun Detayları\" seçeneğini \"Herkese Açık\" yapıp birkaç saniye sonra tekrar dene."
                                    AppLanguage.EN -> "To fetch your games automatically, set Steam Privacy Settings → \"Game details\" to \"Public\", then tap Try Again."
                                    AppLanguage.DE -> "Setze in den Steam-Datenschutzeinstellungen \"Spieldetails\" auf \"Öffentlich\" und versuche es erneut."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            OutlinedButton(
                                onClick = openSteamPrivacySettings,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = when (s.language) {
                                        AppLanguage.TR -> "Steam Gizlilik Ayarlarını Aç"
                                        AppLanguage.EN -> "Open Steam Privacy Settings"
                                        AppLanguage.DE -> "Steam-Datenschutz öffnen"
                                    }
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        showSwitchInput = true
                                        onResetState()
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                ) {
                                    Text(
                                        when (s.language) {
                                            AppLanguage.TR -> "Profili Değiştir"
                                            AppLanguage.EN -> "Change Profile"
                                            AppLanguage.DE -> "Ändern"
                                        }
                                    )
                                }
                                Button(
                                    onClick = {
                                        val retryTarget = state.account?.steamId64 ?: inputText
                                        if (retryTarget.isNotBlank()) onFetch(retryTarget) else onResetState()
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                ) {
                                    Text(
                                        when (s.language) {
                                            AppLanguage.TR -> "Tekrar Dene"
                                            AppLanguage.EN -> "Try Again"
                                            AppLanguage.DE -> "Erneut"
                                        },
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }

                    is SteamSyncUiState.Error -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(40.dp)
                            )
                            Text(
                                text = state.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Button(
                                onClick = {
                                    showSwitchInput = true
                                    onResetState()
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Text(
                                    text = when (s.language) {
                                        AppLanguage.TR -> "Geri Dön ve Düzenle"
                                        AppLanguage.EN -> "Go Back & Edit"
                                        AppLanguage.DE -> "Zurück & Bearbeiten"
                                    },
                                    color = Color.White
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
}

@Composable
private fun SteamConnectedOverviewBody(
    account: SteamLinkedAccount,
    lang: AppLanguage,
    onResync: () -> Unit,
    onSwitchAccount: () -> Unit,
    onDisconnect: () -> Unit
) {
    val ext = LocalArsivimColors.current
    val dateLabel = remember(account.lastSyncedAtMs) {
        if (account.lastSyncedAtMs <= 0L) ""
        else SimpleDateFormat("dd MMM HH:mm", Locale.getDefault()).format(Date(account.lastSyncedAtMs))
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Surface(
            color = ext.elevatedSurface,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, SteamCyan.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (account.avatarUrl.isNotBlank()) {
                    AsyncImage(
                        model = account.avatarUrl,
                        contentDescription = account.personaName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.5.dp, SteamCyan.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                    )
                } else {
                    PlatformBrandLogo(platform = MediaPlatform.STEAM, size = 48.dp)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = account.personaName,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Surface(
                            color = StatusCompleted.copy(alpha = 0.18f),
                            shape = CircleShape
                        ) {
                            Text(
                                text = when (lang) {
                                    AppLanguage.TR -> "Bağlı"
                                    AppLanguage.EN -> "Linked"
                                    AppLanguage.DE -> "Verbunden"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = StatusCompleted,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = "ID: ${account.steamId64}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (account.syncedGamesCount > 0 || dateLabel.isNotBlank()) {
                        Text(
                            text = buildString {
                                if (account.syncedGamesCount > 0) {
                                    append(
                                        when (lang) {
                                            AppLanguage.TR -> "${account.syncedGamesCount} oyun eşitlendi"
                                            AppLanguage.EN -> "${account.syncedGamesCount} games synced"
                                            AppLanguage.DE -> "${account.syncedGamesCount} Spiele synchronisiert"
                                        }
                                    )
                                }
                                if (dateLabel.isNotBlank()) {
                                    if (isNotEmpty()) append(" • ")
                                    append(dateLabel)
                                }
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = SteamCyan
                        )
                    }
                }
            }
        }

        Button(
            onClick = onResync,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("steam_resync_button")
        ) {
            Icon(Icons.Rounded.Refresh, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                text = when (lang) {
                    AppLanguage.TR -> "Kütüphaneyi Yenile & Oyunları Çek"
                    AppLanguage.EN -> "Refresh & Pull Games"
                    AppLanguage.DE -> "Bibliothek aktualisieren"
                },
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onSwitchAccount) {
                Text(
                    text = when (lang) {
                        AppLanguage.TR -> "Farklı Steam Hesabı"
                        AppLanguage.EN -> "Switch Steam Account"
                        AppLanguage.DE -> "Anderes Konto"
                    },
                    color = ext.accentBright
                )
            }
            TextButton(
                onClick = onDisconnect,
                modifier = Modifier.testTag("steam_disconnect_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.LinkOff,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = when (lang) {
                        AppLanguage.TR -> "Bağlantıyı Kes"
                        AppLanguage.EN -> "Disconnect"
                        AppLanguage.DE -> "Trennen"
                    },
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun SteamInputFormBody(
    inputText: String,
    onInputChange: (String) -> Unit,
    lang: AppLanguage,
    canCancelSwitch: Boolean,
    onCancelSwitch: () -> Unit,
    onOpenPrivacySettings: () -> Unit,
    onSubmit: () -> Unit
) {
    val ext = LocalArsivimColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = when (lang) {
                AppLanguage.TR -> "Steam profil linkini, Arkadaş Kodunu, özel kullanıcı adını veya 17 haneli SteamID64 kodunu gir:"
                AppLanguage.EN -> "Enter your Steam profile URL, Friend Code, custom ID, or 17-digit SteamID64:"
                AppLanguage.DE -> "Gib deine Steam-Profil-URL, Freundescode, benutzerdefinierte ID oder SteamID64 ein:"
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )

        OutlinedTextField(
            value = inputText,
            onValueChange = onInputChange,
            singleLine = true,
            label = {
                Text(
                    when (lang) {
                        AppLanguage.TR -> "Profil URL / Arkadaş Kodu / ID64"
                        AppLanguage.EN -> "Profile URL / Friend Code / ID64"
                        AppLanguage.DE -> "Profil-URL / Freundescode / ID64"
                    }
                )
            },
            placeholder = { Text("steamcommunity.com/id/..., s.team/p/... veya Arkadaş Kodu") },
            trailingIcon = {
                if (inputText.isNotBlank()) {
                    IconButton(onClick = { onInputChange("") }) {
                        Icon(Icons.Rounded.Close, contentDescription = null)
                    }
                }
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onSubmit() }),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("steam_profile_input")
        )

        // Helpful privacy note + 1-tap link to Steam Privacy Settings
        Surface(
            color = ext.elevatedSurface,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, ext.borderSubtle, RoundedCornerShape(14.dp))
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = when (lang) {
                        AppLanguage.TR -> "Şifre gerekmez! Sadece Steam Gizlilik Ayarları'nda \"Oyun Detayları\" herkese açık olmalıdır."
                        AppLanguage.EN -> "No password required! Just ensure \"Game details\" is set to Public in Steam Privacy Settings."
                        AppLanguage.DE -> "Kein Passwort nötig! Stelle sicher, dass \"Spieldetails\" in Steam auf Öffentlich steht."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onOpenPrivacySettings)
                        .padding(vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        tint = SteamCyan,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = when (lang) {
                            AppLanguage.TR -> "Steam Gizlilik Ayarlarını Kontrol Et"
                            AppLanguage.EN -> "Check Steam Privacy Settings"
                            AppLanguage.DE -> "Steam-Datenschutz prüfen"
                        },
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = SteamCyan
                    )
                }
            }
        }

        Button(
            onClick = onSubmit,
            enabled = inputText.trim().length >= 2,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("steam_fetch_button")
        ) {
            Icon(Icons.Rounded.CloudDownload, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                text = when (lang) {
                    AppLanguage.TR -> "Steam Oyunlarını Çek"
                    AppLanguage.EN -> "Fetch Steam Games"
                    AppLanguage.DE -> "Steam-Spiele laden"
                },
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
        }

        if (canCancelSwitch) {
            TextButton(
                onClick = onCancelSwitch,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(
                    text = when (lang) {
                        AppLanguage.TR -> "Mevcut Bağlı Hesaba Dön"
                        AppLanguage.EN -> "Back to Linked Account"
                        AppLanguage.DE -> "Zurück zum Konto"
                    }
                )
            }
        }
    }
}

@Composable
private fun SteamPreviewSelectionBody(
    account: SteamLinkedAccount,
    games: List<SteamOwnedGame>,
    existingLibraryMap: Map<String, UserMediaEntry>,
    lang: AppLanguage,
    onChangeProfile: () -> Unit,
    onImport: (List<SteamOwnedGame>) -> Unit
) {
    val ext = LocalArsivimColors.current
    val s = appStrings()
    val haptic = LocalHapticFeedback.current
    val listState = rememberLazyListState()

    val playedGames = remember(games) { games.filter { it.playtimeMinutes > 0L } }
    var statusMode by remember(games) { mutableStateOf(SteamStatusMode.SMART_SUGGEST) }
    var activeFilter by remember(games) {
        mutableStateOf(if (playedGames.isNotEmpty()) SteamPreviewFilter.PLAYED else SteamPreviewFilter.ALL)
    }
    var searchFilter by remember { mutableStateOf("") }
    var expandedStatusAppId by remember { mutableStateOf<Long?>(null) }

    // Per-game status overrides chosen by the user (applies in both modes; cleared when switching mode)
    val customStatuses = remember(games) { mutableStateMapOf<Long, TrackingStatus>() }

    fun resolveStatusFor(game: SteamOwnedGame): TrackingStatus {
        customStatuses[game.appId]?.let { return it }
        return when (statusMode) {
            SteamStatusMode.SMART_SUGGEST -> game.suggestedStatus
            SteamStatusMode.MANUAL -> game.manualDefaultStatus
        }
    }

    // Pre-select played games (up to 150) by default in Smart mode; let user freely toggle in either mode
    var selectedAppIds by remember(games) {
        val initial = (if (playedGames.isNotEmpty()) playedGames else games)
            .take(150)
            .map { it.appId }
            .toSet()
        mutableStateOf(initial)
    }

    val visibleGames = remember(games, activeFilter, searchFilter, existingLibraryMap) {
        val q = searchFilter.trim().lowercase()
        games.filter { g ->
            val filterMatch = when (activeFilter) {
                SteamPreviewFilter.PLAYED -> g.playtimeMinutes > 0L
                SteamPreviewFilter.ALL -> true
                SteamPreviewFilter.NEW_ONLY -> !existingLibraryMap.containsKey(g.resolvedMediaId)
            }
            filterMatch && (q.isEmpty() || g.name.lowercase().contains(q))
        }
    }

    val selectedList = remember(games, selectedAppIds) {
        games.filter { it.appId in selectedAppIds }
    }
    val totalLibraryHours = remember(games) { (games.sumOf { it.playtimeMinutes } / 60L).toInt() }
    val selectedHours = remember(selectedList) { (selectedList.sumOf { it.playtimeMinutes } / 60L).toInt() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Resolved Steam Profile Header Card
        Surface(
            color = ext.elevatedSurface,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, SteamCyan.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
        ) {
            Row(
                modifier = Modifier.padding(11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (account.avatarUrl.isNotBlank()) {
                    AsyncImage(
                        model = account.avatarUrl,
                        contentDescription = account.personaName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.dp, SteamCyan.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = account.personaName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = when (lang) {
                            AppLanguage.TR -> "${games.size} oyun bulundu • $totalLibraryHours sa toplam süre"
                            AppLanguage.EN -> "${games.size} games found • $totalLibraryHours hrs total"
                            AppLanguage.DE -> "${games.size} Spiele gefunden • $totalLibraryHours Std."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = SteamCyan
                    )
                }
                TextButton(onClick = onChangeProfile) {
                    Text(
                        text = when (lang) {
                            AppLanguage.TR -> "Değiştir"
                            AppLanguage.EN -> "Change"
                            AppLanguage.DE -> "Ändern"
                        },
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }

        // Dual Mode Switcher: "Akıllı Öneri" (Achievements & Runtime) vs "Kendim Seçeyim" (Manual from scratch)
        Surface(
            color = ext.elevatedSurface,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, ext.borderSubtle, RoundedCornerShape(12.dp))
                .padding(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val smartActive = statusMode == SteamStatusMode.SMART_SUGGEST
                Surface(
                    color = if (smartActive) ElectricViolet else Color.Transparent,
                    shape = RoundedCornerShape(9.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .clickable {
                            if (!smartActive) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                statusMode = SteamStatusMode.SMART_SUGGEST
                                customStatuses.clear()
                                expandedStatusAppId = null
                            }
                        }
                        .testTag("steam_mode_smart_suggest")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = if (smartActive) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = when (lang) {
                                AppLanguage.TR -> "Akıllı Öneri"
                                AppLanguage.EN -> "Smart Suggest"
                                AppLanguage.DE -> "Smart-Vorschlag"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (smartActive) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (smartActive) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }

                val manualActive = statusMode == SteamStatusMode.MANUAL
                Surface(
                    color = if (manualActive) ElectricViolet else Color.Transparent,
                    shape = RoundedCornerShape(9.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .clickable {
                            if (!manualActive) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                statusMode = SteamStatusMode.MANUAL
                                customStatuses.clear()
                                expandedStatusAppId = null
                            }
                        }
                        .testTag("steam_mode_manual")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = null,
                            tint = if (manualActive) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = when (lang) {
                                AppLanguage.TR -> "Kendim Seçeyim"
                                AppLanguage.EN -> "Pick Manually"
                                AppLanguage.DE -> "Selbst wählen"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (manualActive) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (manualActive) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Concise helper line explaining active mode + manual bulk baseline option
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (statusMode == SteamStatusMode.SMART_SUGGEST) {
                    when (lang) {
                        AppLanguage.TR -> "Oynama süresi ve son oynama tarihine göre önerilir • Değiştirmek için etikete dokun"
                        AppLanguage.EN -> "Based on playtime & last played • Tap any status pill to edit"
                        AppLanguage.DE -> "Nach Spielzeit & letztem Start • Status zum Ändern antippen"
                    }
                } else {
                    when (lang) {
                        AppLanguage.TR -> "Hiçbiri otomatik Bitirdim olmaz • Her oyunun durumunu seç"
                        AppLanguage.EN -> "No auto-Completed • Pick each game's exact status below"
                        AppLanguage.DE -> "Kein Auto-Fertig • Wähle den Status pro Spiel unten"
                    }
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            if (statusMode == SteamStatusMode.MANUAL) {
                Text(
                    text = when (lang) {
                        AppLanguage.TR -> "Tümü Oynuyorum"
                        AppLanguage.EN -> "All Playing"
                        AppLanguage.DE -> "Alle Aktiv"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = SteamCyan,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            visibleGames.forEach { g -> customStatuses[g.appId] = TrackingStatus.IN_PROGRESS }
                        }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        // Filter Chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SteamFilterPill(
                label = when (lang) {
                    AppLanguage.TR -> "Oynanan (${playedGames.size})"
                    AppLanguage.EN -> "Played (${playedGames.size})"
                    AppLanguage.DE -> "Gespielt (${playedGames.size})"
                },
                selected = activeFilter == SteamPreviewFilter.PLAYED,
                onClick = { activeFilter = SteamPreviewFilter.PLAYED }
            )
            SteamFilterPill(
                label = when (lang) {
                    AppLanguage.TR -> "Tümü (${games.size})"
                    AppLanguage.EN -> "All (${games.size})"
                    AppLanguage.DE -> "Alle (${games.size})"
                },
                selected = activeFilter == SteamPreviewFilter.ALL,
                onClick = { activeFilter = SteamPreviewFilter.ALL }
            )
            SteamFilterPill(
                label = when (lang) {
                    AppLanguage.TR -> "Yeni"
                    AppLanguage.EN -> "New"
                    AppLanguage.DE -> "Neu"
                },
                selected = activeFilter == SteamPreviewFilter.NEW_ONLY,
                onClick = { activeFilter = SteamPreviewFilter.NEW_ONLY }
            )
        }

        if (games.size > 10) {
            OutlinedTextField(
                value = searchFilter,
                onValueChange = { searchFilter = it },
                singleLine = true,
                placeholder = {
                    Text(
                        when (lang) {
                            AppLanguage.TR -> "Kütüphanede oyun ara..."
                            AppLanguage.EN -> "Filter Steam games..."
                            AppLanguage.DE -> "Spiele filtern..."
                        }
                    )
                },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = when (lang) {
                    AppLanguage.TR -> "${selectedList.size} seçili ($selectedHours sa)"
                    AppLanguage.EN -> "${selectedList.size} selected ($selectedHours hrs)"
                    AppLanguage.DE -> "${selectedList.size} gewählt ($selectedHours Std.)"
                },
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = when (lang) {
                        AppLanguage.TR -> "Görünenleri Seç"
                        AppLanguage.EN -> "Select Shown"
                        AppLanguage.DE -> "Alle wählen"
                    },
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = SteamCyan,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable {
                            selectedAppIds = selectedAppIds + visibleGames.map { it.appId }
                        }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
                Text(
                    text = when (lang) {
                        AppLanguage.TR -> "Temizle"
                        AppLanguage.EN -> "Clear"
                        AppLanguage.DE -> "Leeren"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { selectedAppIds = emptySet() }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        // Smooth 60fps Scrollable Games Preview List (full flexible height, zero swipe-dismiss conflict)
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 2.dp)
        ) {
            items(
                items = visibleGames,
                key = { it.appId },
                contentType = { "steam_game_row" }
            ) { game ->
                val isSelected = game.appId in selectedAppIds
                val alreadyInArchive = existingLibraryMap.containsKey(game.resolvedMediaId)
                val effectiveStatus = resolveStatusFor(game)
                val isCustom = customStatuses[game.appId] != null
                val showInlineStatusBar = statusMode == SteamStatusMode.MANUAL || expandedStatusAppId == game.appId

                SteamGamePreviewRow(
                    game = game,
                    isSelected = isSelected,
                    alreadyInArchive = alreadyInArchive,
                    effectiveStatus = effectiveStatus,
                    isSmartMode = statusMode == SteamStatusMode.SMART_SUGGEST,
                    showSuggestionReason = statusMode == SteamStatusMode.SMART_SUGGEST && !isCustom && game.suggestionReason.isNotBlank(),
                    showInlineStatusBar = showInlineStatusBar,
                    lang = lang,
                    strings = s,
                    onToggleSelect = {
                        selectedAppIds = if (isSelected) selectedAppIds - game.appId else selectedAppIds + game.appId
                    },
                    onToggleExpandStatus = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        expandedStatusAppId = if (expandedStatusAppId == game.appId) null else game.appId
                    },
                    onSelectStatus = { st ->
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        customStatuses[game.appId] = st
                        selectedAppIds = selectedAppIds + game.appId
                        if (statusMode == SteamStatusMode.SMART_SUGGEST) {
                            expandedStatusAppId = null
                        }
                    }
                )
            }
        }

        // Primary Import CTA — applies each game's exact chosen status!
        Button(
            onClick = {
                val finalized = selectedList.map { g ->
                    g.copy(suggestedStatus = resolveStatusFor(g))
                }
                onImport(finalized)
            },
            enabled = selectedList.isNotEmpty(),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("steam_import_selected_button")
        ) {
            Icon(Icons.Rounded.CloudDownload, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                text = when (lang) {
                    AppLanguage.TR -> "${selectedList.size} Oyunu Arşive Aktar"
                    AppLanguage.EN -> "Import ${selectedList.size} Games to Archive"
                    AppLanguage.DE -> "${selectedList.size} Spiele importieren"
                },
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
        }
    }
}

@Composable
private fun SteamGamePreviewRow(
    game: SteamOwnedGame,
    isSelected: Boolean,
    alreadyInArchive: Boolean,
    effectiveStatus: TrackingStatus,
    isSmartMode: Boolean,
    showSuggestionReason: Boolean,
    showInlineStatusBar: Boolean,
    lang: AppLanguage,
    strings: AppStrings,
    onToggleSelect: () -> Unit,
    onToggleExpandStatus: () -> Unit,
    onSelectStatus: (TrackingStatus) -> Unit
) {
    val ext = LocalArsivimColors.current
    Surface(
        color = if (isSelected) ElectricViolet.copy(alpha = 0.11f) else ext.elevatedSurface,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                if (isSelected) ElectricViolet.copy(alpha = 0.45f) else ext.borderSubtle,
                RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onToggleSelect)
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SteamGameRowThumbnail(
                    posterUrl = game.posterUrl,
                    fallbackPosterUrl = game.fallbackPosterUrl,
                    contentDescription = game.name
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = game.name,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(3.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = SteamCyan,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = game.playtimeHoursFormatted,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = SteamCyan
                        )
                        if (isSmartMode) {
                            Surface(
                                color = effectiveStatus.color.copy(alpha = 0.2f),
                                shape = CircleShape,
                                modifier = Modifier
                                    .border(0.75.dp, effectiveStatus.color.copy(alpha = 0.55f), CircleShape)
                                    .clip(CircleShape)
                                    .clickable(onClick = onToggleExpandStatus)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = effectiveStatus.localizedLabel(MediaType.GAME, strings),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = effectiveStatus.color
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.ExpandMore,
                                        contentDescription = null,
                                        tint = effectiveStatus.color,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }
                        if (alreadyInArchive) {
                            Surface(
                                color = StatusCompleted.copy(alpha = 0.14f),
                                shape = CircleShape
                            ) {
                                Text(
                                    text = when (lang) {
                                        AppLanguage.TR -> "Arşivde"
                                        AppLanguage.EN -> "Saved"
                                        AppLanguage.DE -> "Im Archiv"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    color = StatusCompleted,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                    if (showSuggestionReason) {
                        Text(
                            text = game.suggestionReason,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Checkbox(
                    checked = isSelected,
                    onCheckedChange = { onToggleSelect() },
                    colors = CheckboxDefaults.colors(checkedColor = ElectricViolet)
                )
            }

            if (showInlineStatusBar) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    STEAM_STATUS_OPTIONS.forEach { st ->
                        val chosen = effectiveStatus == st
                        val shortLabel = when (st) {
                            TrackingStatus.IN_PROGRESS -> when (lang) {
                                AppLanguage.TR -> "Oynuyorum"
                                AppLanguage.EN -> "Playing"
                                AppLanguage.DE -> "Spiele"
                            }
                            TrackingStatus.COMPLETED -> when (lang) {
                                AppLanguage.TR -> "Bitirdim"
                                AppLanguage.EN -> "Done"
                                AppLanguage.DE -> "Fertig"
                            }
                            TrackingStatus.WISHLIST -> when (lang) {
                                AppLanguage.TR -> "İstek"
                                AppLanguage.EN -> "Backlog"
                                AppLanguage.DE -> "Liste"
                            }
                            TrackingStatus.DROPPED -> when (lang) {
                                AppLanguage.TR -> "Bıraktım"
                                AppLanguage.EN -> "Dropped"
                                AppLanguage.DE -> "Abgebr."
                            }
                        }
                        Surface(
                            color = if (chosen) st.color.copy(alpha = 0.24f) else MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(32.dp)
                                .border(
                                    1.dp,
                                    if (chosen) st.color else ext.borderSubtle,
                                    RoundedCornerShape(8.dp)
                                )
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onSelectStatus(st) }
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 2.dp)) {
                                Text(
                                    text = shortLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        fontWeight = if (chosen) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (chosen) st.color else MaterialTheme.colorScheme.onSurfaceVariant,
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

/**
 * Ultra-lightweight downsampled thumbnail for smooth 60fps scrolling inside Steam LazyColumn
 * (avoids SubcomposeAsyncImage and infinite shimmer animations per list item).
 */
@Composable
private fun SteamGameRowThumbnail(
    posterUrl: String,
    fallbackPosterUrl: String,
    contentDescription: String
) {
    val context = LocalContext.current
    var useFallback by remember(posterUrl) { mutableStateOf(false) }
    val activeUrl = if (useFallback) fallbackPosterUrl else posterUrl
    val placeholderPainter = remember { ColorPainter(SteamThumbBg) }
    val request = remember(activeUrl) {
        ImageRequest.Builder(context)
            .data(activeUrl)
            .size(120, 180)
            .crossfade(false)
            .build()
    }
    AsyncImage(
        model = request,
        contentDescription = contentDescription,
        placeholder = placeholderPainter,
        error = placeholderPainter,
        fallback = placeholderPainter,
        contentScale = ContentScale.Crop,
        onError = {
            if (!useFallback && fallbackPosterUrl != posterUrl) {
                useFallback = true
            }
        },
        modifier = Modifier
            .width(38.dp)
            .aspectRatio(2f / 3f)
            .clip(RoundedCornerShape(7.dp))
            .background(SteamThumbBg)
    )
}

@Composable
private fun SteamFilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val ext = LocalArsivimColors.current
    Surface(
        color = if (selected) SteamCyan.copy(alpha = 0.22f) else ext.elevatedSurface,
        shape = CircleShape,
        modifier = Modifier
            .border(1.dp, if (selected) SteamCyan else ext.borderSubtle, CircleShape)
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) SteamCyan else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
        )
    }
}

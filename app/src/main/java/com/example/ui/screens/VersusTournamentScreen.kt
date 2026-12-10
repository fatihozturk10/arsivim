package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.data.MediaItem
import com.example.data.MediaType
import com.example.data.TierRow
import com.example.data.TournamentPoolSource
import com.example.data.TournamentResult
import com.example.data.TournamentState
import com.example.data.UserMediaEntry
import com.example.data.VersusMatchup
import com.example.data.VersusTournamentEngine
import com.example.ui.components.PosterArtwork
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.appStrings
import com.example.ui.i18n.localizedSingular
import com.example.ui.i18n.localizedTitle
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ElectricVioletBright
import com.example.ui.theme.LocalArsivimColors
import com.example.ui.theme.StarGold
import com.example.ui.theme.parseHexColor
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class TournamentPhase {
    SETUP,
    PICKER,
    BATTLE,
    RESULTS
}

@Composable
fun VersusTournamentScreen(
    catalog: List<MediaItem>,
    library: List<UserMediaEntry>,
    initialCategory: MediaType? = null,
    onBack: () -> Unit,
    onSaveAsTierList: (title: String, category: String, rows: List<TierRow>) -> Unit
) {
    val lang = LocalAppLanguage.current
    val ext = LocalArsivimColors.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var phase by remember { mutableStateOf(TournamentPhase.SETUP) }
    var selectedCategory by remember { mutableStateOf(initialCategory) }

    val initialSource = remember(library, initialCategory) {
        val libCount = VersusTournamentEngine.resolveEligiblePool(
            catalog = catalog,
            library = library,
            source = TournamentPoolSource.MY_LIBRARY,
            category = initialCategory
        ).size
        if (libCount >= 4) TournamentPoolSource.MY_LIBRARY else TournamentPoolSource.FULL_CATALOG
    }
    var selectedSource by remember { mutableStateOf(initialSource) }

    val eligiblePool = remember(catalog, library, selectedSource, selectedCategory) {
        VersusTournamentEngine.resolveEligiblePool(
            catalog = catalog,
            library = library,
            source = selectedSource,
            category = selectedCategory
        )
    }

    val libraryCountsBySource = remember(catalog, library, selectedCategory) {
        mapOf(
            TournamentPoolSource.MY_LIBRARY to VersusTournamentEngine.resolveEligiblePool(
                catalog, library, TournamentPoolSource.MY_LIBRARY, selectedCategory
            ).size,
            TournamentPoolSource.COMPLETED_ONLY to VersusTournamentEngine.resolveEligiblePool(
                catalog, library, TournamentPoolSource.COMPLETED_ONLY, selectedCategory
            ).size,
            TournamentPoolSource.FULL_CATALOG to VersusTournamentEngine.resolveEligiblePool(
                catalog, library, TournamentPoolSource.FULL_CATALOG, selectedCategory
            ).size
        )
    }

    val sizeOptions = remember(eligiblePool.size) {
        val raw = VersusTournamentEngine.buildSizeOptions(eligiblePool.size)
        if (eligiblePool.size > 8 && eligiblePool.size in raw) {
            listOf(eligiblePool.size) + raw.filter { it != eligiblePool.size }
        } else {
            raw
        }
    }

    var customSelectedIds by remember(selectedCategory, selectedSource) {
        mutableStateOf<Set<String>?>(null)
    }

    val customSelectedPool = remember(eligiblePool, customSelectedIds) {
        val ids = customSelectedIds ?: return@remember emptyList()
        eligiblePool.filter { it.first.id in ids }
    }

    var selectedSize by remember(sizeOptions) {
        val defaultPick = when {
            8 in sizeOptions -> 8
            16 in sizeOptions -> 16
            else -> sizeOptions.lastOrNull() ?: 4
        }
        mutableIntStateOf(defaultPick)
    }

    // Active tournament state + undo stack (capped to last 50 picks for 200+ marathons)
    var activeState by remember { mutableStateOf<TournamentState?>(null) }
    var historyStack by remember { mutableStateOf<List<TournamentState>>(emptyList()) }
    var pickingWinnerId by remember { mutableStateOf<String?>(null) }
    var finishedResult by remember { mutableStateOf<TournamentResult?>(null) }

    fun startTournament(overridePool: List<Pair<MediaItem, UserMediaEntry?>>? = null) {
        val useCustom = overridePool != null || customSelectedIds != null
        val poolToUse = overridePool ?: if (customSelectedIds != null) customSelectedPool else eligiblePool
        val targetCount = if (useCustom) poolToUse.size else selectedSize
        val created = VersusTournamentEngine.createTournament(
            pool = poolToUse,
            targetSize = targetCount
        ) ?: return
        activeState = created
        historyStack = emptyList()
        pickingWinnerId = null
        finishedResult = null
        phase = TournamentPhase.BATTLE
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    fun pickWinner(winnerId: String) {
        val current = activeState ?: return
        if (pickingWinnerId != null || current.isFinished) return
        pickingWinnerId = winnerId
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        scope.launch {
            delay(230)
            val next = VersusTournamentEngine.recordPick(current, winnerId)
            historyStack = (historyStack + current).takeLast(50)
            activeState = next
            pickingWinnerId = null
            if (next.isFinished) {
                finishedResult = VersusTournamentEngine.buildResult(next)
                phase = TournamentPhase.RESULTS
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            }
        }
    }

    fun undoLastPick() {
        if (pickingWinnerId != null || historyStack.isEmpty()) return
        val previous = historyStack.last()
        historyStack = historyStack.dropLast(1)
        activeState = previous
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    BackHandler {
        when (phase) {
            TournamentPhase.SETUP -> onBack()
            TournamentPhase.PICKER -> phase = TournamentPhase.SETUP
            TournamentPhase.BATTLE -> {
                activeState = null
                historyStack = emptyList()
                pickingWinnerId = null
                phase = TournamentPhase.SETUP
            }
            TournamentPhase.RESULTS -> {
                phase = TournamentPhase.SETUP
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AnimatedContent(
            targetState = phase,
            transitionSpec = {
                (fadeIn(tween(240)) + scaleIn(initialScale = 0.97f, animationSpec = tween(240))) togetherWith
                    fadeOut(tween(180))
            },
            label = "versus_phase_transition",
            modifier = Modifier.fillMaxSize()
        ) { currentPhase ->
            when (currentPhase) {
                TournamentPhase.SETUP -> VersusSetupView(
                    lang = lang,
                    selectedCategory = selectedCategory,
                    selectedSource = selectedSource,
                    selectedSize = selectedSize,
                    sizeOptions = sizeOptions,
                    sourceCounts = libraryCountsBySource,
                    previewPool = if (customSelectedIds != null) customSelectedPool else eligiblePool,
                    totalEligibleCount = eligiblePool.size,
                    customSelectedCount = customSelectedIds?.let { customSelectedPool.size },
                    onSelectCategory = { selectedCategory = it },
                    onSelectSource = { selectedSource = it },
                    onSelectSize = {
                        customSelectedIds = null
                        selectedSize = it
                    },
                    onOpenCustomPicker = { phase = TournamentPhase.PICKER },
                    onClearCustomSelection = { customSelectedIds = null },
                    onStart = { startTournament() },
                    onBack = onBack
                )

                TournamentPhase.PICKER -> VersusContenderPickerView(
                    lang = lang,
                    pool = eligiblePool,
                    initialSelectedIds = customSelectedIds ?: emptySet(),
                    onConfirmSelection = { pickedIds ->
                        customSelectedIds = pickedIds
                        phase = TournamentPhase.SETUP
                    },
                    onConfirmAndStart = { pickedIds ->
                        customSelectedIds = pickedIds
                        val pickedPool = eligiblePool.filter { it.first.id in pickedIds }
                        startTournament(overridePool = pickedPool)
                    },
                    onBack = { phase = TournamentPhase.SETUP }
                )

                TournamentPhase.BATTLE -> {
                    val state = activeState
                    val matchup = state?.currentMatchup
                    if (state != null && matchup != null) {
                        VersusBattleArenaView(
                            lang = lang,
                            state = state,
                            matchup = matchup,
                            pickingWinnerId = pickingWinnerId,
                            canUndo = historyStack.isNotEmpty() && pickingWinnerId == null,
                            onPick = { pickWinner(it) },
                            onUndo = { undoLastPick() },
                            onExit = {
                                activeState = null
                                historyStack = emptyList()
                                pickingWinnerId = null
                                phase = TournamentPhase.SETUP
                            }
                        )
                    }
                }

                TournamentPhase.RESULTS -> {
                    val result = finishedResult
                    if (result != null) {
                        VersusTournamentResultsView(
                            lang = lang,
                            result = result,
                            category = selectedCategory,
                            onSaveAsTierList = { customTitle ->
                                val catKey = selectedCategory?.name ?: "ALL"
                                onSaveAsTierList(customTitle, catKey, result.tierRows)
                            },
                            onPlayAgain = {
                                phase = TournamentPhase.SETUP
                            },
                            onBack = onBack
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VersusSetupView(
    lang: AppLanguage,
    selectedCategory: MediaType?,
    selectedSource: TournamentPoolSource,
    selectedSize: Int,
    sizeOptions: List<Int>,
    sourceCounts: Map<TournamentPoolSource, Int>,
    previewPool: List<Pair<MediaItem, UserMediaEntry?>>,
    totalEligibleCount: Int,
    customSelectedCount: Int?,
    onSelectCategory: (MediaType?) -> Unit,
    onSelectSource: (TournamentPoolSource) -> Unit,
    onSelectSize: (Int) -> Unit,
    onOpenCustomPicker: () -> Unit,
    onClearCustomSelection: () -> Unit,
    onStart: () -> Unit,
    onBack: () -> Unit
) {
    val ext = LocalArsivimColors.current
    val haptic = LocalHapticFeedback.current
    val effectiveCount = customSelectedCount ?: selectedSize
    val canStart = previewPool.size >= 2 && effectiveCount >= 2

    val titleText = when (lang) {
        AppLanguage.TR -> "Bire Bir Kapışma"
        AppLanguage.EN -> "Head-to-Head Versus"
        AppLanguage.DE -> "1-gegen-1 Turnier"
    }
    val subtitleText = when (lang) {
        AppLanguage.TR -> "İkişer ikişer favorini seç; birkaç tur sonunda gerçek sıralaman ve Tier List'in otomatik çıksın."
        AppLanguage.EN -> "Pick your favorite in rapid 1v1 matchups to automatically build your true ranking and Tier List."
        AppLanguage.DE -> "Wähle deinen Favoriten im 1-gegen-1-Duell und erstelle automatisch dein Ranking & deine Tier List."
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        LazyColumn(
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter)
        ) {
            // Top Header
            item(key = "setup_topbar") {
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
                            .testTag("versus_setup_back")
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
                                AppLanguage.TR -> "TURNUVA MODU"
                                AppLanguage.EN -> "TOURNAMENT MODE"
                                AppLanguage.DE -> "TURNIERMODUS"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.2.sp
                            ),
                            color = StarGold
                        )
                        Text(
                            text = titleText,
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }

            // Hero Card with Mini Poster Preview Fan
            item(key = "setup_hero") {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.Transparent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            Brush.linearGradient(
                                listOf(
                                    ElectricViolet.copy(alpha = 0.65f),
                                    StarGold.copy(alpha = 0.55f)
                                )
                            ),
                            RoundedCornerShape(22.dp)
                        )
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    ElectricViolet.copy(alpha = if (ext.isDark) 0.24f else 0.14f),
                                    MaterialTheme.colorScheme.surface,
                                    StarGold.copy(alpha = if (ext.isDark) 0.16f else 0.10f)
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
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(StarGold.copy(alpha = 0.18f))
                                    .border(1.dp, StarGold.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EmojiEvents,
                                    contentDescription = null,
                                    tint = StarGold,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Text(
                                text = subtitleText,
                                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        if (previewPool.isNotEmpty()) {
                            val showcase = previewPool.take(7)
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(showcase, key = { it.first.id }) { (item, _) ->
                                    Box(
                                        modifier = Modifier
                                            .width(56.dp)
                                            .aspectRatio(2f / 3f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .border(1.dp, ext.borderSubtle, RoundedCornerShape(10.dp))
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
            }

            // Category Filter
            item(key = "setup_category") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = when (lang) {
                            AppLanguage.TR -> "1. Kategori Seç"
                            AppLanguage.EN -> "1. Choose Category"
                            AppLanguage.DE -> "1. Kategorie wählen"
                        },
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    val categories: List<Pair<MediaType?, String>> = listOf(
                        null to when (lang) {
                            AppLanguage.TR -> "Tümü"
                            AppLanguage.EN -> "All"
                            AppLanguage.DE -> "Alle"
                        },
                        MediaType.GAME to when (lang) {
                            AppLanguage.TR -> "Oyunlar"
                            AppLanguage.EN -> "Games"
                            AppLanguage.DE -> "Spiele"
                        },
                        MediaType.MOVIE to when (lang) {
                            AppLanguage.TR -> "Filmler"
                            AppLanguage.EN -> "Movies"
                            AppLanguage.DE -> "Filme"
                        },
                        MediaType.SERIES to when (lang) {
                            AppLanguage.TR -> "Diziler"
                            AppLanguage.EN -> "Series"
                            AppLanguage.DE -> "Serien"
                        }
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        categories.forEach { (type, label) ->
                            val isSelected = selectedCategory == type
                            Surface(
                                color = if (isSelected) ElectricViolet else MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .border(
                                        1.dp,
                                        if (isSelected) ElectricVioletBright else ext.borderSubtle,
                                        RoundedCornerShape(14.dp)
                                    )
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSelectCategory(type)
                                    }
                                    .testTag("versus_cat_${type?.name ?: "ALL"}")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Pool Source Selector
            item(key = "setup_source") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = when (lang) {
                            AppLanguage.TR -> "2. Yarışacak Havuz"
                            AppLanguage.EN -> "2. Contender Pool"
                            AppLanguage.DE -> "2. Teilnehmer-Pool"
                        },
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    val sources = listOf(
                        Triple(
                            TournamentPoolSource.MY_LIBRARY,
                            when (lang) {
                                AppLanguage.TR -> "Arşivim"
                                AppLanguage.EN -> "My Archive"
                                AppLanguage.DE -> "Mein Archiv"
                            },
                            when (lang) {
                                AppLanguage.TR -> "Eklediğin ve Steam'den gelen tüm yapımlar"
                                AppLanguage.EN -> "All titles you logged or imported from Steam"
                                AppLanguage.DE -> "Alle von dir hinzugefügten & Steam-Titel"
                            }
                        ),
                        Triple(
                            TournamentPoolSource.COMPLETED_ONLY,
                            when (lang) {
                                AppLanguage.TR -> "Sadece Bitirdiklerim"
                                AppLanguage.EN -> "Completed Only"
                                AppLanguage.DE -> "Nur Abgeschlossene"
                            },
                            when (lang) {
                                AppLanguage.TR -> "Bitirdiğin/izlediğin yapımlar kapışır"
                                AppLanguage.EN -> "Only titles you've finished compete"
                                AppLanguage.DE -> "Nur abgeschlossene Titel treten an"
                            }
                        ),
                        Triple(
                            TournamentPoolSource.FULL_CATALOG,
                            when (lang) {
                                AppLanguage.TR -> "Arşiv + Popüler Katalog"
                                AppLanguage.EN -> "Archive + Full Catalog"
                                AppLanguage.DE -> "Archiv + Gesamtkatalog"
                            },
                            when (lang) {
                                AppLanguage.TR -> "Geniş turnuva için tüm seçkin yapımlar"
                                AppLanguage.EN -> "Full curated catalog for bigger brackets"
                                AppLanguage.DE -> "Großer kuratierter Katalog für mehr Runden"
                            }
                        )
                    )
                    sources.forEach { (src, title, desc) ->
                        val count = sourceCounts[src] ?: 0
                        val isSelected = selectedSource == src
                        val enabled = count >= 2
                        Surface(
                            color = if (isSelected) ElectricViolet.copy(alpha = if (ext.isDark) 0.18f else 0.10f)
                            else MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .alpha(if (enabled) 1f else 0.5f)
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) ext.accentBright else ext.borderSubtle,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(enabled = enabled) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectSource(src)
                                }
                                .testTag("versus_source_${src.name}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (isSelected) ext.accentBright else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (enabled) desc else when (lang) {
                                            AppLanguage.TR -> "En az 2 yapım gerekli"
                                            AppLanguage.EN -> "At least 2 titles needed"
                                            AppLanguage.DE -> "Mindestens 2 Titel nötig"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Surface(
                                    color = if (isSelected) ElectricViolet else ext.elevatedSurface,
                                    shape = CircleShape
                                ) {
                                    Text(
                                        text = "$count",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Tournament Size & Custom Contender Selection
            item(key = "setup_size") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = when (lang) {
                            AppLanguage.TR -> "3. Turnuva Boyutu & Katılımcılar"
                            AppLanguage.EN -> "3. Bracket Size & Contenders"
                            AppLanguage.DE -> "3. Turniergröße & Teilnehmer"
                        },
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    // Individual Contender Picker Card
                    val isCustomMode = customSelectedCount != null
                    Surface(
                        color = if (isCustomMode) {
                            ElectricViolet.copy(alpha = if (ext.isDark) 0.20f else 0.12f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(if (totalEligibleCount >= 2) 1f else 0.5f)
                            .border(
                                width = if (isCustomMode) 1.5.dp else 1.dp,
                                color = if (isCustomMode) ElectricVioletBright else ext.borderSubtle,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(enabled = totalEligibleCount >= 2) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onOpenCustomPicker()
                            }
                            .testTag("versus_open_custom_picker")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (isCustomMode) ElectricViolet
                                        else ElectricViolet.copy(alpha = 0.16f)
                                    )
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Checklist,
                                    contentDescription = null,
                                    tint = if (isCustomMode) Color.White else ext.accentBright,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isCustomMode) {
                                        when (lang) {
                                            AppLanguage.TR -> "Özel Seçim: $customSelectedCount Yapım"
                                            AppLanguage.EN -> "Custom Pick: $customSelectedCount Titles"
                                            AppLanguage.DE -> "Eigene Wahl: $customSelectedCount Titel"
                                        }
                                    } else {
                                        when (lang) {
                                            AppLanguage.TR -> "Katılımcıları Tek Tek Seç"
                                            AppLanguage.EN -> "Pick Contenders Individually"
                                            AppLanguage.DE -> "Teilnehmer einzeln wählen"
                                        }
                                    },
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (isCustomMode) ext.accentBright else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isCustomMode) {
                                        val duelCount = (customSelectedCount - 1).coerceAtLeast(1)
                                        when (lang) {
                                            AppLanguage.TR -> "$duelCount kapışma • Düzenlemek için dokun"
                                            AppLanguage.EN -> "$duelCount duels • Tap to edit picks"
                                            AppLanguage.DE -> "$duelCount Duelle • Tippen zum Bearbeiten"
                                        }
                                    } else {
                                        when (lang) {
                                            AppLanguage.TR -> "$totalEligibleCount yapım arasından istediklerini işaretle"
                                            AppLanguage.EN -> "Hand-pick exact titles from all $totalEligibleCount"
                                            AppLanguage.DE -> "Wähle genau aus allen $totalEligibleCount Titeln"
                                        }
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isCustomMode) {
                                IconButton(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onClearCustomSelection()
                                    },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(ext.elevatedSurface)
                                        .testTag("versus_clear_custom_selection")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = when (lang) {
                                            AppLanguage.TR -> "Özel seçimi kaldır"
                                            AppLanguage.EN -> "Clear custom picks"
                                            AppLanguage.DE -> "Auswahl zurücksetzen"
                                        },
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            } else {
                                Surface(
                                    color = ElectricViolet.copy(alpha = 0.16f),
                                    shape = CircleShape
                                ) {
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.TR -> "Seç"
                                            AppLanguage.EN -> "Pick"
                                            AppLanguage.DE -> "Wählen"
                                        },
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = ext.accentBright,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (sizeOptions.isEmpty()) {
                        Text(
                            text = when (lang) {
                                AppLanguage.TR -> "Bu filtrede en az 2 yapım bulunamadı. Farklı bir kategori veya havuz seç."
                                AppLanguage.EN -> "Need at least 2 titles for this filter. Try another category or pool."
                                AppLanguage.DE -> "Mindestens 2 Titel für diesen Filter nötig. Wähle eine andere Option."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    } else {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(sizeOptions, key = { it }) { size ->
                                val isFullPoolChip = size == totalEligibleCount && totalEligibleCount > 4
                                val isSelected = customSelectedCount == null && selectedSize == size
                                val matchCount = size - 1
                                Surface(
                                    color = when {
                                        isSelected -> StarGold.copy(alpha = if (ext.isDark) 0.22f else 0.16f)
                                        isFullPoolChip -> ElectricViolet.copy(alpha = if (ext.isDark) 0.14f else 0.08f)
                                        else -> MaterialTheme.colorScheme.surface
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .widthIn(min = 100.dp)
                                        .border(
                                            width = if (isSelected) 1.5.dp else 1.dp,
                                            color = when {
                                                isSelected -> StarGold
                                                isFullPoolChip -> ElectricVioletBright.copy(alpha = 0.55f)
                                                else -> ext.borderSubtle
                                            },
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onSelectSize(size)
                                        }
                                        .testTag(if (isFullPoolChip) "versus_size_all" else "versus_size_$size")
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                                    ) {
                                        Text(
                                            text = if (isFullPoolChip) {
                                                when (lang) {
                                                    AppLanguage.TR -> "Tümü ($size)"
                                                    AppLanguage.EN -> "All ($size)"
                                                    AppLanguage.DE -> "Alle ($size)"
                                                }
                                            } else {
                                                when (lang) {
                                                    AppLanguage.TR -> "${size}'li"
                                                    AppLanguage.EN -> "$size Titles"
                                                    AppLanguage.DE -> "$size Titel"
                                                }
                                            },
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                            color = when {
                                                isSelected -> StarGold
                                                isFullPoolChip -> ext.accentBright
                                                else -> MaterialTheme.colorScheme.onSurface
                                            }
                                        )
                                        Text(
                                            text = when (lang) {
                                                AppLanguage.TR -> "$matchCount kapışma"
                                                AppLanguage.EN -> "$matchCount duels"
                                                AppLanguage.DE -> "$matchCount Duelle"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Sticky Bottom Start CTA
        Surface(
            color = MaterialTheme.colorScheme.background.copy(alpha = 0.94f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .border(0.5.dp, ext.borderSubtle, RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Button(
                    onClick = onStart,
                    enabled = canStart,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                        .height(56.dp)
                        .testTag("versus_start_button")
                ) {
                    Icon(Icons.Rounded.Bolt, contentDescription = null, tint = StarGold)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = when (lang) {
                            AppLanguage.TR -> "Turnuvayı Başlat ($effectiveCount Yapım)"
                            AppLanguage.EN -> "Start Tournament ($effectiveCount Titles)"
                            AppLanguage.DE -> "Turnier starten ($effectiveCount Titel)"
                        },
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun VersusBattleArenaView(
    lang: AppLanguage,
    state: TournamentState,
    matchup: VersusMatchup,
    pickingWinnerId: String?,
    canUndo: Boolean,
    onPick: (String) -> Unit,
    onUndo: () -> Unit,
    onExit: () -> Unit
) {
    val ext = LocalArsivimColors.current
    val isFinal = matchup.roundSize <= 2
    val roundLabel = localizedRoundName(matchup.roundSize, lang)
    val animatedProgress by animateFloatAsState(
        targetValue = state.progressFraction,
        animationSpec = tween(320),
        label = "versus_progress"
    )

    val vsPulseTransition = rememberInfiniteTransition(label = "vs_pulse")
    val vsScale by vsPulseTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "vs_scale"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Top HUD: Back, Round Badge, Undo
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onExit,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(ext.elevatedSurface)
                    .border(1.dp, ext.borderSubtle, CircleShape)
                    .testTag("versus_battle_exit")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = when (lang) {
                        AppLanguage.TR -> "Turnuvadan çık"
                        AppLanguage.EN -> "Exit tournament"
                        AppLanguage.DE -> "Turnier verlassen"
                    },
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    color = if (isFinal) StarGold.copy(alpha = 0.22f) else ElectricViolet.copy(alpha = 0.20f),
                    shape = CircleShape,
                    modifier = Modifier.border(
                        1.dp,
                        if (isFinal) StarGold else ext.accentBright,
                        CircleShape
                    )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        if (isFinal) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = StarGold,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = if (isFinal) roundLabel else "$roundLabel • ${matchup.matchIndexInRound}/${matchup.totalMatchesInRound}",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.6.sp
                            ),
                            color = if (isFinal) StarGold else ext.accentBright
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = when (lang) {
                        AppLanguage.TR -> "Hangisini daha çok seviyorsun? Dokun!"
                        AppLanguage.EN -> "Which one do you prefer? Tap to pick!"
                        AppLanguage.DE -> "Welches gefällt dir besser? Tippe!"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(
                onClick = onUndo,
                enabled = canUndo,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(ext.elevatedSurface)
                    .border(1.dp, ext.borderSubtle, CircleShape)
                    .alpha(if (canUndo) 1f else 0.4f)
                    .testTag("versus_undo_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Undo,
                    contentDescription = when (lang) {
                        AppLanguage.TR -> "Son seçimi geri al"
                        AppLanguage.EN -> "Undo last pick"
                        AppLanguage.DE -> "Letzte Wahl rückgängig"
                    },
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        // Progress Bar + Remaining Duels
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            LinearProgressIndicator(
                progress = { animatedProgress },
                color = if (isFinal) StarGold else ElectricViolet,
                trackColor = ext.elevatedSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = when (lang) {
                        AppLanguage.TR -> "Kapışma ${state.matchesPlayed + 1} / ${state.totalExpectedMatches}"
                        AppLanguage.EN -> "Duel ${state.matchesPlayed + 1} / ${state.totalExpectedMatches}"
                        AppLanguage.DE -> "Duell ${state.matchesPlayed + 1} / ${state.totalExpectedMatches}"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                val remaining = (state.totalExpectedMatches - state.matchesPlayed).coerceAtLeast(1)
                Text(
                    text = when (lang) {
                        AppLanguage.TR -> "Şampiyona $remaining maç"
                        AppLanguage.EN -> "$remaining duels to Champion"
                        AppLanguage.DE -> "Noch $remaining Duelle"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isFinal) StarGold else ext.accentBright
                )
            }
        }

        // Main Side-by-Side 2:3 Poster Duel Arena (posters fill 100% edge-to-edge with zero empty borders)
        BoxWithConstraints(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            val gap = 12.dp
            val infoPlateReserve = 108.dp
            val maxCardWidthByRow = ((maxWidth - gap) / 2f).coerceAtLeast(110.dp)
            val maxCardWidthByHeight = ((maxHeight - infoPlateReserve) * (2f / 3f)).coerceAtLeast(110.dp)
            val cardWidth = minOf(maxCardWidthByRow, maxCardWidthByHeight, 300.dp)

            val leftContender = state.contenders[matchup.left.id]
            val rightContender = state.contenders[matchup.right.id]

            AnimatedContent(
                targetState = "${matchup.roundNumber}_${matchup.matchIndexInRound}_${matchup.left.id}_${matchup.right.id}",
                transitionSpec = {
                    (fadeIn(tween(210)) + scaleIn(initialScale = 0.96f, animationSpec = tween(210))) togetherWith
                        fadeOut(tween(150))
                },
                label = "versus_matchup_swap",
                modifier = Modifier.fillMaxSize()
            ) { _ ->
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(gap, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ContenderDuelCard(
                            item = matchup.left,
                            userEntry = leftContender?.userEntry,
                            wins = leftContender?.wins ?: 0,
                            lang = lang,
                            isSelectedWinner = pickingWinnerId == matchup.left.id,
                            isDimmedLoser = pickingWinnerId != null && pickingWinnerId != matchup.left.id,
                            onClick = { onPick(matchup.left.id) },
                            modifier = Modifier
                                .width(cardWidth)
                                .testTag("versus_card_left")
                        )
                        ContenderDuelCard(
                            item = matchup.right,
                            userEntry = rightContender?.userEntry,
                            wins = rightContender?.wins ?: 0,
                            lang = lang,
                            isSelectedWinner = pickingWinnerId == matchup.right.id,
                            isDimmedLoser = pickingWinnerId != null && pickingWinnerId != matchup.right.id,
                            onClick = { onPick(matchup.right.id) },
                            modifier = Modifier
                                .width(cardWidth)
                                .testTag("versus_card_right")
                        )
                    }

                    // Center Glowing VS Medallion positioned over the poster split line
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .offset(y = (-42).dp)
                            .zIndex(5f)
                            .scale(vsScale)
                            .size(50.dp)
                            .shadow(16.dp, CircleShape, ambientColor = ElectricViolet, spotColor = StarGold)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    if (isFinal) listOf(StarGold, Color(0xFFFF6B35))
                                    else listOf(ElectricViolet, Color(0xFF4C1D95))
                                )
                            )
                            .border(2.5.dp, Color.White.copy(alpha = 0.90f), CircleShape)
                    ) {
                        Text(
                            text = "VS",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            ),
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ContenderDuelCard(
    item: MediaItem,
    userEntry: UserMediaEntry?,
    wins: Int,
    lang: AppLanguage,
    isSelectedWinner: Boolean,
    isDimmedLoser: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = appStrings()
    val accent = parseHexColor(item.accentHex)
    val cardScale by animateFloatAsState(
        targetValue = when {
            isSelectedWinner -> 1.035f
            isDimmedLoser -> 0.95f
            else -> 1f
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "contender_scale"
    )
    val cardAlpha by animateFloatAsState(
        targetValue = if (isDimmedLoser) 0.42f else 1f,
        animationSpec = tween(180),
        label = "contender_alpha"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            isSelectedWinner -> StarGold
            else -> accent.copy(alpha = 0.50f)
        },
        animationSpec = tween(160),
        label = "contender_border"
    )

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFF14141F),
        modifier = modifier
            .scale(cardScale)
            .alpha(cardAlpha)
            .shadow(
                elevation = if (isSelectedWinner) 22.dp else 10.dp,
                shape = RoundedCornerShape(20.dp),
                ambientColor = if (isSelectedWinner) StarGold else accent,
                spotColor = if (isSelectedWinner) StarGold else accent
            )
            .border(
                width = if (isSelectedWinner) 2.5.dp else 1.2.dp,
                color = borderColor,
                shape = RoundedCornerShape(20.dp)
            )
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
    ) {
        Box {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Full-bleed exact 2:3 poster box: fills 100% edge-to-edge with zero empty margins
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(2f / 3f)
                ) {
                    PosterArtwork(
                        item = item,
                        contentDescription = item.localizedTitle(s),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Subtle top vignette only for badge contrast
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .align(Alignment.TopCenter)
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Black.copy(alpha = 0.55f), Color.Transparent)
                                )
                            )
                    )

                    // Top corner badges: Win Streak (left) & Rating (right)
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .fillMaxWidth()
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (wins > 0) {
                            Surface(
                                color = Color.Black.copy(alpha = 0.68f),
                                shape = CircleShape,
                                modifier = Modifier.border(1.dp, StarGold.copy(alpha = 0.8f), CircleShape)
                            ) {
                                Text(
                                    text = when (lang) {
                                        AppLanguage.TR -> "${wins}G"
                                        AppLanguage.EN -> "${wins}W"
                                        AppLanguage.DE -> "${wins}S"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 10.sp
                                    ),
                                    color = StarGold,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                        } else {
                            Spacer(Modifier.width(1.dp))
                        }

                        val displayRating = userEntry?.rating?.takeIf { it > 0.0 }
                            ?: item.communityRating.takeIf { it > 0.0 }
                        if (displayRating != null) {
                            Surface(
                                color = Color.Black.copy(alpha = 0.68f),
                                shape = CircleShape,
                                modifier = Modifier.border(1.dp, StarGold.copy(alpha = 0.45f), CircleShape)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = StarGold,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Text(
                                        text = String.format(java.util.Locale.US, "%.1f", displayRating),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp
                                        ),
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }

                // Clean lower info plate (never overlaps or hides the poster artwork)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(94.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF171724), Color(0xFF10101A))
                            )
                        )
                        .padding(horizontal = 11.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = buildString {
                                append(item.type.localizedSingular(s).uppercase())
                                if (item.year > 0) append(" • ${item.year}")
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                letterSpacing = 0.5.sp
                            ),
                            color = accent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = item.localizedTitle(s),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                lineHeight = 18.sp
                            ),
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    val subtitleParts = buildList {
                        if (item.genres.isNotEmpty()) add(item.genres.first())
                        if (userEntry != null && userEntry.minutesSpent > 0L) {
                            add(userEntry.hoursFormatted)
                        }
                    }
                    if (subtitleParts.isNotEmpty()) {
                        Text(
                            text = subtitleParts.joinToString(" • "),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = Color.White.copy(alpha = 0.68f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Winner Selection Flash Overlay
            if (isSelectedWinner) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .matchParentSize()
                        .background(StarGold.copy(alpha = 0.24f))
                ) {
                    Surface(
                        color = StarGold,
                        shape = CircleShape,
                        shadowElevation = 12.dp
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFF1A1200),
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = when (lang) {
                                    AppLanguage.TR -> "SEÇİLDİ!"
                                    AppLanguage.EN -> "PICKED!"
                                    AppLanguage.DE -> "GEWÄHLT!"
                                },
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.6.sp
                                ),
                                color = Color(0xFF1A1200)
                            )
                        }
                    }
                }
            }
        }
    }
}

internal fun localizedRoundName(roundSize: Int, lang: AppLanguage): String = when {
    roundSize <= 2 -> when (lang) {
        AppLanguage.TR -> "BÜYÜK FİNAL"
        AppLanguage.EN -> "GRAND FINAL"
        AppLanguage.DE -> "GROSSES FINALE"
    }
    roundSize <= 4 -> when (lang) {
        AppLanguage.TR -> "YARI FİNAL"
        AppLanguage.EN -> "SEMIFINALS"
        AppLanguage.DE -> "HALBFINALE"
    }
    roundSize <= 8 -> when (lang) {
        AppLanguage.TR -> "ÇEYREK FİNAL"
        AppLanguage.EN -> "QUARTERFINALS"
        AppLanguage.DE -> "VIERTELFINALE"
    }
    roundSize <= 16 -> when (lang) {
        AppLanguage.TR -> "SON 16"
        AppLanguage.EN -> "ROUND OF 16"
        AppLanguage.DE -> "ACHTELFINALE"
    }
    else -> when (lang) {
        AppLanguage.TR -> "SON $roundSize"
        AppLanguage.EN -> "ROUND OF $roundSize"
        AppLanguage.DE -> "RUNDE DER $roundSize"
    }
}

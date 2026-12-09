package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Remove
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CatalogData
import com.example.data.ExportAspect
import com.example.data.ExportShareHelper
import com.example.data.FriendshipDoc
import com.example.data.FriendshipStatus
import com.example.data.GalaxyAnalysis
import com.example.data.GalaxyLayerFilter
import com.example.data.GalaxyQuadrant
import com.example.data.GalaxyStar
import com.example.data.MediaItem
import com.example.data.MediaType
import com.example.data.StarOwnership
import com.example.data.TasteGalaxyEngine
import com.example.data.TrackingStatus
import com.example.data.UnchartedIsland
import com.example.data.UserMediaEntry
import com.example.ui.components.PosterArtwork
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.appStrings
import com.example.ui.i18n.localizedSingular
import com.example.ui.i18n.localizedTitle
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ElectricVioletBright
import com.example.ui.theme.StarGold
import com.example.ui.theme.StatusCompleted
import com.example.ui.theme.parseHexColor
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private val GalaxyObsidian = Color(0xFF06060D)
private val GalaxyDeepIndigo = Color(0xFF0E0B22)
private val GalaxyVioletNebula = Color(0xFF8B6EFF)
private val GalaxyCyanNebula = Color(0xFF22D3EE)
private val GalaxyGoldOverlap = Color(0xFFFFC857)
private val GalaxyGlassBg = Color(0xCC121222)
private val GalaxyGlassBorder = Color(0x28FFFFFF)

@Composable
fun TasteGalaxyScreen(
    username: String,
    library: List<UserMediaEntry>,
    libraryMap: Map<String, UserMediaEntry>,
    catalog: List<MediaItem>,
    friends: List<FriendshipDoc>,
    initialFriendId: String? = null,
    onBack: () -> Unit,
    onOpenMedia: (MediaItem) -> Unit,
    onQuickWishlist: (MediaItem) -> Unit,
    onShowMessage: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    val s = appStrings()
    val lang = s.language
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current

    val acceptedFriends = remember(friends) {
        friends.filter { it.parsedStatus == FriendshipStatus.ACCEPTED }
    }

    var selectedFriendId by remember(initialFriendId) { mutableStateOf(initialFriendId) }
    val selectedFriend = remember(selectedFriendId, acceptedFriends) {
        acceptedFriends.firstOrNull { it.id == selectedFriendId }
    }

    var layerFilter by remember { mutableStateOf(GalaxyLayerFilter.ALL) }
    var typeFilter by remember { mutableStateOf<MediaType?>(null) }
    var selectedStarId by remember { mutableStateOf<String?>(null) }
    var showShareDialog by remember { mutableStateOf(false) }

    // Interactive camera state (zoom + pan)
    var zoom by remember { mutableFloatStateOf(1f) }
    var panX by remember { mutableFloatStateOf(0f) }
    var panY by remember { mutableFloatStateOf(0f) }

    val animZoom by animateFloatAsState(targetValue = zoom, animationSpec = tween(220), label = "galaxy_zoom")
    val animPanX by animateFloatAsState(targetValue = panX, animationSpec = tween(220), label = "galaxy_pan_x")
    val animPanY by animateFloatAsState(targetValue = panY, animationSpec = tween(220), label = "galaxy_pan_y")

    // Reset layer filter when returning to solo mode
    LaunchedEffect(selectedFriendId) {
        if (selectedFriendId == null && layerFilter != GalaxyLayerFilter.ALL) {
            layerFilter = GalaxyLayerFilter.ALL
        }
        selectedStarId = null
    }

    val analysis = remember(library, catalog, selectedFriend, typeFilter) {
        TasteGalaxyEngine.buildGalaxyAnalysis(
            library = library,
            catalog = catalog,
            selectedFriend = selectedFriend,
            typeFilter = typeFilter
        )
    }

    val visibleStars = remember(analysis, layerFilter) {
        when (layerFilter) {
            GalaxyLayerFilter.ALL -> analysis.stars
            GalaxyLayerFilter.OVERLAP -> analysis.sharedStars
            GalaxyLayerFilter.UNCHARTED -> analysis.unchartedStars
        }
    }

    val selectedStar = remember(selectedStarId, analysis.stars) {
        analysis.stars.firstOrNull { it.item.id == selectedStarId }
    }

    // Cosmic ambient animations
    val infinite = rememberInfiniteTransition(label = "galaxy_ambient")
    val pulsePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_phase"
    )
    val reticleAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "reticle_angle"
    )
    val friendPresenceAlpha by animateFloatAsState(
        targetValue = if (selectedFriend != null) 1f else 0f,
        animationSpec = tween(420, easing = FastOutSlowInEasing),
        label = "friend_overlay_alpha"
    )

    // Pre-computed deterministic ambient micro-stars
    val microStars = remember {
        List(70) { i ->
            val rx = (((i * 73 + 19) % 97) / 97f)
            val ry = (((i * 41 + 53) % 89) / 89f)
            val sz = 1.0f + ((i * 17) % 10) * 0.16f
            val phaseOffset = (i * 0.43f)
            Triple(Offset(rx, ry), sz, phaseOffset)
        }
    }

    val screenTitle = when (lang) {
        AppLanguage.TR -> "Zevk Galaksisi"
        AppLanguage.EN -> "Taste Galaxy"
        AppLanguage.DE -> "Geschmacks-Galaxie"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    0f to GalaxyObsidian,
                    0.48f to GalaxyDeepIndigo,
                    1f to GalaxyObsidian
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // 1. Top Cosmic Glass Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(GalaxyGlassBg)
                        .border(1.dp, GalaxyGlassBorder, CircleShape)
                        .testTag("galaxy_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = s.back,
                        tint = Color.White
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = screenTitle,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (selectedFriend != null) {
                            Surface(
                                color = GalaxyGoldOverlap.copy(alpha = 0.2f),
                                shape = CircleShape,
                                modifier = Modifier.border(1.dp, GalaxyGoldOverlap.copy(alpha = 0.5f), CircleShape)
                            ) {
                                Text(
                                    text = "${analysis.overlapPercent}%",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = GalaxyGoldOverlap,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    val subtitleText = if (selectedFriend != null) {
                        when (lang) {
                            AppLanguage.TR -> "@$username × @${selectedFriend.friendUsername} • ${analysis.unchartedStars.size} keşfedilmemiş yıldız"
                            AppLanguage.EN -> "@$username × @${selectedFriend.friendUsername} • ${analysis.unchartedStars.size} uncharted stars"
                            AppLanguage.DE -> "@$username × @${selectedFriend.friendUsername} • ${analysis.unchartedStars.size} unentdeckte Sterne"
                        }
                    } else {
                        analysis.dominantQuadrant.archetypeTitle(lang)
                    }
                    Text(
                        text = subtitleText,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFB4B4D4),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    color = ElectricViolet,
                    shape = CircleShape,
                    modifier = Modifier
                        .height(44.dp)
                        .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                        .clip(CircleShape)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            showShareDialog = true
                        }
                        .testTag("galaxy_share_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.IosShare,
                            contentDescription = s.share,
                            tint = Color.White,
                            modifier = Modifier.size(17.dp)
                        )
                        Text(
                            text = s.share,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }
            }

            // 2. Friend Overlay Switcher Strip
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item(key = "solo_pill") {
                    val isSolo = selectedFriendId == null
                    val soloLabel = when (lang) {
                        AppLanguage.TR -> "Sadece Ben"
                        AppLanguage.EN -> "Solo Map"
                        AppLanguage.DE -> "Nur ich"
                    }
                    Surface(
                        color = if (isSolo) ElectricViolet.copy(alpha = 0.28f) else GalaxyGlassBg,
                        shape = CircleShape,
                        modifier = Modifier
                            .border(
                                width = if (isSolo) 1.5.dp else 1.dp,
                                color = if (isSolo) ElectricVioletBright else GalaxyGlassBorder,
                                shape = CircleShape
                            )
                            .clip(CircleShape)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedFriendId = null
                            }
                            .testTag("galaxy_friend_solo")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(GalaxyVioletNebula)
                            )
                            Text(
                                text = soloLabel,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (isSolo) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (isSolo) Color.White else Color(0xFFB8B8D0)
                            )
                        }
                    }
                }

                items(acceptedFriends, key = { it.id }) { friend ->
                    val isSelected = selectedFriendId == friend.id
                    val avatarColor = parseHexColor(
                        CatalogData.avatarPaletteHex[friend.friendAvatarIndex.toInt().coerceIn(0, CatalogData.avatarPaletteHex.lastIndex)]
                    )
                    Surface(
                        color = if (isSelected) GalaxyCyanNebula.copy(alpha = 0.20f) else GalaxyGlassBg,
                        shape = CircleShape,
                        modifier = Modifier
                            .border(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) GalaxyCyanNebula else GalaxyGlassBorder,
                                shape = CircleShape
                            )
                            .clip(CircleShape)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedFriendId = if (isSelected) null else friend.id
                            }
                            .testTag("galaxy_friend_${friend.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 6.dp, end = 12.dp, top = 5.dp, bottom = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(avatarColor.copy(alpha = 0.28f))
                                    .border(1.dp, avatarColor, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = friend.friendDisplayName.take(1).uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = avatarColor
                                )
                            }
                            Text(
                                text = friend.friendDisplayName.substringBefore(" "),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (isSelected) Color.White else Color(0xFFD0D0E4)
                            )
                            Text(
                                text = "${friend.compatibilityScore}%",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = if (isSelected) GalaxyCyanNebula else Color(0xFF8C8CA8)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // 3. Layer Filter + Media Type Filter Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (selectedFriend != null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(
                            GalaxyLayerFilter.ALL to when (lang) {
                                AppLanguage.TR -> "Tümü"
                                AppLanguage.EN -> "All"
                                AppLanguage.DE -> "Alle"
                            },
                            GalaxyLayerFilter.OVERLAP to when (lang) {
                                AppLanguage.TR -> "Ortak"
                                AppLanguage.EN -> "Shared"
                                AppLanguage.DE -> "Geteilt"
                            },
                            GalaxyLayerFilter.UNCHARTED to when (lang) {
                                AppLanguage.TR -> "Adalar (${analysis.unchartedStars.size})"
                                AppLanguage.EN -> "Islands (${analysis.unchartedStars.size})"
                                AppLanguage.DE -> "Inseln (${analysis.unchartedStars.size})"
                            }
                        ).forEach { (filter, label) ->
                            val active = layerFilter == filter
                            val pillColor by animateColorAsState(
                                targetValue = when {
                                    !active -> GalaxyGlassBg
                                    filter == GalaxyLayerFilter.OVERLAP -> GalaxyGoldOverlap.copy(alpha = 0.24f)
                                    filter == GalaxyLayerFilter.UNCHARTED -> GalaxyCyanNebula.copy(alpha = 0.24f)
                                    else -> ElectricViolet.copy(alpha = 0.28f)
                                },
                                animationSpec = tween(180),
                                label = "layer_pill_bg"
                            )
                            val borderColor = when {
                                !active -> GalaxyGlassBorder
                                filter == GalaxyLayerFilter.OVERLAP -> GalaxyGoldOverlap
                                filter == GalaxyLayerFilter.UNCHARTED -> GalaxyCyanNebula
                                else -> ElectricVioletBright
                            }
                            Surface(
                                color = pillColor,
                                shape = CircleShape,
                                modifier = Modifier
                                    .border(1.dp, borderColor, CircleShape)
                                    .clip(CircleShape)
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        layerFilter = filter
                                    }
                                    .testTag("galaxy_layer_${filter.name.lowercase()}")
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (active) Color.White else Color(0xFFA6A6C2),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                } else {
                    // Subtle preview pill or coordinate subtitle in solo mode
                    Text(
                        text = if (analysis.isPreviewMode) {
                            when (lang) {
                                AppLanguage.TR -> "Örnek galaksi • Arşivine ekledikçe şekillenir"
                                AppLanguage.EN -> "Preview galaxy • Evolves as you track titles"
                                AppLanguage.DE -> "Vorschau-Galaxie • Wächst mit deinem Archiv"
                            }
                        } else {
                            when (lang) {
                                AppLanguage.TR -> "${analysis.myStars.size} yıldız • Ton × Tempo haritası"
                                AppLanguage.EN -> "${analysis.myStars.size} stars • Tone × Pace map"
                                AppLanguage.DE -> "${analysis.myStars.size} Sterne • Ton × Tempo-Karte"
                            }
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF9A9AC0),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }

                // Media Type Cycle Filter Pill
                val typeLabel = when (typeFilter) {
                    null -> s.all
                    MediaType.GAME -> MediaType.GAME.localizedSingular(s)
                    MediaType.MOVIE -> MediaType.MOVIE.localizedSingular(s)
                    MediaType.SERIES -> MediaType.SERIES.localizedSingular(s)
                }
                Surface(
                    color = if (typeFilter != null) ElectricViolet.copy(alpha = 0.25f) else GalaxyGlassBg,
                    shape = CircleShape,
                    modifier = Modifier
                        .border(
                            1.dp,
                            if (typeFilter != null) ElectricVioletBright else GalaxyGlassBorder,
                            CircleShape
                        )
                        .clip(CircleShape)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            typeFilter = when (typeFilter) {
                                null -> MediaType.GAME
                                MediaType.GAME -> MediaType.MOVIE
                                MediaType.MOVIE -> MediaType.SERIES
                                MediaType.SERIES -> null
                            }
                            selectedStarId = null
                        }
                        .testTag("galaxy_type_filter")
                ) {
                    Text(
                        text = typeLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // 4. Interactive 2D Astronomical Galaxy Viewport
            var canvasSize by remember { mutableStateOf(IntSize.Zero) }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 12.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color(0xFF141130), Color(0xFF090814), Color(0xFF05050A))
                        )
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(24.dp))
                    .onSizeChanged { canvasSize = it }
                    .testTag("galaxy_canvas")
            ) {
                // Gesture + Star Map Canvas
                val hitRadiusPx = with(density) { 28.dp.toPx() }
                val padPx = with(density) { 38.dp.toPx() }

                fun starToCanvas(toneX: Float, paceY: Float, w: Float, h: Float, z: Float, px: Float, py: Float): Offset {
                    val innerW = (w - padPx * 2f).coerceAtLeast(1f)
                    val innerH = (h - padPx * 2f).coerceAtLeast(1f)
                    val baseX = padPx + toneX * innerW
                    // paceY = 1.0 is TOP (High Tempo), paceY = 0.0 is BOTTOM (Atmospheric)
                    val baseY = padPx + (1f - paceY) * innerH
                    val cx = w / 2f
                    val cy = h / 2f
                    return Offset(
                        x = cx + (baseX - cx) * z + px,
                        y = cy + (baseY - cy) * z + py
                    )
                }

                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(visibleStars, canvasSize, animZoom, animPanX, animPanY) {
                            detectTapGestures { tapOffset ->
                                val w = canvasSize.width.toFloat()
                                val h = canvasSize.height.toFloat()
                                if (w <= 0f || h <= 0f) return@detectTapGestures

                                var bestStar: GalaxyStar? = null
                                var bestDist = hitRadiusPx
                                visibleStars.forEach { star ->
                                    val pos = starToCanvas(star.toneX, star.paceY, w, h, animZoom, animPanX, animPanY)
                                    val d = hypot(pos.x - tapOffset.x, pos.y - tapOffset.y)
                                    if (d < bestDist) {
                                        bestDist = d
                                        bestStar = star
                                    }
                                }
                                if (bestStar != null) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selectedStarId = bestStar!!.item.id
                                } else {
                                    selectedStarId = null
                                }
                            }
                        }
                        .pointerInput(Unit) {
                            detectTransformGestures { _, pan, gestureZoom, _ ->
                                val nextZoom = (zoom * gestureZoom).coerceIn(1f, 2.5f)
                                val maxPan = (canvasSize.width * 0.42f) * (nextZoom - 1f)
                                zoom = nextZoom
                                panX = (panX + pan.x).coerceIn(-maxPan, maxPan)
                                panY = (panY + pan.y).coerceIn(-maxPan, maxPan)
                            }
                        }
                ) {
                    val w = size.width
                    val h = size.height
                    val center = Offset(w / 2f + animPanX, h / 2f + animPanY)
                    val innerW = (w - padPx * 2f).coerceAtLeast(1f)
                    val innerH = (h - padPx * 2f).coerceAtLeast(1f)

                    // A. Background twinkling micro-starfield
                    microStars.forEach { (norm, sz, phaseOffset) ->
                        val alpha = (0.18f + 0.38f * ((sin(pulsePhase + phaseOffset) + 1f) / 2f))
                        drawCircle(
                            color = Color.White.copy(alpha = alpha),
                            radius = sz.dp.toPx() * 0.65f,
                            center = Offset(norm.x * w, norm.y * h)
                        )
                    }

                    // B. Astronomical concentric radar rings + crosshair axes
                    val maxRadius = (minOf(innerW, innerH) * 0.5f) * animZoom
                    listOf(0.32f, 0.62f, 0.94f).forEach { ringRatio ->
                        drawCircle(
                            color = Color.White.copy(alpha = 0.06f),
                            radius = maxRadius * ringRatio,
                            center = center,
                            style = Stroke(width = 1.dp.toPx())
                        )
                    }
                    // Horizontal & Vertical dashed axes
                    val axisDash = PathEffect.dashPathEffect(floatArrayOf(8f, 10f), 0f)
                    drawLine(
                        color = Color.White.copy(alpha = 0.11f),
                        start = Offset(padPx * 0.5f, center.y),
                        end = Offset(w - padPx * 0.5f, center.y),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = axisDash
                    )
                    drawLine(
                        color = Color.White.copy(alpha = 0.11f),
                        start = Offset(center.x, padPx * 0.5f),
                        end = Offset(center.x, h - padPx * 0.5f),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = axisDash
                    )

                    // C. Nebula Territory Clouds (soft overlapping radial gradients)
                    val nebulaBaseRadius = (minOf(innerW, innerH) * 0.24f) * animZoom
                    if (layerFilter != GalaxyLayerFilter.UNCHARTED) {
                        analysis.myStars.forEach { star ->
                            val pos = starToCanvas(star.toneX, star.paceY, w, h, animZoom, animPanX, animPanY)
                            val r = nebulaBaseRadius * (0.78f + star.weight * 0.26f)
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        GalaxyVioletNebula.copy(alpha = 0.22f),
                                        GalaxyVioletNebula.copy(alpha = 0.07f),
                                        Color.Transparent
                                    ),
                                    center = pos,
                                    radius = r
                                ),
                                radius = r,
                                center = pos
                            )
                        }
                    }

                    if (selectedFriend != null && friendPresenceAlpha > 0.01f && layerFilter != GalaxyLayerFilter.OVERLAP) {
                        analysis.friendStars.forEach { star ->
                            val pos = starToCanvas(star.toneX, star.paceY, w, h, animZoom, animPanX, animPanY)
                            val r = nebulaBaseRadius * (0.80f + star.weight * 0.24f)
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        GalaxyCyanNebula.copy(alpha = 0.20f * friendPresenceAlpha),
                                        GalaxyCyanNebula.copy(alpha = 0.06f * friendPresenceAlpha),
                                        Color.Transparent
                                    ),
                                    center = pos,
                                    radius = r
                                ),
                                radius = r,
                                center = pos
                            )
                        }
                    }

                    // Overlap Gold Glow on shared stars
                    if (selectedFriend != null && layerFilter != GalaxyLayerFilter.UNCHARTED) {
                        analysis.sharedStars.forEach { star ->
                            val pos = starToCanvas(star.toneX, star.paceY, w, h, animZoom, animPanX, animPanY)
                            val r = nebulaBaseRadius * 0.72f
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        GalaxyGoldOverlap.copy(alpha = 0.28f * friendPresenceAlpha),
                                        GalaxyGoldOverlap.copy(alpha = 0.08f * friendPresenceAlpha),
                                        Color.Transparent
                                    ),
                                    center = pos,
                                    radius = r
                                ),
                                radius = r,
                                center = pos
                            )
                        }
                    }

                    // D. Friend's Uncharted Island Orbital Rings ("senin göremediğin ama onun yaşadığı adalar")
                    if (selectedFriend != null && layerFilter != GalaxyLayerFilter.OVERLAP) {
                        val pulseBoost = 1f + 0.045f * sin(pulsePhase)
                        val islandDash = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), pulsePhase * 12f)
                        analysis.unchartedIslands.forEach { island ->
                            val centerPos = starToCanvas(island.centerX, island.centerY, w, h, animZoom, animPanX, animPanY)
                            val islandR = (island.radius * minOf(innerW, innerH)) * animZoom * pulseBoost
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        GalaxyCyanNebula.copy(alpha = 0.14f * friendPresenceAlpha),
                                        Color.Transparent
                                    ),
                                    center = centerPos,
                                    radius = islandR * 1.15f
                                ),
                                radius = islandR * 1.15f,
                                center = centerPos
                            )
                            drawCircle(
                                color = GalaxyCyanNebula.copy(alpha = 0.58f * friendPresenceAlpha),
                                radius = islandR,
                                center = centerPos,
                                style = Stroke(width = 1.6.dp.toPx(), pathEffect = islandDash)
                            )
                        }
                    }

                    // E. Constellation Connector Lines
                    analysis.links.forEach { link ->
                        val shouldDraw = when (layerFilter) {
                            GalaxyLayerFilter.ALL -> true
                            GalaxyLayerFilter.OVERLAP -> link.ownership == StarOwnership.SHARED
                            GalaxyLayerFilter.UNCHARTED -> link.ownership == StarOwnership.FRIEND_ONLY
                        }
                        if (!shouldDraw) return@forEach

                        val startPos = starToCanvas(link.fromX, link.fromY, w, h, animZoom, animPanX, animPanY)
                        val endPos = starToCanvas(link.toX, link.toY, w, h, animZoom, animPanX, animPanY)
                        val lineColor = when (link.ownership) {
                            StarOwnership.SHARED -> GalaxyGoldOverlap.copy(alpha = 0.52f)
                            StarOwnership.FRIEND_ONLY -> GalaxyCyanNebula.copy(alpha = 0.34f * friendPresenceAlpha)
                            StarOwnership.MINE_ONLY -> GalaxyVioletNebula.copy(alpha = 0.34f)
                        }
                        drawLine(
                            color = lineColor,
                            start = startPos,
                            end = endPos,
                            strokeWidth = if (link.ownership == StarOwnership.SHARED) 1.7.dp.toPx() else 1.1.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }

                    // F. Star Nodes + Selected Reticle + Collision-Checked Star Labels
                    val textPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                        textSize = with(density) { 10.5.sp.toPx() }
                        typeface = android.graphics.Typeface.create(android.graphics.Typeface.SANS_SERIF, android.graphics.Typeface.BOLD)
                        textAlign = android.graphics.Paint.Align.CENTER
                    }
                    val drawnLabelCenters = mutableListOf<Offset>()

                    // Prioritize selected star + shared stars + high-weight stars for labels
                    val sortedForLabels = visibleStars.sortedByDescending { star ->
                        (if (star.item.id == selectedStarId) 100f else 0f) +
                            (if (star.ownership == StarOwnership.SHARED) 10f else 0f) +
                            star.weight
                    }

                    sortedForLabels.forEach { star ->
                        val pos = starToCanvas(star.toneX, star.paceY, w, h, animZoom, animPanX, animPanY)
                        val isSelected = star.item.id == selectedStarId
                        val coreColor = when (star.ownership) {
                            StarOwnership.SHARED -> GalaxyGoldOverlap
                            StarOwnership.FRIEND_ONLY -> GalaxyCyanNebula
                            StarOwnership.MINE_ONLY -> GalaxyVioletNebula
                        }
                        val baseR = (4.2f + star.weight * 2.8f).dp.toPx() * (0.85f + animZoom * 0.15f)
                        val haloR = baseR * (if (isSelected) 3.4f else 2.3f)

                        // Outer star glow
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(coreColor.copy(alpha = if (isSelected) 0.72f else 0.48f), Color.Transparent),
                                center = pos,
                                radius = haloR
                            ),
                            radius = haloR,
                            center = pos
                        )

                        // Star ring + white-hot core
                        drawCircle(color = coreColor, radius = baseR, center = pos)
                        drawCircle(color = Color.White, radius = baseR * 0.46f, center = pos)

                        // Animated targeting reticle for selected star
                        if (isSelected) {
                            val reticleR = baseR + 10.dp.toPx()
                            drawCircle(
                                color = Color.White.copy(alpha = 0.85f),
                                radius = reticleR,
                                center = pos,
                                style = Stroke(
                                    width = 1.6.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), reticleAngle * 0.35f)
                                )
                            )
                        }

                        // Collision-checked crisp label below star
                        val minLabelSep = with(density) { (if (animZoom > 1.35f) 46.dp else 64.dp).toPx() }
                        val labelY = pos.y + baseR + with(density) { 12.dp.toPx() }
                        val tooClose = !isSelected && drawnLabelCenters.any { prev ->
                            hypot(prev.x - pos.x, (prev.y - labelY) * 1.9f) < minLabelSep
                        }
                        if (!tooClose && pos.x > padPx * 0.7f && pos.x < w - padPx * 0.7f && labelY < h - padPx * 0.55f) {
                            drawnLabelCenters.add(Offset(pos.x, labelY))
                            val labelStr = star.item.localizedTitle(s).let {
                                if (it.length > 15) it.take(14) + "…" else it
                            }
                            textPaint.color = if (isSelected) {
                                android.graphics.Color.WHITE
                            } else when (star.ownership) {
                                StarOwnership.SHARED -> android.graphics.Color.parseColor("#FFE49E")
                                StarOwnership.FRIEND_ONLY -> android.graphics.Color.parseColor("#99F0FF")
                                StarOwnership.MINE_ONLY -> android.graphics.Color.parseColor("#DDD4FF")
                            }
                            drawContext.canvas.nativeCanvas.drawText(labelStr, pos.x, labelY, textPaint)
                        }
                    }

                    // G. Uncharted Island floating mini-tag (top of largest island ring)
                    if (selectedFriend != null && layerFilter != GalaxyLayerFilter.OVERLAP) {
                        val islandTagPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                            textSize = with(density) { 9.5.sp.toPx() }
                            typeface = android.graphics.Typeface.create(android.graphics.Typeface.SANS_SERIF, android.graphics.Typeface.BOLD)
                            textAlign = android.graphics.Paint.Align.CENTER
                            color = android.graphics.Color.parseColor("#5EEAD4")
                        }
                        analysis.unchartedIslands.take(2).forEach { island ->
                            val cPos = starToCanvas(island.centerX, island.centerY, w, h, animZoom, animPanX, animPanY)
                            val islandR = (island.radius * minOf(innerW, innerH)) * animZoom
                            val tagY = (cPos.y - islandR - with(density) { 6.dp.toPx() }).coerceIn(padPx * 0.9f, h - padPx)
                            val badgeText = "✦ ${island.quadrant.shortTitle(lang)} (${island.stars.size})"
                            drawContext.canvas.nativeCanvas.drawText(badgeText, cPos.x.coerceIn(padPx * 2f, w - padPx * 2f), tagY, islandTagPaint)
                        }
                    }
                }

                // Axis Edge Labels (crisp astronomical typography anchored to viewport edges)
                val topAxisLabel = when (lang) {
                    AppLanguage.TR -> "YÜKSEK TEMPO"
                    AppLanguage.EN -> "HIGH TEMPO"
                    AppLanguage.DE -> "HOHES TEMPO"
                }
                val bottomAxisLabel = when (lang) {
                    AppLanguage.TR -> "ATMOSFERİK & DERİN"
                    AppLanguage.EN -> "ATMOSPHERIC & DEEP"
                    AppLanguage.DE -> "ATMOSPHÄRISCH"
                }
                val leftAxisLabel = when (lang) {
                    AppLanguage.TR -> "KARANLIK"
                    AppLanguage.EN -> "DARK"
                    AppLanguage.DE -> "DÜSTER"
                }
                val rightAxisLabel = when (lang) {
                    AppLanguage.TR -> "AYDINLIK & EPİK"
                    AppLanguage.EN -> "EPIC & BRIGHT"
                    AppLanguage.DE -> "EPISCH & HELL"
                }

                Text(
                    text = topAxisLabel,
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp, fontSize = 9.sp, fontWeight = FontWeight.Bold),
                    color = Color.White.copy(alpha = 0.42f),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 8.dp)
                )
                Text(
                    text = bottomAxisLabel,
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp, fontSize = 9.sp, fontWeight = FontWeight.Bold),
                    color = Color.White.copy(alpha = 0.42f),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 8.dp)
                )
                Text(
                    text = leftAxisLabel,
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.1.sp, fontSize = 9.sp, fontWeight = FontWeight.Bold),
                    color = Color.White.copy(alpha = 0.38f),
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 8.dp)
                )
                Text(
                    text = rightAxisLabel,
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.1.sp, fontSize = 9.sp, fontWeight = FontWeight.Bold),
                    color = Color.White.copy(alpha = 0.38f),
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 8.dp)
                )

                // Compact Color Legend (Top-Left)
                Surface(
                    color = Color(0xAA0C0C1A),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                        .border(1.dp, GalaxyGlassBorder, RoundedCornerShape(12.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LegendDot(
                            color = GalaxyVioletNebula,
                            label = when (lang) {
                                AppLanguage.TR -> "Sen"
                                AppLanguage.EN -> "You"
                                AppLanguage.DE -> "Du"
                            }
                        )
                        if (selectedFriend != null) {
                            LegendDot(
                                color = GalaxyGoldOverlap,
                                label = when (lang) {
                                    AppLanguage.TR -> "Ortak"
                                    AppLanguage.EN -> "Shared"
                                    AppLanguage.DE -> "Geteilt"
                                }
                            )
                            LegendDot(
                                color = GalaxyCyanNebula,
                                label = when (lang) {
                                    AppLanguage.TR -> "Adası"
                                    AppLanguage.EN -> "Island"
                                    AppLanguage.DE -> "Insel"
                                }
                            )
                        }
                    }
                }

                // Floating Zoom / Reset Controls (Bottom-Right)
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    GalaxyZoomButton(
                        icon = Icons.Rounded.Add,
                        contentDesc = "Zoom in",
                        onClick = { zoom = (zoom + 0.35f).coerceAtMost(2.5f) }
                    )
                    GalaxyZoomButton(
                        icon = Icons.Rounded.Remove,
                        contentDesc = "Zoom out",
                        onClick = {
                            val next = (zoom - 0.35f).coerceAtLeast(1f)
                            zoom = next
                            if (next <= 1.01f) { panX = 0f; panY = 0f }
                        }
                    )
                    if (zoom > 1.05f || panX != 0f || panY != 0f) {
                        GalaxyZoomButton(
                            icon = Icons.Rounded.MyLocation,
                            contentDesc = "Reset view",
                            onClick = { zoom = 1f; panX = 0f; panY = 0f }
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // 5. Dynamic Bottom Intelligence Deck
            AnimatedContent(
                targetState = selectedStar,
                transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(150)) },
                label = "galaxy_bottom_deck",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
            ) { star ->
                if (star != null) {
                    SelectedStarInspectorCard(
                        star = star,
                        friendName = selectedFriend?.friendDisplayName,
                        isTracked = libraryMap.containsKey(star.item.id),
                        lang = lang,
                        onDismiss = { selectedStarId = null },
                        onOpenMedia = { onOpenMedia(star.item) },
                        onQuickWishlist = { onQuickWishlist(star.item) }
                    )
                } else if (selectedFriend != null) {
                    UnchartedIslandsDeck(
                        friend = selectedFriend,
                        analysis = analysis,
                        libraryMap = libraryMap,
                        lang = lang,
                        onFocusStar = { focusStar ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedStarId = focusStar.item.id
                        },
                        onQuickWishlist = onQuickWishlist
                    )
                } else {
                    SoloArchetypeDeck(
                        analysis = analysis,
                        firstFriend = acceptedFriends.firstOrNull(),
                        lang = lang,
                        onCompareWithFriend = { friend ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedFriendId = friend.id
                        }
                    )
                }
            }
        }
    }

    // 6. Export Share Format Dialog (9:16 Story / 1:1 Square)
    if (showShareDialog) {
        val dialogTitle = when (lang) {
            AppLanguage.TR -> "Zevk Galaksini Paylaş"
            AppLanguage.EN -> "Share Your Taste Galaxy"
            AppLanguage.DE -> "Geschmacks-Galaxie teilen"
        }
        val dialogBody = if (selectedFriend != null) {
            when (lang) {
                AppLanguage.TR -> "@$username × @${selectedFriend.friendUsername} galaksi haritası (%${analysis.overlapPercent} ortak uyum ve keşfedilmemiş adalar) yüksek çözünürlüklü PNG olarak oluşturulur."
                AppLanguage.EN -> "Exports your @$username × @${selectedFriend.friendUsername} galaxy overlay (${analysis.overlapPercent}% match & uncharted islands) as a high-res PNG."
                AppLanguage.DE -> "Exportiert deine @$username × @${selectedFriend.friendUsername} Galaxie-Überlagerung (${analysis.overlapPercent}% Match & unentdeckte Inseln) als PNG."
            }
        } else {
            when (lang) {
                AppLanguage.TR -> "@$username Zevk Galaksisi haritan ve zevk arketipin yüksek çözünürlüklü PNG görseli olarak paylaşılır."
                AppLanguage.EN -> "Exports your @$username Taste Galaxy map and archetype as a high-resolution PNG card."
                AppLanguage.DE -> "Exportiert deine @$username Geschmacks-Galaxie und deinen Archetyp als hochauflösendes PNG."
            }
        }
        val storyBtn = when (lang) {
            AppLanguage.TR -> "9:16 Hikaye"
            AppLanguage.EN -> "9:16 Story"
            AppLanguage.DE -> "9:16 Story"
        }
        val squareBtn = when (lang) {
            AppLanguage.TR -> "1:1 Kare"
            AppLanguage.EN -> "1:1 Square"
            AppLanguage.DE -> "1:1 Quadrat"
        }
        val exportedMsg = when (lang) {
            AppLanguage.TR -> "Zevk Galaksisi görseli paylaşıma hazır!"
            AppLanguage.EN -> "Taste Galaxy image ready to share!"
            AppLanguage.DE -> "Galaxie-Bild bereit zum Teilen!"
        }

        AlertDialog(
            onDismissRequest = { showShareDialog = false },
            containerColor = Color(0xFF141424),
            titleContentColor = Color.White,
            textContentColor = Color(0xFFC8C8E0),
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = GalaxyGoldOverlap)
                    Text(dialogTitle, style = MaterialTheme.typography.titleLarge)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(dialogBody, style = MaterialTheme.typography.bodySmall, color = Color(0xFFB8B8D4))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                showShareDialog = false
                                ExportShareHelper.shareTasteGalaxyImage(
                                    context = context,
                                    username = username,
                                    friendDisplayName = selectedFriend?.friendDisplayName,
                                    friendUsername = selectedFriend?.friendUsername,
                                    analysis = analysis,
                                    aspect = ExportAspect.STORY_9_16,
                                    language = lang
                                )
                                onShowMessage(exportedMsg)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("galaxy_export_9_16")
                        ) {
                            Text(storyBtn, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                showShareDialog = false
                                ExportShareHelper.shareTasteGalaxyImage(
                                    context = context,
                                    username = username,
                                    friendDisplayName = selectedFriend?.friendDisplayName,
                                    friendUsername = selectedFriend?.friendUsername,
                                    analysis = analysis,
                                    aspect = ExportAspect.SQUARE_1_1,
                                    language = lang
                                )
                                onShowMessage(exportedMsg)
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("galaxy_export_1_1")
                        ) {
                            Text(squareBtn, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showShareDialog = false }) {
                    Text(s.close, color = Color(0xFFA0A0C0))
                }
            }
        )
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = Color(0xFFDCDCF0)
        )
    }
}

@Composable
private fun GalaxyZoomButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDesc: String,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(Color(0xBB121222))
            .border(1.dp, GalaxyGlassBorder, CircleShape)
    ) {
        Icon(icon, contentDescription = contentDesc, tint = Color.White, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun SelectedStarInspectorCard(
    star: GalaxyStar,
    friendName: String?,
    isTracked: Boolean,
    lang: AppLanguage,
    onDismiss: () -> Unit,
    onOpenMedia: () -> Unit,
    onQuickWishlist: () -> Unit
) {
    val ownerBadgeColor = when (star.ownership) {
        StarOwnership.SHARED -> GalaxyGoldOverlap
        StarOwnership.FRIEND_ONLY -> GalaxyCyanNebula
        StarOwnership.MINE_ONLY -> GalaxyVioletNebula
    }
    val ownerLabel = when (star.ownership) {
        StarOwnership.SHARED -> when (lang) {
            AppLanguage.TR -> "Ortak Bölge Yıldızı"
            AppLanguage.EN -> "Shared Zone Star"
            AppLanguage.DE -> "Gemeinsamer Stern"
        }
        StarOwnership.FRIEND_ONLY -> when (lang) {
            AppLanguage.TR -> "${friendName?.substringBefore(" ") ?: "Arkadaşının"} Keşfetmediğin Adasından"
            AppLanguage.EN -> "From ${friendName?.substringBefore(" ") ?: "Friend"}'s Uncharted Island"
            AppLanguage.DE -> "Von ${friendName?.substringBefore(" ") ?: "Freund"}s unentdeckter Insel"
        }
        StarOwnership.MINE_ONLY -> when (lang) {
            AppLanguage.TR -> "Senin Galaksinden"
            AppLanguage.EN -> "In Your Galaxy"
            AppLanguage.DE -> "In deiner Galaxie"
        }
    }
    val inspectLabel = when (lang) {
        AppLanguage.TR -> "İncele"
        AppLanguage.EN -> "Inspect"
        AppLanguage.DE -> "Details"
    }
    val wishlistLabel = when {
        isTracked -> when (lang) {
            AppLanguage.TR -> "Arşivinde"
            AppLanguage.EN -> "Tracked"
            AppLanguage.DE -> "Im Archiv"
        }
        else -> when (lang) {
            AppLanguage.TR -> "Listeye Ekle"
            AppLanguage.EN -> "Wishlist"
            AppLanguage.DE -> "Merken"
        }
    }

    Surface(
        color = GalaxyGlassBg,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .border(1.dp, ownerBadgeColor.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PosterArtwork(
                item = star.item,
                modifier = Modifier
                    .width(56.dp)
                    .aspectRatio(2f / 3f)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onOpenMedia)
            )

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = ownerLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = ownerBadgeColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color(0xFF9C9CB8), modifier = Modifier.size(16.dp))
                    }
                }

                Text(
                    text = star.item.localizedTitle(appStrings()),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // Tone & Pace coordinate badges + Rating
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val displayRating = when (star.ownership) {
                        StarOwnership.FRIEND_ONLY -> star.friendRating
                        else -> if (star.myRating > 0) star.myRating else star.item.communityRating
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = StarGold, modifier = Modifier.size(13.dp))
                        Text(
                            text = String.format(Locale.US, "%.1f", displayRating),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum"),
                            color = StarGold
                        )
                    }
                    Text(
                        text = "• ${TasteGalaxyEngine.toneTag(star.toneX, lang)} • ${TasteGalaxyEngine.paceTag(star.paceY, lang)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFB0B0CE),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(Modifier.height(2.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onOpenMedia,
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                        shape = CircleShape,
                        modifier = Modifier.height(34.dp).testTag("galaxy_star_inspect")
                    ) {
                        Text(inspectLabel, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                    }
                    OutlinedButton(
                        onClick = { if (!isTracked) onQuickWishlist() },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        shape = CircleShape,
                        modifier = Modifier.height(34.dp).testTag("galaxy_star_wishlist")
                    ) {
                        Icon(
                            imageVector = if (isTracked) Icons.Rounded.Check else Icons.Rounded.BookmarkAdd,
                            contentDescription = null,
                            tint = if (isTracked) StatusCompleted else GalaxyCyanNebula,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = wishlistLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isTracked) StatusCompleted else Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UnchartedIslandsDeck(
    friend: FriendshipDoc,
    analysis: GalaxyAnalysis,
    libraryMap: Map<String, UserMediaEntry>,
    lang: AppLanguage,
    onFocusStar: (GalaxyStar) -> Unit,
    onQuickWishlist: (MediaItem) -> Unit
) {
    val firstName = friend.friendDisplayName.substringBefore(" ")
    val headerTitle = when (lang) {
        AppLanguage.TR -> "Senin Göremediğin, $firstName'nin Yaşadığı Adalar"
        AppLanguage.EN -> "Uncharted Islands Where $firstName Lives"
        AppLanguage.DE -> "Unentdeckte Inseln in ${firstName}s Galaxie"
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.Explore, contentDescription = null, tint = GalaxyCyanNebula, modifier = Modifier.size(16.dp))
                Text(
                    text = headerTitle,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = when (lang) {
                    AppLanguage.TR -> "${analysis.sharedStars.size} ortak"
                    AppLanguage.EN -> "${analysis.sharedStars.size} shared"
                    AppLanguage.DE -> "${analysis.sharedStars.size} geteilt"
                },
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = GalaxyGoldOverlap
            )
        }

        if (analysis.unchartedStars.isEmpty()) {
            Surface(
                color = GalaxyGlassBg,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .border(1.dp, GalaxyGoldOverlap.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
            ) {
                Text(
                    text = when (lang) {
                        AppLanguage.TR -> "Bu filtrede tüm yıldızlarınız kesişiyor! Haritanın başka bir türüne bakabilirsin."
                        AppLanguage.EN -> "Total overlap in this filter! Try switching media types to discover new islands."
                        AppLanguage.DE -> "Komplette Überschneidung in diesem Filter! Wechsle den Medientyp für neue Inseln."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFD0D0E6),
                    modifier = Modifier.padding(14.dp)
                )
            }
        } else {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(analysis.unchartedStars, key = { it.item.id }) { star ->
                    val tracked = libraryMap.containsKey(star.item.id)
                    Surface(
                        color = GalaxyGlassBg,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .width(226.dp)
                            .border(1.dp, GalaxyCyanNebula.copy(alpha = 0.34f), RoundedCornerShape(16.dp))
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onFocusStar(star) }
                            .testTag("galaxy_island_card_${star.item.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PosterArtwork(
                                item = star.item,
                                modifier = Modifier
                                    .width(44.dp)
                                    .aspectRatio(2f / 3f)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = star.quadrant.shortTitle(lang),
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                    color = GalaxyCyanNebula,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = star.item.localizedTitle(appStrings()),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Rounded.Star, contentDescription = null, tint = StarGold, modifier = Modifier.size(12.dp))
                                    Text(
                                        text = "$firstName: ${String.format(Locale.US, "%.1f", star.friendRating)}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                        color = Color(0xFFB4B4D4)
                                    )
                                }
                            }
                            IconButton(
                                onClick = { if (!tracked) onQuickWishlist(star.item) },
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(if (tracked) StatusCompleted.copy(alpha = 0.22f) else GalaxyCyanNebula.copy(alpha = 0.18f))
                            ) {
                                Icon(
                                    imageVector = if (tracked) Icons.Rounded.Check else Icons.Rounded.BookmarkAdd,
                                    contentDescription = "Wishlist",
                                    tint = if (tracked) StatusCompleted else GalaxyCyanNebula,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SoloArchetypeDeck(
    analysis: GalaxyAnalysis,
    firstFriend: FriendshipDoc?,
    lang: AppLanguage,
    onCompareWithFriend: (FriendshipDoc) -> Unit
) {
    val archetypeTag = when (lang) {
        AppLanguage.TR -> "ZEVK ARKETİPİN"
        AppLanguage.EN -> "YOUR TASTE ARCHETYPE"
        AppLanguage.DE -> "DEIN GESCHMACKS-ARCHETYP"
    }
    val compareCta = when (lang) {
        AppLanguage.TR -> "Arkadaşla Üst Üste Bindir"
        AppLanguage.EN -> "Overlay a Friend"
        AppLanguage.DE -> "Mit Freund überlagern"
    }
    val tapHint = when (lang) {
        AppLanguage.TR -> "Detay için haritadaki herhangi bir yıldıza dokun"
        AppLanguage.EN -> "Tap any star on the map to inspect its coordinates"
        AppLanguage.DE -> "Tippe auf einen Stern für Details & Koordinaten"
    }

    Surface(
        color = GalaxyGlassBg,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .border(1.dp, ElectricViolet.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = archetypeTag,
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp, fontWeight = FontWeight.Bold),
                        color = ElectricVioletBright
                    )
                    Text(
                        text = analysis.dominantQuadrant.archetypeTitle(lang),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White
                    )
                }
                if (firstFriend != null) {
                    Surface(
                        color = GalaxyCyanNebula.copy(alpha = 0.18f),
                        shape = CircleShape,
                        modifier = Modifier
                            .border(1.dp, GalaxyCyanNebula.copy(alpha = 0.6f), CircleShape)
                            .clip(CircleShape)
                            .clickable { onCompareWithFriend(firstFriend) }
                            .testTag("galaxy_quick_compare_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.Rounded.CompareArrows, contentDescription = null, tint = GalaxyCyanNebula, modifier = Modifier.size(16.dp))
                            Text(
                                text = compareCta,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // Tone & Pace summary bars
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AxisMeterBar(
                    label = TasteGalaxyEngine.toneTag(analysis.myCentroidX, lang),
                    value = analysis.myCentroidX,
                    color = GalaxyVioletNebula,
                    modifier = Modifier.weight(1f)
                )
                AxisMeterBar(
                    label = TasteGalaxyEngine.paceTag(analysis.myCentroidY, lang),
                    value = analysis.myCentroidY,
                    color = GalaxyGoldOverlap,
                    modifier = Modifier.weight(1f)
                )
            }

            Text(
                text = tapHint,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF9494B8)
            )
        }
    }
}

@Composable
private fun AxisMeterBar(
    label: String,
    value: Float,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = Color(0xFFDCDCF4),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.10f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(value.coerceIn(0.12f, 1f))
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}

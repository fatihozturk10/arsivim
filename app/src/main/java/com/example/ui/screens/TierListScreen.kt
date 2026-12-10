package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.data.ExportAspect
import com.example.data.ExportShareHelper
import com.example.data.MediaItem
import com.example.data.MediaType
import com.example.data.TierListDoc
import com.example.data.TierRow
import com.example.data.defaultTierRows
import com.example.ui.components.HolographicStyle
import com.example.ui.components.HolographicTiltCard
import com.example.ui.components.PosterArtwork
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.appStrings
import com.example.ui.i18n.localizedPlural
import com.example.ui.i18n.localizedTitle
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ElectricVioletBright
import com.example.ui.theme.LocalArsivimColors
import com.example.ui.theme.StarGold
import com.example.ui.theme.parseHexColor
import kotlin.math.roundToInt

private val tierColorSwatches = listOf(
    "#FF4D5E", "#FF914D", "#FACC15", "#22C55E", "#3B82F6", "#7C5CFF", "#EC4899", "#06B6D4"
)

@Composable
fun TierListScreen(
    tierLists: List<TierListDoc>,
    catalog: List<MediaItem>,
    username: String,
    listState: LazyListState,
    onSaveTierList: (id: String, title: String, category: String, rows: List<TierRow>) -> Unit,
    onShowMessage: (String) -> Unit,
    onOpenVersusTournament: () -> Unit = {},
    requestedListId: String? = null,
    onConsumeRequestedListId: () -> Unit = {},
    prioritizedMediaId: String? = null,
    extraBottomPaddingDp: Int = 0
) {
    val ext = LocalArsivimColors.current
    val s = appStrings()
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current

    var activeListId by remember { mutableStateOf(tierLists.firstOrNull()?.id ?: "starter_all_time") }
    var editableTitle by remember { mutableStateOf(tierLists.firstOrNull()?.title ?: s.newListDefaultTitle) }
    var editableCategory by remember { mutableStateOf(tierLists.firstOrNull()?.category ?: "ALL") }
    var rows by remember { mutableStateOf(tierLists.firstOrNull()?.parsedRows() ?: defaultTierRows()) }
    var hasSyncedOnce by remember { mutableStateOf(false) }

    LaunchedEffect(tierLists, requestedListId) {
        if (requestedListId != null) {
            val target = tierLists.firstOrNull { it.id == requestedListId }
            if (target != null) {
                activeListId = target.id
                editableTitle = target.title
                editableCategory = target.category
                rows = target.parsedRows()
                hasSyncedOnce = true
                onConsumeRequestedListId()
                return@LaunchedEffect
            }
        }
        if (tierLists.isNotEmpty() && !hasSyncedOnce) {
            val first = tierLists.first()
            activeListId = first.id
            editableTitle = first.title
            editableCategory = first.category
            rows = first.parsedRows()
            hasSyncedOnce = true
        }
    }

    var poolFilter by remember { mutableStateOf<MediaType?>(null) }
    var lastDroppedMediaId by remember { mutableStateOf<String?>(null) }
    var draggingMediaId by remember { mutableStateOf<String?>(null) }
    var dragFingerRoot by remember { mutableStateOf(Offset.Zero) }
    var hoveredRowId by remember { mutableStateOf<String?>(null) }
    val rowBounds = remember { mutableStateMapOf<String, Rect>() }

    var editingRow by remember { mutableStateOf<TierRow?>(null) }
    var quickAssignItem by remember { mutableStateOf<MediaItem?>(null) }
    var showTitleDialog by remember { mutableStateOf(false) }
    var showShareDialog by remember { mutableStateOf(false) }

    val catalogById = remember(catalog) { catalog.associateBy { it.id } }
    val placedIds = remember(rows) { rows.flatMap { it.itemIds }.toSet() }
    val poolItems = remember(catalog, placedIds, poolFilter, prioritizedMediaId) {
        val base = catalog.filter { item ->
            item.id !in placedIds && (poolFilter == null || item.type == poolFilter)
        }
        if (prioritizedMediaId == null) base
        else base.sortedByDescending { it.id == prioritizedMediaId }
    }

    fun moveItemToRow(mediaId: String, targetRowId: String?) {
        val updated = rows.map { row ->
            val without = row.itemIds.filterNot { it == mediaId }
            if (row.id == targetRowId) row.copy(itemIds = without + mediaId) else row.copy(itemIds = without)
        }
        rows = updated
        lastDroppedMediaId = mediaId
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        onSaveTierList(activeListId, editableTitle, editableCategory, updated)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(bottom = (124 + extraBottomPaddingDp).dp),
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Header + Saved Lists Switcher
            item(key = "tier_header") {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = s.tierStudioLabel,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = ext.accentBright
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { showTitleDialog = true }
                            ) {
                                Text(
                                    text = editableTitle,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Icon(
                                    Icons.Rounded.Edit,
                                    contentDescription = s.edit,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconButton(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSaveTierList(activeListId, editableTitle, editableCategory, rows)
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(ext.elevatedSurface)
                                    .border(1.dp, ext.borderSubtle, CircleShape)
                                    .testTag("tier_save_button")
                            ) {
                                Icon(Icons.Rounded.Save, contentDescription = s.save, tint = MaterialTheme.colorScheme.onBackground)
                            }
                            Button(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    showShareDialog = true
                                },
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("tier_share_button")
                            ) {
                                Icon(Icons.Rounded.IosShare, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(s.share, style = MaterialTheme.typography.labelLarge, color = Color.White)
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // Saved Tier Lists Pills + "+ Yeni"
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(tierLists, key = { it.id }) { doc ->
                            val isSelected = doc.id == activeListId
                            Surface(
                                color = if (isSelected) ElectricViolet.copy(alpha = if (ext.isDark) 0.22f else 0.12f) else MaterialTheme.colorScheme.surface,
                                shape = CircleShape,
                                modifier = Modifier
                                    .border(
                                        1.dp,
                                        if (isSelected) ext.accentBright else ext.borderSubtle,
                                        CircleShape
                                    )
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        activeListId = doc.id
                                        editableTitle = doc.title
                                        editableCategory = doc.category
                                        rows = doc.parsedRows()
                                    }
                            ) {
                                Text(
                                    text = doc.title,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (isSelected) ext.accentBright else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp)
                                )
                            }
                        }

                        item {
                            Surface(
                                color = ext.elevatedSurface,
                                shape = CircleShape,
                                modifier = Modifier
                                    .border(1.dp, ext.borderSubtle, CircleShape)
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        val newId = "tier_${System.currentTimeMillis()}"
                                        activeListId = newId
                                        editableTitle = s.newListDefaultTitle
                                        editableCategory = "ALL"
                                        rows = defaultTierRows()
                                        onSaveTierList(newId, editableTitle, editableCategory, rows)
                                    }
                                    .testTag("tier_new_list_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, tint = ext.accentBright, modifier = Modifier.size(15.dp))
                                    Text(s.newList, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = ext.accentBright)
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    // Versus Tournament Quick-Launch Card
                    Surface(
                        color = ElectricViolet.copy(alpha = if (ext.isDark) 0.16f else 0.10f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, StarGold.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onOpenVersusTournament()
                            }
                            .testTag("tier_open_versus_button")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(StarGold.copy(alpha = 0.2f))
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EmojiEvents,
                                    contentDescription = null,
                                    tint = StarGold,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = when (s.language) {
                                        AppLanguage.TR -> "Bire Bir Kapışma (Turnuva)"
                                        AppLanguage.EN -> "1v1 Versus Tournament"
                                        AppLanguage.DE -> "1-gegen-1 Turnier"
                                    },
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = when (s.language) {
                                        AppLanguage.TR -> "İkişer ikişer seç, Tier List'in otomatik oluşsun"
                                        AppLanguage.EN -> "Pick 1v1 winners to auto-build your Tier List"
                                        AppLanguage.DE -> "Wähle 1v1-Sieger für deine automatische Tier List"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Surface(
                                color = StarGold,
                                shape = CircleShape
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Bolt,
                                        contentDescription = null,
                                        tint = Color(0xFF1A1200),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "VS",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                        color = Color(0xFF1A1200)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = s.tierTipText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Tier Rows (S / A / B / C / D + Custom)
            items(rows, key = { it.id }) { row ->
                val tierColor = parseHexColor(row.colorHex)
                val isHovered = hoveredRowId == row.id

                Surface(
                    color = if (isHovered) tierColor.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 5.dp)
                        .onGloballyPositioned { coords ->
                            rowBounds[row.id] = coords.boundsInRoot()
                        }
                        .border(
                            width = if (isHovered) 2.dp else 1.dp,
                            color = if (isHovered) tierColor else ext.borderSubtle,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .testTag("tier_row_${row.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(86.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Left Tier Badge (tap to edit label & color)
                        Box(
                            modifier = Modifier
                                .width(64.dp)
                                .height(86.dp)
                                .clip(RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp))
                                .background(tierColor)
                                .clickable { editingRow = row }
                                .testTag("tier_badge_${row.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = row.label.take(4),
                                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = Color(0xFF0B0B10),
                                    maxLines = 1
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.Tune,
                                        contentDescription = s.editRowTitle,
                                        tint = Color(0x990B0B10),
                                        modifier = Modifier.size(11.dp)
                                    )
                                    if (row.itemIds.isNotEmpty()) {
                                        Text(
                                            text = "${row.itemIds.size}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            color = Color(0xBB0B0B10)
                                        )
                                    }
                                }
                            }
                        }

                        if (row.itemIds.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 14.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Text(
                                    text = if (isHovered) s.dropHere else s.addFromPoolHint,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isHovered) tierColor else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                                )
                            }
                        } else {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                items(row.itemIds, key = { "${row.id}_$it" }) { mediaId ->
                                    val item = catalogById[mediaId]
                                    if (item != null) {
                                        val isSTierRow = row.id.equals("S", ignoreCase = true) ||
                                            row.label.trim().equals("S", ignoreCase = true)
                                        DraggableTierTile(
                                            item = item,
                                            justDropped = lastDroppedMediaId == item.id,
                                            isSTier = isSTierRow,
                                            onTap = { quickAssignItem = item },
                                            onDragStart = { startRoot ->
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                draggingMediaId = item.id
                                                dragFingerRoot = startRoot
                                            },
                                            onDragDelta = { delta ->
                                                dragFingerRoot += delta
                                                hoveredRowId = rowBounds.entries
                                                    .firstOrNull { (_, rect) -> rect.contains(dragFingerRoot) }
                                                    ?.key
                                            },
                                            onDragEnd = {
                                                val target = hoveredRowId
                                                val dragged = draggingMediaId
                                                draggingMediaId = null
                                                hoveredRowId = null
                                                if (dragged != null && target != null) {
                                                    moveItemToRow(dragged, target)
                                                }
                                            },
                                            onDragCancel = {
                                                draggingMediaId = null
                                                hoveredRowId = null
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Add custom row button
            if (rows.size < 8) {
                item(key = "add_row_btn") {
                    TextButton(
                        onClick = {
                            val nextIdx = rows.size
                            val newRow = TierRow(
                                id = "custom_$nextIdx",
                                label = "E$nextIdx",
                                colorHex = tierColorSwatches[nextIdx % tierColorSwatches.size]
                            )
                            rows = rows + newRow
                            onSaveTierList(activeListId, editableTitle, editableCategory, rows)
                        },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, tint = ext.accentBright, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(s.addCustomRow, color = ext.accentBright, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // Bottom Content Pool
            item(key = "pool_header") {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)) {
                    Text(
                        text = "${s.contentPool} (${poolItems.size})",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            PoolChip(s.all, poolFilter == null) { poolFilter = null }
                        }
                        items(MediaType.entries) { mt ->
                            PoolChip(mt.localizedPlural(s), poolFilter == mt) { poolFilter = mt }
                        }
                    }
                }
            }

            item(key = "pool_row") {
                if (poolItems.isEmpty()) {
                    val emptyPoolTitle = when (s.language) {
                        AppLanguage.TR -> "Bu kategorideki tüm yapımlar yerleştirildi!"
                        AppLanguage.EN -> "All titles in this category are ranked!"
                        AppLanguage.DE -> "Alle Titel dieser Kategorie sind platziert!"
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 6.dp)
                            .border(1.dp, ext.borderSubtle, RoundedCornerShape(16.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = ext.statusCompleted,
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = emptyPoolTitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(poolItems, key = { it.id }) { item ->
                            DraggableTierTile(
                                item = item,
                                justDropped = false,
                                tileWidthDp = 76,
                                onTap = { quickAssignItem = item },
                                onDragStart = { startRoot ->
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    draggingMediaId = item.id
                                    dragFingerRoot = startRoot
                                },
                                onDragDelta = { delta ->
                                    dragFingerRoot += delta
                                    hoveredRowId = rowBounds.entries
                                        .firstOrNull { (_, rect) -> rect.contains(dragFingerRoot) }
                                        ?.key
                                },
                                onDragEnd = {
                                    val target = hoveredRowId
                                    val dragged = draggingMediaId
                                    draggingMediaId = null
                                    hoveredRowId = null
                                    if (dragged != null && target != null) {
                                        moveItemToRow(dragged, target)
                                    }
                                },
                                onDragCancel = {
                                    draggingMediaId = null
                                    hoveredRowId = null
                                }
                            )
                        }
                    }
                }
            }
        }

        // Floating Drag Ghost Overlay
        val draggedItem = draggingMediaId?.let { catalogById[it] }
        AnimatedVisibility(
            visible = draggedItem != null,
            modifier = Modifier.zIndex(20f)
        ) {
            if (draggedItem != null) {
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = (dragFingerRoot.x - 100f).roundToInt(),
                                y = (dragFingerRoot.y - 160f).roundToInt()
                            )
                        }
                        .width(74.dp)
                        .aspectRatio(2f / 3f)
                        .shadow(18.dp, RoundedCornerShape(10.dp), ambientColor = ElectricViolet)
                        .clip(RoundedCornerShape(10.dp))
                        .border(2.dp, ElectricVioletBright, RoundedCornerShape(10.dp))
                ) {
                    PosterArtwork(item = draggedItem, modifier = Modifier.fillMaxSize())
                }
            }
        }
    }

    // Quick-Assign Tier Picker Dialog (1-tap smooth alternative to drag-and-drop)
    quickAssignItem?.let { item ->
        AlertDialog(
            onDismissRequest = { quickAssignItem = null },
            title = { Text(item.localizedTitle(s), style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = s.pickRowQuestion,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    rows.forEach { row ->
                        val c = parseHexColor(row.colorHex)
                        Surface(
                            color = c.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, c.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                                .clickable {
                                    moveItemToRow(item.id, row.id)
                                    quickAssignItem = null
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${row.label} ${s.rowSuffix}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = c
                                )
                                Text(
                                    text = "${row.itemIds.size} ${s.itemsCountSuffix}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    if (item.id in placedIds) {
                        TextButton(
                            onClick = {
                                moveItemToRow(item.id, null)
                                quickAssignItem = null
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(s.returnToPool, color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { quickAssignItem = null }) { Text(s.close) }
            }
        )
    }

    // Edit Tier Row Label & Color Dialog
    editingRow?.let { targetRow ->
        var labelInput by remember(targetRow) { mutableStateOf(targetRow.label) }
        var colorInput by remember(targetRow) { mutableStateOf(targetRow.colorHex) }

        AlertDialog(
            onDismissRequest = { editingRow = null },
            title = { Text(s.editRowTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = labelInput,
                        onValueChange = { if (it.length <= 6) labelInput = it },
                        label = { Text(s.rowNameLabel) },
                        singleLine = true
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        tierColorSwatches.forEach { hex ->
                            val c = parseHexColor(hex)
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(c)
                                    .border(
                                        width = if (colorInput == hex) 2.5.dp else 0.dp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        shape = CircleShape
                                    )
                                    .clickable { colorInput = hex },
                                contentAlignment = Alignment.Center
                            ) {
                                if (colorInput == hex) {
                                    Icon(Icons.Rounded.Check, contentDescription = null, tint = Color(0xFF0B0B10), modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val updated = rows.map {
                            if (it.id == targetRow.id) it.copy(label = labelInput.ifBlank { it.label }, colorHex = colorInput) else it
                        }
                        rows = updated
                        onSaveTierList(activeListId, editableTitle, editableCategory, updated)
                        editingRow = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet)
                ) {
                    Text(s.apply, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingRow = null }) { Text(s.cancel) }
            }
        )
    }

    // Rename Tier List Title Dialog
    if (showTitleDialog) {
        var tempTitle by remember(editableTitle) { mutableStateOf(editableTitle) }
        AlertDialog(
            onDismissRequest = { showTitleDialog = false },
            title = { Text(s.tierTitleDialog) },
            text = {
                OutlinedTextField(
                    value = tempTitle,
                    onValueChange = { if (it.length <= 60) tempTitle = it },
                    singleLine = true,
                    label = { Text(s.listNameLabel) }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        editableTitle = tempTitle.ifBlank { editableTitle }
                        onSaveTierList(activeListId, editableTitle, editableCategory, rows)
                        showTitleDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet)
                ) {
                    Text(s.save, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTitleDialog = false }) { Text(s.cancel) }
            }
        )
    }

    // Viral Branded Export Studio Dialog (9:16 Story & 1:1 Square)
    if (showShareDialog) {
        AlertDialog(
            onDismissRequest = { showShareDialog = false },
            title = { Text(s.shareTierTitle, style = MaterialTheme.typography.headlineSmall) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = s.shareTierDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Mini live visual preview card
                    Surface(
                        color = Color(0xFF0E0E18),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, ElectricViolet.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("ARŞİVİM TIER LIST", style = MaterialTheme.typography.labelSmall, color = ElectricVioletBright)
                            Text(editableTitle, style = MaterialTheme.typography.titleMedium, color = Color.White)
                            Spacer(Modifier.height(4.dp))
                            rows.take(5).forEach { r ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(parseHexColor(r.colorHex)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(r.label.take(2), style = MaterialTheme.typography.labelSmall, color = Color(0xFF0B0B10))
                                    }
                                    Text(
                                        text = if (r.itemIds.isEmpty()) "—" else r.itemIds.mapNotNull { catalogById[it]?.localizedTitle(s) }.joinToString(", "),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFC4C4DA),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "@$username • arsivim.app",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF8484A0),
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                val res = ExportShareHelper.shareTierListImage(
                                    context = context,
                                    title = editableTitle,
                                    username = username,
                                    rows = rows,
                                    catalogLookup = { catalogById[it] },
                                    aspect = ExportAspect.STORY_9_16
                                )
                                if (res.isFailure) onShowMessage(s.imageExportFailed)
                                showShareDialog = false
                            },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                            modifier = Modifier.weight(1f).testTag("export_story_9_16")
                        ) {
                            Text(s.story916, color = Color.White, style = MaterialTheme.typography.labelLarge)
                        }
                        OutlinedButton(
                            onClick = {
                                val res = ExportShareHelper.shareTierListImage(
                                    context = context,
                                    title = editableTitle,
                                    username = username,
                                    rows = rows,
                                    catalogLookup = { catalogById[it] },
                                    aspect = ExportAspect.SQUARE_1_1
                                )
                                if (res.isFailure) onShowMessage(s.imageExportFailed)
                                showShareDialog = false
                            },
                            shape = CircleShape,
                            modifier = Modifier.weight(1f).testTag("export_square_1_1")
                        ) {
                            Text(s.square11, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showShareDialog = false }) { Text(s.close) }
            }
        )
    }
}

@Composable
private fun DraggableTierTile(
    item: MediaItem,
    justDropped: Boolean,
    tileWidthDp: Int = 52,
    isSTier: Boolean = false,
    onTap: () -> Unit,
    onDragStart: (Offset) -> Unit,
    onDragDelta: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit
) {
    var tileOriginInRoot by remember { mutableStateOf(Offset.Zero) }
    val bounceScale by animateFloatAsState(
        targetValue = if (justDropped) 1.06f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "tier_drop_bounce"
    )
    val tileShape = RoundedCornerShape(10.dp)
    val baseModifier = Modifier
        .scale(bounceScale)
        .width(tileWidthDp.dp)
        .aspectRatio(2f / 3f)
        .onGloballyPositioned { coords ->
            tileOriginInRoot = coords.boundsInRoot().topLeft
        }
        .border(
            width = if (isSTier) 1.25.dp else 1.dp,
            color = if (isSTier) StarGold.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.16f),
            shape = tileShape
        )
        .clickable(onClick = onTap)
        .pointerInput(item.id) {
            detectDragGesturesAfterLongPress(
                onDragStart = { localOffset ->
                    onDragStart(tileOriginInRoot + localOffset)
                },
                onDrag = { change, dragAmount ->
                    change.consume()
                    onDragDelta(dragAmount)
                },
                onDragEnd = onDragEnd,
                onDragCancel = onDragCancel
            )
        }
        .testTag("tier_tile_${item.id}")

    val tileBody: @Composable androidx.compose.foundation.layout.BoxScope.() -> Unit = {
        PosterArtwork(item = item, modifier = Modifier.fillMaxSize())
        val s = appStrings()
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(Color(0xBB0B0B10))
                .padding(horizontal = 4.dp, vertical = 2.dp)
        ) {
            Text(
                text = item.localizedTitle(s),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }

    if (isSTier) {
        HolographicTiltCard(
            shape = tileShape,
            cornerRadius = 10.dp,
            style = HolographicStyle.PRISMATIC_S_TIER,
            accentColor = StarGold,
            maxTiltDegrees = 12f,
            foilIntensity = 1.15f,
            modifier = baseModifier
                .shadow(8.dp, tileShape, ambientColor = StarGold.copy(alpha = 0.45f), spotColor = Color.Black.copy(alpha = 0.4f)),
            content = tileBody
        )
    } else {
        Box(
            modifier = baseModifier.clip(tileShape),
            content = tileBody
        )
    }
}

@Composable
private fun PoolChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val ext = LocalArsivimColors.current
    val haptic = LocalHapticFeedback.current
    val bg by animateColorAsState(
        targetValue = if (selected) ElectricViolet else MaterialTheme.colorScheme.surface,
        animationSpec = tween(180),
        label = "pool_chip_bg"
    )
    Surface(
        color = bg,
        shape = CircleShape,
        modifier = Modifier
            .border(1.dp, if (selected) ext.accentBright else ext.borderSubtle, CircleShape)
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
        )
    }
}

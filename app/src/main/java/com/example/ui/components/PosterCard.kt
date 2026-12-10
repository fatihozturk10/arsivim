package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.MediaItem
import com.example.data.TrackingStatus
import com.example.data.UserMediaEntry
import com.example.ui.i18n.appStrings
import com.example.ui.i18n.localizedLabel
import com.example.ui.i18n.localizedSingular
import com.example.ui.i18n.localizedTitle
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.LocalArsivimColors
import com.example.ui.theme.StarGold
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PosterCard(
    item: MediaItem,
    userEntry: UserMediaEntry?,
    onClick: () -> Unit,
    onQuickStatus: (TrackingStatus) -> Unit,
    onQuickRate: () -> Unit,
    onQuickAddTier: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val extColors = LocalArsivimColors.current
    val s = appStrings()
    val morph = LocalPosterMorphController.current
    val interactionSource = remember { MutableInteractionSource() }
    val morphSlotKey = remember(item.id, interactionSource) {
        "poster_${item.id}_${System.identityHashCode(interactionSource)}"
    }
    val isPressed by interactionSource.collectIsPressedAsState()
    var showQuickMenu by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = when {
            showQuickMenu -> 1.05f
            isPressed -> 0.96f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "poster_scale"
    )

    val status = userEntry?.parsedStatus
    val userRating = userEntry?.rating ?: 0.0

    Box(
        modifier = modifier
            .scale(scale)
            .aspectRatio(2f / 3f)
            .trackPosterMorphSource(morphSlotKey)
            .shadow(
                elevation = if (extColors.isDark) 10.dp else 6.dp,
                shape = RoundedCornerShape(12.dp),
                ambientColor = status?.color ?: Color.Black.copy(alpha = 0.45f),
                spotColor = Color.Black.copy(alpha = 0.45f)
            )
            .clip(RoundedCornerShape(12.dp))
            .border(
                width = if (status != null) 1.2.dp else 1.dp,
                color = if (status != null) status.color.copy(alpha = 0.55f) else extColors.borderSubtle,
                shape = RoundedCornerShape(12.dp)
            )
            .combinedClickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = Color.White),
                onClick = {
                    morph.prepareOpen(item = item, slotKey = morphSlotKey, sourceCornerRadiusDp = 12f)
                    onClick()
                },
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    showQuickMenu = true
                }
            )
            .testTag("poster_card_${item.id}")
    ) {
        PosterArtwork(
            item = item,
            modifier = Modifier.fillMaxSize()
        )

        // Subtle dark gradient at bottom so title & year remain crisp over any poster
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Black.copy(alpha = 0.25f),
                        0.42f to Color.Transparent,
                        0.72f to Color(0xBB0B0B10),
                        1.0f to Color(0xF00B0B10)
                    )
                )
        )

        // Thin colored top status strip when tracked (skip on WISHLIST where the silk ribbon owns the top corner)
        if (status != null && status != TrackingStatus.WISHLIST) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.5.dp)
                    .align(Alignment.TopCenter)
                    .background(status.color)
            )
        }

        // Elegant unfurling bookmark ribbon in top-right corner when added to Wishlist
        BookmarkRibbonOverlay(
            visible = status == TrackingStatus.WISHLIST,
            width = 22.dp,
            height = 34.dp,
            contentDesc = TrackingStatus.WISHLIST.localizedLabel(item.type, s),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 9.dp)
        )

        // Top row: Type badge (left) + Status indicator (right)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = Color(0xB30B0B10),
                shape = CircleShape,
                modifier = Modifier.border(0.75.dp, Color.White.copy(alpha = 0.16f), CircleShape)
            ) {
                Text(
                    text = item.type.localizedSingular(s),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }

            when (status) {
                TrackingStatus.COMPLETED -> {
                    AnimatedDrawnCheckmark(
                        checked = true,
                        size = 24.dp,
                        accentColor = status.color,
                        checkColor = Color(0xFF0B0B10),
                        filledDisc = true,
                        contentDesc = status.localizedLabel(item.type, s)
                    )
                }
                TrackingStatus.IN_PROGRESS, TrackingStatus.DROPPED -> {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(status.color.copy(alpha = 0.92f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = statusIcon(status),
                            contentDescription = status.localizedLabel(item.type, s),
                            tint = Color(0xFF0B0B10),
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
                TrackingStatus.WISHLIST, null -> Unit
            }
        }

        // Bottom overlay: Title, year (left) & rating badge (right)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.localizedTitle(s),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        lineHeight = 16.sp
                    ),
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${item.year}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFB8B8CC)
                )
            }

            Spacer(Modifier.width(6.dp))

            val displayScore = if (userRating > 0.0) userRating else item.communityRating
            val badgeBg = if (userRating > 0.0) ElectricViolet else Color(0xCC161622)
            Surface(
                color = badgeBg,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.border(
                    width = 0.75.dp,
                    color = if (userRating > 0.0) Color.White.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(8.dp)
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = s.score,
                        tint = if (userRating > 0.0) Color.White else StarGold,
                        modifier = Modifier.size(11.dp)
                    )
                    Text(
                        text = String.format(Locale.US, "%.1f", displayScore),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
            }
        }
    }

    if (showQuickMenu) {
        PosterQuickActionDialog(
            item = item,
            userEntry = userEntry,
            onDismiss = { showQuickMenu = false },
            onQuickStatus = { st ->
                showQuickMenu = false
                onQuickStatus(st)
            },
            onQuickRate = {
                showQuickMenu = false
                morph.prepareOpen(item = item, slotKey = morphSlotKey, sourceCornerRadiusDp = 12f)
                onQuickRate()
            },
            onQuickAddTier = {
                showQuickMenu = false
                onQuickAddTier()
            }
        )
    }
}

fun statusIcon(status: TrackingStatus): ImageVector = when (status) {
    TrackingStatus.COMPLETED -> Icons.Rounded.CheckCircle
    TrackingStatus.IN_PROGRESS -> Icons.Rounded.PlayArrow
    TrackingStatus.WISHLIST -> Icons.Rounded.BookmarkAdd
    TrackingStatus.DROPPED -> Icons.Rounded.Close
}

@Composable
private fun PosterQuickActionDialog(
    item: MediaItem,
    userEntry: UserMediaEntry?,
    onDismiss: () -> Unit,
    onQuickStatus: (TrackingStatus) -> Unit,
    onQuickRate: () -> Unit,
    onQuickAddTier: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val s = appStrings()
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xD907070C))
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.84f)
                    .clickable(enabled = false) {}
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Enlarged preview poster
                Box(
                    modifier = Modifier
                        .width(164.dp)
                        .aspectRatio(2f / 3f)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.5.dp, ElectricViolet.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                ) {
                    PosterArtwork(item = item, modifier = Modifier.fillMaxSize())
                }

                Spacer(Modifier.height(14.dp))
                Text(
                    text = item.localizedTitle(s),
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White
                )
                Text(
                    text = "${item.type.localizedSingular(s)} • ${item.year}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFA0A0B8)
                )

                Spacer(Modifier.height(18.dp))

                Surface(
                    color = Color(0xFF171724),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(20.dp))
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        QuickMenuRow(
                            icon = Icons.Rounded.CheckCircle,
                            tint = TrackingStatus.COMPLETED.color,
                            label = TrackingStatus.COMPLETED.localizedLabel(item.type, s),
                            active = userEntry?.parsedStatus == TrackingStatus.COMPLETED,
                            selectedTag = s.selected,
                            useAnimatedCheck = true,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onQuickStatus(TrackingStatus.COMPLETED)
                            }
                        )
                        QuickMenuRow(
                            icon = Icons.Rounded.BookmarkAdd,
                            tint = TrackingStatus.WISHLIST.color,
                            label = s.addToList,
                            active = userEntry?.parsedStatus == TrackingStatus.WISHLIST,
                            selectedTag = s.selected,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onQuickStatus(TrackingStatus.WISHLIST)
                            }
                        )
                        QuickMenuRow(
                            icon = Icons.Rounded.Star,
                            tint = StarGold,
                            label = s.rateAndLogTime,
                            active = (userEntry?.rating ?: 0.0) > 0.0,
                            selectedTag = s.selected,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onQuickRate()
                            }
                        )
                        QuickMenuRow(
                            icon = Icons.Rounded.Layers,
                            tint = ElectricViolet,
                            label = s.addToTierS,
                            active = false,
                            selectedTag = s.selected,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onQuickAddTier()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickMenuRow(
    icon: ImageVector,
    tint: Color,
    label: String,
    active: Boolean,
    selectedTag: String,
    useAnimatedCheck: Boolean = false,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (active) tint.copy(alpha = 0.14f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (useAnimatedCheck) {
            AnimatedDrawnCheckmark(
                checked = active,
                size = 22.dp,
                accentColor = tint,
                checkColor = Color(0xFF0B0B10),
                filledDisc = active,
                contentDesc = label
            )
        } else {
            Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            modifier = Modifier.weight(1f)
        )
        if (active) {
            Text(
                text = selectedTag,
                style = MaterialTheme.typography.labelSmall,
                color = tint
            )
        }
    }
}

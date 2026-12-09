package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.MediaItem
import com.example.data.MediaType
import com.example.data.TrackingStatus
import com.example.ui.components.PosterArtwork
import com.example.ui.components.statusIcon
import com.example.ui.i18n.appStrings
import com.example.ui.i18n.localizedLabel
import com.example.ui.i18n.localizedTitle
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.LocalArsivimColors
import com.example.ui.theme.StarGold
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickAddSheet(
    catalog: List<MediaItem>,
    onDismiss: () -> Unit,
    onQuickSave: (item: MediaItem, status: TrackingStatus, rating: Double, minutes: Long) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val ext = LocalArsivimColors.current
    val s = appStrings()
    val haptic = LocalHapticFeedback.current

    var filterText by remember { mutableStateOf("") }
    var selectedItem by remember { mutableStateOf(catalog.firstOrNull()) }
    var selectedStatus by remember { mutableStateOf(TrackingStatus.COMPLETED) }
    var rating by remember { mutableDoubleStateOf(9.0) }

    val matching = remember(filterText, catalog) {
        if (filterText.isBlank()) catalog.take(10)
        else catalog.filter {
            it.title.contains(filterText, ignoreCase = true) ||
                it.originalTitle.contains(filterText, ignoreCase = true)
        }.take(10)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = s.quickAdd,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            OutlinedTextField(
                value = filterText,
                onValueChange = { filterText = it },
                placeholder = { Text(s.quickAddSearchPlaceholder) },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = ext.accentBright)
                },
                trailingIcon = {
                    if (filterText.isNotEmpty()) {
                        IconButton(onClick = { filterText = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = s.clear)
                        }
                    }
                },
                singleLine = true,
                shape = CircleShape,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = ext.elevatedSurface,
                    unfocusedContainerColor = ext.elevatedSurface,
                    focusedBorderColor = ElectricViolet,
                    unfocusedBorderColor = ext.borderSubtle
                ),
                modifier = Modifier.fillMaxWidth()
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(matching, key = { it.id }) { item ->
                    val isPicked = selectedItem?.id == item.id
                    Column(
                        modifier = Modifier
                            .width(86.dp)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedItem = item
                            },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        PosterArtwork(
                            item = item,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(2f / 3f)
                                .clip(RoundedCornerShape(10.dp))
                                .border(
                                    width = if (isPicked) 2.5.dp else 1.dp,
                                    color = if (isPicked) ext.accentBright else ext.borderSubtle,
                                    shape = RoundedCornerShape(10.dp)
                                )
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = item.localizedTitle(s),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isPicked) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (isPicked) ext.accentBright else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            selectedItem?.let { item ->
                // 2x2 status grid so labels never clip across TR / EN / DE
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TrackingStatus.entries.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            pair.forEach { st ->
                                val active = selectedStatus == st
                                val pillBg by animateColorAsState(
                                    targetValue = if (active) st.color.copy(alpha = 0.20f) else ext.elevatedSurface,
                                    animationSpec = tween(180),
                                    label = "quick_status_bg"
                                )
                                Surface(
                                    color = pillBg,
                                    shape = CircleShape,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(46.dp)
                                        .border(
                                            1.dp,
                                            if (active) st.color else ext.borderSubtle,
                                            CircleShape
                                        )
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            selectedStatus = st
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
                                    ) {
                                        Icon(
                                            imageVector = statusIcon(st),
                                            contentDescription = null,
                                            tint = if (active) st.color else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = st.localizedLabel(item.type, s),
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                            ),
                                            color = if (active) st.color else MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Numeric score readout + spring-animated 1..10 stars
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(ext.elevatedSurface)
                        .border(1.dp, ext.borderSubtle, RoundedCornerShape(16.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = s.myRatingLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Surface(
                            color = StarGold.copy(alpha = 0.16f),
                            shape = CircleShape
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.Star, contentDescription = null, tint = StarGold, modifier = Modifier.size(14.dp))
                                Text(
                                    text = "${String.format(Locale.US, "%.1f", rating)} / 10",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (star in 1..10) {
                            val filled = rating >= star.toDouble()
                            val isSelectedStar = rating == star.toDouble()
                            val starScale by animateFloatAsState(
                                targetValue = if (isSelectedStar) 1.18f else 1f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMedium
                                ),
                                label = "quick_star_$star"
                            )
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        rating = star.toDouble()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (filled) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                    contentDescription = "$star ${s.score}",
                                    tint = if (filled) StarGold else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                    modifier = Modifier
                                        .size(26.dp)
                                        .graphicsLayer {
                                            scaleX = starScale
                                            scaleY = starScale
                                        }
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        val defaultMins = when (item.type) {
                            MediaType.MOVIE -> item.defaultRuntimeMinutes.toLong()
                            MediaType.SERIES -> (item.defaultRuntimeMinutes * item.totalEpisodes).toLong()
                            MediaType.GAME -> item.defaultRuntimeMinutes.toLong()
                        }
                        onQuickSave(item, selectedStatus, rating, defaultMins)
                        onDismiss()
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("quick_add_confirm_button")
                ) {
                    Text(
                        text = "${item.localizedTitle(s)} • ${s.addToMyArchiveSuffix}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

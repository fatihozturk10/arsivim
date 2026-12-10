package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.i18n.appStrings
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ElectricVioletBright
import com.example.ui.theme.LocalArsivimColors
import kotlinx.coroutines.launch

enum class MainTab(
    val labelTr: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    DISCOVER("Keşfet", Icons.Rounded.Explore, Icons.Outlined.Explore),
    SEARCH("Arama", Icons.Rounded.Search, Icons.Outlined.Search),
    TIER_LIST("Tier List", Icons.Rounded.Layers, Icons.Outlined.Layers),
    PROFILE("Profil", Icons.Rounded.Person, Icons.Outlined.Person)
}

@Composable
fun FloatingGlassNavBar(
    selectedTab: MainTab,
    visible: Boolean,
    onSelectTab: (MainTab) -> Unit,
    onQuickAddClick: () -> Unit,
    onReportAnchor: (String, Rect) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val ext = LocalArsivimColors.current
    val haptic = LocalHapticFeedback.current
    val s = appStrings()

    // Track local tab bounds inside the bar to drive the liquid-stretching indicator capsule
    val tabBounds = remember { mutableStateMapOf<MainTab, Rect>() }
    val pillLeft = remember { Animatable(0f) }
    val pillRight = remember { Animatable(0f) }
    var initialized by remember { mutableStateOf(false) }

    val targetBounds = tabBounds[selectedTab]
    LaunchedEffect(selectedTab, targetBounds) {
        val target = targetBounds ?: return@LaunchedEffect
        if (!initialized) {
            pillLeft.snapTo(target.left)
            pillRight.snapTo(target.right)
            initialized = true
        } else {
            val movingRight = target.left >= pillLeft.value
            // Asymmetric dual-edge spring: leading edge shoots forward while trailing edge
            // follows elastically — creating an unmistakable liquid stretch across tabs
            val leadingSpec = spring<Float>(
                dampingRatio = 0.78f,
                stiffness = 620f
            )
            val trailingSpec = spring<Float>(
                dampingRatio = 0.70f,
                stiffness = 285f
            )
            launch {
                pillLeft.animateTo(
                    targetValue = target.left,
                    animationSpec = if (movingRight) trailingSpec else leadingSpec
                )
            }
            launch {
                pillRight.animateTo(
                    targetValue = target.right,
                    animationSpec = if (movingRight) leadingSpec else trailingSpec
                )
            }
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .widthIn(max = 500.dp)
                    .fillMaxWidth()
                    .shadow(
                        elevation = 20.dp,
                        shape = RoundedCornerShape(30.dp),
                        ambientColor = ElectricViolet.copy(alpha = 0.28f),
                        spotColor = Color.Black.copy(alpha = 0.6f)
                    )
                    .clip(RoundedCornerShape(30.dp))
                    .background(ext.glassSurface)
                    .border(
                        width = 1.dp,
                        color = if (ext.isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(30.dp)
                    )
                    .padding(horizontal = 10.dp, vertical = 8.dp)
                    .drawBehind {
                        val ref = targetBounds ?: return@drawBehind
                        if (!initialized) return@drawBehind
                        val left = minOf(pillLeft.value, pillRight.value)
                        val right = maxOf(pillLeft.value, pillRight.value)
                        val width = (right - left).coerceAtLeast(1f)
                        val baseHeight = ref.height.coerceAtLeast(1f)
                        val vScale = MicroAnimationMath.liquidPillVerticalScale(width, ref.width)
                        val pillHeight = baseHeight * vScale
                        val top = ref.top + (baseHeight - pillHeight) / 2f
                        val corner = CornerRadius(20.dp.toPx(), 20.dp.toPx())

                        // Extra luminous boost during active liquid stretch
                        val stretchFactor = ((width / ref.width.coerceAtLeast(1f)) - 1f).coerceIn(0f, 1f)
                        val fillAlpha = (if (ext.isDark) 0.22f else 0.14f) + stretchFactor * 0.10f

                        // Soft ambient halo beneath the liquid capsule
                        drawRoundRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    ElectricViolet.copy(alpha = fillAlpha * 0.85f),
                                    ElectricVioletBright.copy(alpha = fillAlpha * 1.15f),
                                    ElectricViolet.copy(alpha = fillAlpha * 0.85f)
                                ),
                                startX = left,
                                endX = right
                            ),
                            topLeft = Offset(left, top),
                            size = Size(width, pillHeight),
                            cornerRadius = corner
                        )

                        // Specular glass rim border on the sliding capsule
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = if (ext.isDark) 0.26f else 0.35f),
                                    ElectricVioletBright.copy(alpha = 0.28f + stretchFactor * 0.22f)
                                ),
                                startY = top,
                                endY = top + pillHeight
                            ),
                            topLeft = Offset(left + 0.5.dp.toPx(), top + 0.5.dp.toPx()),
                            size = Size((width - 1.dp.toPx()).coerceAtLeast(1f), (pillHeight - 1.dp.toPx()).coerceAtLeast(1f)),
                            cornerRadius = corner,
                            style = Stroke(width = 1.dp.toPx())
                        )

                        // Crisp glowing indicator filament at the top center of the liquid pill
                        val filamentW = (width * 0.34f).coerceIn(14.dp.toPx(), 34.dp.toPx())
                        val cx = (left + right) * 0.5f
                        drawLine(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    ElectricVioletBright.copy(alpha = 0.9f),
                                    Color.Transparent
                                ),
                                startX = cx - filamentW / 2f,
                                endX = cx + filamentW / 2f
                            ),
                            start = Offset(cx - filamentW / 2f, top + 1.5.dp.toPx()),
                            end = Offset(cx + filamentW / 2f, top + 1.5.dp.toPx()),
                            strokeWidth = 2.dp.toPx()
                        )
                    },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NavTabItem(
                    tab = MainTab.DISCOVER,
                    selected = selectedTab == MainTab.DISCOVER,
                    onClick = { onSelectTab(MainTab.DISCOVER) },
                    modifier = Modifier
                        .weight(1f)
                        .onGloballyPositioned { coords ->
                            tabBounds[MainTab.DISCOVER] = coords.boundsInParent()
                            onReportAnchor(TourAnchorKeys.TAB_DISCOVER, coords.boundsInRoot())
                        }
                )
                NavTabItem(
                    tab = MainTab.SEARCH,
                    selected = selectedTab == MainTab.SEARCH,
                    onClick = { onSelectTab(MainTab.SEARCH) },
                    modifier = Modifier
                        .weight(1f)
                        .onGloballyPositioned { coords ->
                            tabBounds[MainTab.SEARCH] = coords.boundsInParent()
                            onReportAnchor(TourAnchorKeys.TAB_SEARCH, coords.boundsInRoot())
                        }
                )

                // Center glowing "+" Quick Add button with tactile press spring
                val addInteraction = remember { MutableInteractionSource() }
                val addPressed by addInteraction.collectIsPressedAsState()
                val addScale by animateFloatAsState(
                    targetValue = if (addPressed) 0.90f else 1f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "add_fab_scale"
                )
                Box(
                    modifier = Modifier
                        .onGloballyPositioned { onReportAnchor(TourAnchorKeys.QUICK_ADD, it.boundsInRoot()) }
                        .scale(addScale)
                        .size(50.dp)
                        .shadow(14.dp, CircleShape, ambientColor = ElectricViolet, spotColor = ElectricViolet)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(ElectricVioletBright, ElectricViolet)
                            )
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape)
                        .clickable(
                            interactionSource = addInteraction,
                            indication = androidx.compose.material3.ripple(color = Color.White)
                        ) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onQuickAddClick()
                        }
                        .testTag("nav_quick_add_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = s.quickAdd,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }

                NavTabItem(
                    tab = MainTab.TIER_LIST,
                    selected = selectedTab == MainTab.TIER_LIST,
                    onClick = { onSelectTab(MainTab.TIER_LIST) },
                    modifier = Modifier
                        .weight(1f)
                        .onGloballyPositioned { coords ->
                            tabBounds[MainTab.TIER_LIST] = coords.boundsInParent()
                            onReportAnchor(TourAnchorKeys.TAB_TIER_LIST, coords.boundsInRoot())
                        }
                )
                NavTabItem(
                    tab = MainTab.PROFILE,
                    selected = selectedTab == MainTab.PROFILE,
                    onClick = { onSelectTab(MainTab.PROFILE) },
                    modifier = Modifier
                        .weight(1f)
                        .onGloballyPositioned { coords ->
                            tabBounds[MainTab.PROFILE] = coords.boundsInParent()
                            onReportAnchor(TourAnchorKeys.TAB_PROFILE, coords.boundsInRoot())
                        }
                )
            }
        }
    }
}

@Composable
private fun NavTabItem(
    tab: MainTab,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalArsivimColors.current
    val haptic = LocalHapticFeedback.current
    val iconScale by animateFloatAsState(
        targetValue = if (selected) 1.12f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "tab_icon_scale"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) ext.accentBright else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(220),
        label = "tab_color"
    )

    val s = appStrings()
    val tabLabel = when (tab) {
        MainTab.DISCOVER -> s.tabDiscover
        MainTab.SEARCH -> s.tabSearch
        MainTab.TIER_LIST -> s.tabTierList
        MainTab.PROFILE -> s.tabProfile
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    if (!selected) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            )
            .padding(vertical = 6.dp, horizontal = 2.dp)
            .testTag("nav_tab_${tab.name.lowercase()}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
            contentDescription = tabLabel,
            tint = contentColor,
            modifier = Modifier
                .size(22.dp)
                .scale(iconScale)
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = tabLabel,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            maxLines = 1
        )
    }
}

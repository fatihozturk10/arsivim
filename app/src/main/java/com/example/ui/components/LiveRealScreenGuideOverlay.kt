package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MediaType
import com.example.ui.i18n.AppLanguage
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ElectricVioletBright
import com.example.ui.theme.StarGold
import com.example.ui.theme.StatusCompleted
import com.example.ui.theme.StatusWishlist
import com.example.ui.theme.TierSColor

enum class LiveGuideStep {
    PICK_MEDIA,
    MARK_DETAIL,
    GO_TO_TIER_LIST,
    RANK_ON_TIER_LIST,
    DONE
}

data class LiveDetailProgress(
    val rated: Boolean = false,
    val statusPicked: Boolean = false,
    val timeAdjusted: Boolean = false
)

/**
 * Floating, non-touch-blocking live Coach HUD rendered directly over the app's REAL screens
 * (DiscoverScreen -> MediaDetailScreen -> TierListScreen).
 *
 * All touches outside this compact card pass straight through to the underlying real screens
 * so users genuinely tap real posters, adjust real playtime/status/ratings, save, and rank
 * directly on the real Tier List.
 */
@Composable
fun LiveRealScreenGuideBanner(
    step: LiveGuideStep,
    language: AppLanguage,
    guidedMediaTitle: String?,
    guidedMediaType: MediaType?,
    detailProgress: LiveDetailProgress,
    isBottomNavVisible: Boolean,
    onJumpToTierList: () -> Unit,
    onCloseGuide: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var dockedAtTop by remember { mutableStateOf(false) }

    val stepNumber = when (step) {
        LiveGuideStep.PICK_MEDIA -> 1
        LiveGuideStep.MARK_DETAIL -> 2
        LiveGuideStep.GO_TO_TIER_LIST -> 3
        LiveGuideStep.RANK_ON_TIER_LIST -> 4
        LiveGuideStep.DONE -> 4
    }

    val accentColor by animateColorAsState(
        targetValue = when (step) {
            LiveGuideStep.PICK_MEDIA -> ElectricVioletBright
            LiveGuideStep.MARK_DETAIL -> StatusWishlist
            LiveGuideStep.GO_TO_TIER_LIST -> StarGold
            LiveGuideStep.RANK_ON_TIER_LIST -> TierSColor
            LiveGuideStep.DONE -> StatusCompleted
        },
        animationSpec = tween(320),
        label = "live_guide_accent"
    )

    val infinite = rememberInfiniteTransition(label = "live_guide_pulse")
    val borderPulse by infinite.animateFloat(
        initialValue = 0.45f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "live_guide_border_pulse"
    )

    val title = when (step) {
        LiveGuideStep.PICK_MEDIA -> when (language) {
            AppLanguage.TR -> "Adım 1/4 • Gerçek bir afişe dokun"
            AppLanguage.EN -> "Step 1/4 • Tap any real poster"
            AppLanguage.DE -> "Schritt 1/4 • Tippe auf ein Poster"
        }
        LiveGuideStep.MARK_DETAIL -> when (language) {
            AppLanguage.TR -> "Adım 2/4 • İşaretle, süre ayarla & Kaydet"
            AppLanguage.EN -> "Step 2/4 • Set status, time & Save"
            AppLanguage.DE -> "Schritt 2/4 • Status, Zeit & Speichern"
        }
        LiveGuideStep.GO_TO_TIER_LIST -> when (language) {
            AppLanguage.TR -> "Adım 3/4 • Şimdi Tier List'e geç"
            AppLanguage.EN -> "Step 3/4 • Now open Tier List"
            AppLanguage.DE -> "Schritt 3/4 • Jetzt zur Tier List"
        }
        LiveGuideStep.RANK_ON_TIER_LIST -> when (language) {
            AppLanguage.TR -> "Adım 4/4 • Tier List'te sırala"
            AppLanguage.EN -> "Step 4/4 • Rank on Tier List"
            AppLanguage.DE -> "Schritt 4/4 • In Tier List sortieren"
        }
        LiveGuideStep.DONE -> when (language) {
            AppLanguage.TR -> "Harika! Uygulamayı gerçekte öğrendin"
            AppLanguage.EN -> "Awesome! You've got it down"
            AppLanguage.DE -> "Super! Du beherrschst die App"
        }
    }

    val subtitle = when (step) {
        LiveGuideStep.PICK_MEDIA -> when (language) {
            AppLanguage.TR -> "Keşfet'teki filmlerden, dizilerden veya oyunlardan birine tıkla."
            AppLanguage.EN -> "Tap any movie, series, or game right here on Discover."
            AppLanguage.DE -> "Tippe hier auf Entdecken auf einen Film, eine Serie oder ein Spiel."
        }
        LiveGuideStep.MARK_DETAIL -> when (guidedMediaType) {
            MediaType.GAME -> when (language) {
                AppLanguage.TR -> "Aşağı kaydır: puan ver, durum seç, oyun saatini ayarla ve Kaydet'e bas."
                AppLanguage.EN -> "Scroll down: rate it, pick status, adjust hours & tap Save."
                AppLanguage.DE -> "Nach unten scrollen: bewerten, Status & Stunden wählen, Speichern."
            }
            MediaType.SERIES -> when (language) {
                AppLanguage.TR -> "Aşağı kaydır: puan ver, durum seç, sezon/bölüm ayarla ve Kaydet'e bas."
                AppLanguage.EN -> "Scroll down: rate it, pick status, set season/episode & tap Save."
                AppLanguage.DE -> "Nach unten scrollen: bewerten, Staffel/Folge einstellen & Speichern."
            }
            else -> when (language) {
                AppLanguage.TR -> "Aşağı kaydır: puan ver, durum seç, izleme sayısını ayarla ve Kaydet'e bas."
                AppLanguage.EN -> "Scroll down: rate it, pick status, set watch count & tap Save."
                AppLanguage.DE -> "Nach unten scrollen: bewerten, Status & Laufzeit wählen, Speichern."
            }
        }
        LiveGuideStep.GO_TO_TIER_LIST -> {
            val namePrefix = guidedMediaTitle?.let { "\"$it\" kaydedildi! " } ?: ""
            when (language) {
                AppLanguage.TR -> "${namePrefix}Şimdi Tier List ekranına geçip sıralayalım."
                AppLanguage.EN -> "${namePrefix}Now open Tier List to rank it in S–D."
                AppLanguage.DE -> "${namePrefix}Öffne jetzt die Tier List zum Einsortieren."
            }
        }
        LiveGuideStep.RANK_ON_TIER_LIST -> {
            val targetName = guidedMediaTitle
            when (language) {
                AppLanguage.TR -> if (!targetName.isNullOrBlank()) {
                    "Aşağıdaki havuzdan \"$targetName\" afişine dokun veya basılı tutup S–D satırına sürükle."
                } else {
                    "Aşağıdaki havuzdan bir afişe dokun veya basılı tutup S–D satırına sürükle."
                }
                AppLanguage.EN -> if (!targetName.isNullOrBlank()) {
                    "Tap \"$targetName\" in the pool below (or long-press & drag) into S–D."
                } else {
                    "Tap any poster in the pool below (or long-press & drag) into S–D."
                }
                AppLanguage.DE -> if (!targetName.isNullOrBlank()) {
                    "Tippe unten auf \"$targetName\" (oder ziehe es) in eine S–D Zeile."
                } else {
                    "Tippe unten auf ein Poster (oder ziehe es) in eine S–D Zeile."
                }
            }
        }
        LiveGuideStep.DONE -> when (language) {
            AppLanguage.TR -> "Gerçek sayfalarda seçtin, süre ve puan kaydettin, Tier List'e sıraladın. Profilinden Steam'i de bağlayabilirsin!"
            AppLanguage.EN -> "You picked a title, logged status & time, and ranked it on your real Tier List!"
            AppLanguage.DE -> "Du hast einen Titel gewählt, Zeit erfasst und ihn in deiner echten Tier List sortiert!"
        }
    }

    val containerPadding = if (dockedAtTop) {
        Modifier
            .statusBarsPadding()
            .padding(start = 14.dp, end = 14.dp, top = 58.dp)
    } else {
        Modifier
            .navigationBarsPadding()
            .padding(
                start = 14.dp,
                end = 14.dp,
                bottom = if (isBottomNavVisible) 90.dp else 14.dp
            )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(containerPadding),
        contentAlignment = if (dockedAtTop) Alignment.TopCenter else Alignment.BottomCenter
    ) {
        Surface(
            color = Color(0xF212121E),
            shape = RoundedCornerShape(20.dp),
            tonalElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .shadow(
                    elevation = 20.dp,
                    shape = RoundedCornerShape(20.dp),
                    ambientColor = accentColor,
                    spotColor = accentColor
                )
                .border(
                    width = 1.5.dp,
                    brush = Brush.horizontalGradient(
                        listOf(
                            accentColor.copy(alpha = 0.45f + 0.5f * borderPulse),
                            ElectricViolet.copy(alpha = 0.65f)
                        )
                    ),
                    shape = RoundedCornerShape(20.dp)
                )
                .testTag("live_real_guide_banner")
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Top progress bar + header row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(accentColor.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when (step) {
                                LiveGuideStep.DONE -> Icons.Rounded.AutoAwesome
                                LiveGuideStep.GO_TO_TIER_LIST -> Icons.Rounded.CheckCircle
                                else -> Icons.Rounded.TouchApp
                            },
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(17.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        AnimatedContent(
                            targetState = title,
                            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                            label = "guide_title_anim"
                        ) { t ->
                            Text(
                                text = t,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.height(3.dp))
                        // 4-step slim progress bars
                        Row(
                            modifier = Modifier.fillMaxWidth(0.75f),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            repeat(4) { idx ->
                                val barColor = when {
                                    step == LiveGuideStep.DONE || idx < stepNumber - 1 -> StatusCompleted
                                    idx == stepNumber - 1 -> accentColor
                                    else -> Color.White.copy(alpha = 0.16f)
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(3.dp)
                                        .clip(CircleShape)
                                        .background(barColor)
                                )
                            }
                        }
                    }

                    // Move banner Top/Bottom so it NEVER obstructs any button
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            dockedAtTop = !dockedAtTop
                        },
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("live_guide_flip_position_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SwapVert,
                            contentDescription = when (language) {
                                AppLanguage.TR -> "Konumu değiştir"
                                AppLanguage.EN -> "Move banner"
                                AppLanguage.DE -> "Position wechseln"
                            },
                            tint = Color(0xFFB4B4CC),
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onCloseGuide()
                        },
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("live_guide_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = when (language) {
                                AppLanguage.TR -> "Rehberi kapat"
                                AppLanguage.EN -> "Close guide"
                                AppLanguage.DE -> "Guide schließen"
                            },
                            tint = Color(0xFFB4B4CC),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 17.sp),
                    color = Color(0xFFDCE0F4)
                )

                // Live real-time checklist while user interacts on real MediaDetailScreen
                if (step == LiveGuideStep.MARK_DETAIL) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        GuideMiniCheck(
                            done = detailProgress.rated,
                            label = when (language) { AppLanguage.TR -> "Puan"; AppLanguage.EN -> "Rate"; AppLanguage.DE -> "Note" },
                            modifier = Modifier.weight(1f)
                        )
                        GuideMiniCheck(
                            done = detailProgress.statusPicked,
                            label = when (language) { AppLanguage.TR -> "Durum"; AppLanguage.EN -> "Status"; AppLanguage.DE -> "Status" },
                            modifier = Modifier.weight(1f)
                        )
                        GuideMiniCheck(
                            done = detailProgress.timeAdjusted,
                            label = when (language) { AppLanguage.TR -> "Süre"; AppLanguage.EN -> "Time"; AppLanguage.DE -> "Zeit" },
                            modifier = Modifier.weight(1f)
                        )
                        GuideMiniCheck(
                            done = false,
                            label = when (language) { AppLanguage.TR -> "Kaydet"; AppLanguage.EN -> "Save"; AppLanguage.DE -> "Speich." },
                            highlightNext = detailProgress.rated || detailProgress.statusPicked || detailProgress.timeAdjusted,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Direct 1-tap shortcut to Tier List on Step 3
                if (step == LiveGuideStep.GO_TO_TIER_LIST) {
                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onJumpToTierList()
                        },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElectricViolet,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                            .testTag("live_guide_go_tier_button")
                    ) {
                        Text(
                            text = when (language) {
                                AppLanguage.TR -> "Tier List Ekranına Git"
                                AppLanguage.EN -> "Open Tier List Screen"
                                AppLanguage.DE -> "Tier List öffnen"
                            },
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }

                // Final Done button on Step 5
                if (step == LiveGuideStep.DONE) {
                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onCloseGuide()
                        },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StatusCompleted,
                            contentColor = Color(0xFF061A0E)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("live_guide_finish_button")
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = when (language) {
                                AppLanguage.TR -> "Harika, Rehberi Bitir"
                                AppLanguage.EN -> "Awesome, Finish Guide"
                                AppLanguage.DE -> "Super, Guide beenden"
                            },
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GuideMiniCheck(
    done: Boolean,
    label: String,
    highlightNext: Boolean = false,
    modifier: Modifier = Modifier
) {
    val bg = when {
        done -> StatusCompleted.copy(alpha = 0.2f)
        highlightNext -> ElectricViolet.copy(alpha = 0.24f)
        else -> Color.White.copy(alpha = 0.06f)
    }
    val fg = when {
        done -> StatusCompleted
        highlightNext -> ElectricVioletBright
        else -> Color(0xFFA8A8C2)
    }
    Surface(
        color = bg,
        shape = CircleShape,
        modifier = modifier.border(
            width = 1.dp,
            color = if (done || highlightNext) fg.copy(alpha = 0.6f) else Color.White.copy(alpha = 0.08f),
            shape = CircleShape
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally)
        ) {
            Icon(
                imageVector = if (done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = if (done || highlightNext) FontWeight.Bold else FontWeight.Medium
                ),
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

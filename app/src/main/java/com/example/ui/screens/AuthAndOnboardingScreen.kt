package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.CatalogData
import com.example.data.MediaItem
import com.example.data.attemptAutoSignIn
import com.example.data.onGoogleSignInClicked
import com.example.ui.components.PosterArtwork
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.appStrings
import com.example.ui.i18n.localizedTitle
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ElectricVioletBright
import com.example.ui.theme.StatusCompleted

@Composable
fun AuthScreen(
    currentLanguage: AppLanguage = AppLanguage.TR,
    onSelectLanguage: (AppLanguage) -> Unit = {},
    onReplayIntro: () -> Unit = {},
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val s = appStrings()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = {},
            scope = scope
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        PosterCollageBackdrop(modifier = Modifier.fillMaxSize())

        // Cinematic bottom-heavy scrim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0x660B0B10),
                        0.42f to Color(0xAA0B0B10),
                        0.72f to Color(0xF20B0B10),
                        1.0f to DarkBackground
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top emblem badge + quick language toggle pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_arsivim_logo_clean),
                        contentDescription = "Arşivim",
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                    Text(
                        text = "ARŞİVİM",
                        style = MaterialTheme.typography.titleLarge.copy(letterSpacing = 1.5.sp),
                        color = Color.White
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = Color(0x99161624),
                        shape = CircleShape,
                        modifier = Modifier
                            .size(38.dp)
                            .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape)
                            .clickable(onClick = onReplayIntro)
                            .testTag("auth_replay_intro_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = s.introReplayTitle,
                                tint = ElectricVioletBright,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Surface(
                        color = Color(0x99161624),
                        shape = CircleShape,
                        modifier = Modifier
                            .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape)
                            .clickable {
                                val entries = AppLanguage.entries
                                val next = entries[(entries.indexOf(currentLanguage) + 1) % entries.size]
                                onSelectLanguage(next)
                            }
                            .testTag("auth_language_toggle")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Language,
                                contentDescription = s.appLanguageTitle,
                                tint = ElectricVioletBright,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = currentLanguage.shortCode,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.Start
            ) {
                Surface(
                    color = ElectricViolet.copy(alpha = 0.2f),
                    shape = CircleShape,
                    modifier = Modifier.border(1.dp, ElectricVioletBright.copy(alpha = 0.45f), CircleShape)
                ) {
                    Text(
                        text = s.authBadge,
                        style = MaterialTheme.typography.labelMedium,
                        color = ElectricVioletBright,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                Spacer(Modifier.height(16.dp))

                Text(
                    text = s.authHeadline,
                    style = MaterialTheme.typography.displayMedium,
                    color = Color.White
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    text = s.authSubtitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFFB4B4CC)
                )

                Spacer(Modifier.height(28.dp))

                if (errorMessage != null) {
                    Surface(
                        color = Color(0x33EF4444),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                    ) {
                        Text(
                            text = errorMessage!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFFCA5A5),
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                Button(
                    onClick = {
                        errorMessage = null
                        isLoading = true
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            onAuthSuccess = {
                                isLoading = false
                                onAuthSuccess()
                            },
                            onAuthError = { msg ->
                                isLoading = false
                                errorMessage = msg
                            },
                            scope = scope,
                            onAuthCancelled = {
                                isLoading = false
                            }
                        )
                    },
                    enabled = !isLoading,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricViolet,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("google_sign_in_button")
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = s.continueWithGoogle,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                Text(
                    text = s.authFooterNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF84849E),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun OnboardingFlowScreen(
    catalog: List<MediaItem> = CatalogData.allItems,
    onComplete: (interests: List<String>, favoriteIds: List<String>) -> Unit
) {
    var step by remember { mutableIntStateOf(0) }
    val selectedInterests = remember { mutableStateListOf("GAME", "MOVIE", "SERIES") }
    val selectedFavorites = remember { mutableStateListOf<String>() }
    val haptic = LocalHapticFeedback.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        if (step == 0) {
            PosterCollageBackdrop(modifier = Modifier.fillMaxSize().alpha(0.55f))
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            // Top step indicator pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(3) { idx ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(if (idx <= step) ElectricViolet else Color.White.copy(alpha = 0.14f))
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            AnimatedContent(
                targetState = step,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                modifier = Modifier.weight(1f),
                label = "onboarding_step"
            ) { currentStep ->
                when (currentStep) {
                    0 -> OnboardingWelcomeStep()
                    1 -> OnboardingInterestsStep(
                        selected = selectedInterests,
                        onToggle = { key ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            if (key in selectedInterests) {
                                if (selectedInterests.size > 1) selectedInterests.remove(key)
                            } else {
                                selectedInterests.add(key)
                            }
                        }
                    )
                    else -> OnboardingFavoritesStep(
                        catalog = catalog,
                        selectedIds = selectedFavorites,
                        onToggle = { id ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            if (id in selectedFavorites) {
                                selectedFavorites.remove(id)
                            } else if (selectedFavorites.size < 5) {
                                selectedFavorites.add(id)
                            }
                        }
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            val s = appStrings()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (step > 0) {
                    TextButton(
                        onClick = { step -= 1 },
                        modifier = Modifier.height(52.dp)
                    ) {
                        Text(s.back, color = Color(0xFFA0A0B8))
                    }
                }

                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        if (step < 2) {
                            step += 1
                        } else {
                            val picks = selectedFavorites.ifEmpty {
                                listOf("elden_ring", "interstellar", "the_last_of_us", "breaking_bad", "cyberpunk_2077")
                            }
                            onComplete(selectedInterests.toList(), picks)
                        }
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .testTag("onboarding_next_button")
                ) {
                    val btnLabel = when (step) {
                        0 -> s.onboardingBtnSetup
                        1 -> s.onboardingBtnContinue
                        else -> if (selectedFavorites.size >= 5) s.onboardingBtnStartFull else "${s.onboardingBtnStartPrefix} (${selectedFavorites.size}/5)"
                    }
                    Text(
                        text = btnLabel,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun OnboardingWelcomeStep() {
    val s = appStrings()
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Bottom
    ) {
        Text(
            text = s.onboardingWelcomeTitle,
            style = MaterialTheme.typography.displaySmall,
            color = Color.White
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = s.onboardingWelcomeDesc,
            style = MaterialTheme.typography.bodyLarge,
            color = Color(0xFFB6B6CE)
        )
        Spacer(Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OnboardingStatPill(s.onboardingPillTierTitle, s.onboardingPillTierSub)
            OnboardingStatPill(s.onboardingPillWrappedTitle, s.onboardingPillWrappedSub)
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun OnboardingStatPill(title: String, sub: String) {
    Surface(
        color = Color(0xCC171724),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = ElectricVioletBright)
            Text(sub, style = MaterialTheme.typography.labelSmall, color = Color(0xFFA0A0B8))
        }
    }
}

private data class InterestChoice(
    val key: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector
)

@Composable
private fun OnboardingInterestsStep(
    selected: List<String>,
    onToggle: (String) -> Unit
) {
    val s = appStrings()
    val choices = listOf(
        InterestChoice("GAME", s.gameSingular, s.interestGameSub, Icons.Rounded.SportsEsports),
        InterestChoice("MOVIE", s.movieSingular, s.interestMovieSub, Icons.Rounded.Movie),
        InterestChoice("SERIES", s.seriesSingular, s.interestSeriesSub, Icons.Rounded.LiveTv),
        InterestChoice("ANIME", s.interestAnimeTitle, s.interestAnimeSub, Icons.Rounded.AutoAwesome)
    )

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = s.onboardingInterestsTitle,
            style = MaterialTheme.typography.displaySmall,
            color = Color.White
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = s.onboardingInterestsDesc,
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFFA0A0B8)
        )
        Spacer(Modifier.height(24.dp))

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            choices.forEach { choice ->
                val isSelected = choice.key in selected
                val scale by animateFloatAsState(
                    targetValue = if (isSelected) 1.0f else 0.98f,
                    animationSpec = spring(stiffness = Spring.StiffnessMedium),
                    label = "interest_scale"
                )
                Surface(
                    color = if (isSelected) ElectricViolet.copy(alpha = 0.16f) else Color(0xFF14141F),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .scale(scale)
                        .border(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) ElectricVioletBright else Color.White.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable { onToggle(choice.key) }
                        .testTag("interest_card_${choice.key.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) ElectricViolet else Color(0xFF202030)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(choice.icon, contentDescription = choice.title, tint = Color.White)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(choice.title, style = MaterialTheme.typography.titleLarge, color = Color.White)
                            Text(choice.subtitle, style = MaterialTheme.typography.bodySmall, color = Color(0xFFA0A0B8))
                        }
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(ElectricViolet),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Check, contentDescription = "Seçili", tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingFavoritesStep(
    catalog: List<MediaItem>,
    selectedIds: List<String>,
    onToggle: (String) -> Unit
) {
    val s = appStrings()
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = s.onboardingFavTitle,
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color.White
                )
                Text(
                    text = s.onboardingFavDesc,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFA0A0B8)
                )
            }
            Surface(
                color = if (selectedIds.size == 5) StatusCompleted.copy(alpha = 0.2f) else ElectricViolet.copy(alpha = 0.2f),
                shape = CircleShape
            ) {
                Text(
                    text = "${selectedIds.size} / 5",
                    style = MaterialTheme.typography.titleSmall,
                    color = if (selectedIds.size == 5) StatusCompleted else ElectricVioletBright,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(catalog.take(15), key = { it.id }) { item ->
                val isPicked = item.id in selectedIds
                Box(
                    modifier = Modifier
                        .aspectRatio(2f / 3f)
                        .clip(RoundedCornerShape(12.dp))
                        .border(
                            width = if (isPicked) 2.5.dp else 1.dp,
                            color = if (isPicked) ElectricVioletBright else Color.White.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { onToggle(item.id) }
                        .testTag("fav_pick_${item.id}")
                ) {
                    PosterArtwork(item = item, modifier = Modifier.fillMaxSize())
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0.45f to Color.Transparent,
                                    1.0f to Color(0xE60B0B10)
                                )
                            )
                    )
                    if (isPicked) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(6.dp)
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(ElectricViolet),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Check, contentDescription = s.selected, tint = Color.White, modifier = Modifier.size(15.dp))
                        }
                    }
                    Text(
                        text = item.localizedTitle(s),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        maxLines = 2,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(7.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PosterCollageBackdrop(modifier: Modifier = Modifier) {
    val collageItems = remember {
        CatalogData.allItems.filter { !it.posterUrl.isNullOrBlank() || it.posterDrawableRes != null }
    }
    Row(
        modifier = modifier
            .rotate(-6f)
            .scale(1.16f),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        repeat(3) { col ->
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (col == 1) Spacer(Modifier.height(42.dp))
                repeat(3) { row ->
                    val item = collageItems[(col * 3 + row) % collageItems.size]
                    PosterArtwork(
                        item = item,
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(2f / 3f)
                            .clip(RoundedCornerShape(14.dp))
                    )
                }
            }
        }
    }
}

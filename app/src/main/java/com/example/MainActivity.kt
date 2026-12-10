package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AppLanguageStore
import com.example.data.AppTourSeenStore
import com.example.data.ArsivimRepository
import com.example.data.ExternalMediaClient
import com.example.data.IntroSeenStore
import com.example.data.MediaItem
import com.example.data.MediaType
import com.example.data.ThemePreference
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.performSignOut
import com.example.ui.ArsivimViewModel
import com.example.ui.components.DeviceTiltProvider
import com.example.ui.components.FloatingGlassNavBar
import com.example.ui.components.LiveDetailProgress
import com.example.ui.components.LiveGuideStep
import com.example.ui.components.LiveRealScreenGuideBanner
import com.example.ui.components.MainTab
import com.example.ui.components.PosterMorphController
import com.example.ui.components.PosterMorphHost
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.FriendsScreen
import com.example.ui.screens.IntroShowcaseScreen
import com.example.ui.screens.MediaDetailScreen
import com.example.ui.screens.OnboardingFlowScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.QuickAddSheet
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SteamConnectSheet
import com.example.ui.screens.TierListScreen
import com.example.ui.screens.VersusTournamentScreen
import com.example.ui.screens.YearRecapWrappedScreen
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.stringsFor
import com.example.ui.theme.ArsivimTheme
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.ElectricViolet
import kotlinx.coroutines.launch
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

sealed interface OverlayScreen {
    data object None : OverlayScreen
    data class MediaDetail(val mediaId: String, val returnTo: OverlayScreen = None) : OverlayScreen
    data object Friends : OverlayScreen
    data object Settings : OverlayScreen
    data object YearRecap : OverlayScreen
    data class VersusTournament(val initialCategory: MediaType? = null) : OverlayScreen
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppRoot()
        }
    }
}

@Composable
private fun AppRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentLanguage by remember(context) {
        AppLanguageStore.observe(context)
    }.collectAsStateWithLifecycle(initialValue = AppLanguage.TR)
    val introSeen by remember(context) {
        IntroSeenStore.observeSeen(context)
    }.collectAsStateWithLifecycle(initialValue = null)

    var replayingIntro by remember { mutableStateOf(false) }
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val onSelectLanguage: (AppLanguage) -> Unit = { lang ->
        scope.launch { AppLanguageStore.setLanguage(context, lang) }
    }

    val showIntro = introSeen == false || replayingIntro

    CompositionLocalProvider(
        LocalAppLanguage provides currentLanguage,
        LocalAppStrings provides stringsFor(currentLanguage)
    ) {
        when {
            introSeen == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(DarkBackground)
                )
            }
            showIntro -> {
                ArsivimTheme(themePreference = ThemePreference.DARK) {
                    IntroShowcaseScreen(
                        currentLanguage = currentLanguage,
                        onSelectLanguage = onSelectLanguage,
                        isReplay = replayingIntro,
                        onFinish = {
                            replayingIntro = false
                            scope.launch { IntroSeenStore.markSeen(context, true) }
                        }
                    )
                }
            }
            else -> {
                val user = currentUser
                if (user == null) {
                    ArsivimTheme(themePreference = ThemePreference.DARK) {
                        AuthScreen(
                            currentLanguage = currentLanguage,
                            onSelectLanguage = onSelectLanguage,
                            onReplayIntro = { replayingIntro = true },
                            onAuthSuccess = { currentUser = Firebase.auth.currentUser }
                        )
                    }
                } else {
                    val uid = user.uid
                    val displayName = user.displayName?.takeIf { it.isNotBlank() } ?: "Oyuncu"
                    val emailPrefix = user.email?.substringBefore("@")?.takeIf { it.isNotBlank() } ?: "arsivci"
                    key(uid) {
                        AuthenticatedAppShell(
                            currentUserId = uid,
                            initialDisplayName = displayName,
                            initialUsername = emailPrefix,
                            currentLanguage = currentLanguage,
                            onSelectLanguage = onSelectLanguage,
                            onReplayIntro = { replayingIntro = true },
                            onSignedOut = { currentUser = null }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthenticatedAppShell(
    currentUserId: String,
    initialDisplayName: String,
    initialUsername: String,
    currentLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onReplayIntro: () -> Unit,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: ArsivimViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                val repo = ArsivimRepository(db = db, appContext = app)
                ArsivimViewModel(
                    repository = repo,
                    externalApi = ExternalMediaClient(),
                    currentUserId = currentUserId,
                    initialDisplayName = initialDisplayName,
                    initialUsername = initialUsername
                )
            }
        }
    )

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val libraryState by viewModel.libraryState.collectAsStateWithLifecycle()
    val tierListsState by viewModel.tierListsState.collectAsStateWithLifecycle()
    val friendsState by viewModel.friendsState.collectAsStateWithLifecycle()
    val activitiesState by viewModel.activitiesState.collectAsStateWithLifecycle()
    val catalog by viewModel.catalogItems.collectAsStateWithLifecycle()
    val upcomingReleases by viewModel.upcomingReleases.collectAsStateWithLifecycle()
    val liveDiscoverFeed by viewModel.liveDiscoverFeed.collectAsStateWithLifecycle()
    val isRefreshingFeed by viewModel.isRefreshingFeed.collectAsStateWithLifecycle()
    val libraryMap by viewModel.libraryByMediaId.collectAsStateWithLifecycle()
    val remoteResults by viewModel.remoteSearchResults.collectAsStateWithLifecycle()
    val isSearchingRemote by viewModel.isSearchingRemote.collectAsStateWithLifecycle()
    val recentSearches by viewModel.recentSearches.collectAsStateWithLifecycle()
    val localTheme by viewModel.localThemePreference.collectAsStateWithLifecycle()
    val stats by viewModel.statsSummary.collectAsStateWithLifecycle()
    val snackbarMsg by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val activeTimerMediaId by viewModel.activeTimerMediaId.collectAsStateWithLifecycle()
    val activeTimerSeconds by viewModel.activeTimerSeconds.collectAsStateWithLifecycle()
    val loadingSeriesMetaIds by viewModel.loadingSeriesMetaIds.collectAsStateWithLifecycle()
    val linkedSteamAccount by viewModel.linkedSteamAccount.collectAsStateWithLifecycle()
    val steamSyncState by viewModel.steamSyncState.collectAsStateWithLifecycle()

    val profile = (profileState as? UiState.Success)?.data
    val activeTheme = profile?.let { ThemePreference.fromRaw(it.themePreference) } ?: localTheme

    var selectedTab by remember { mutableStateOf(MainTab.DISCOVER) }
    var overlay by remember { mutableStateOf<OverlayScreen>(OverlayScreen.None) }
    var requestedTierListId by remember { mutableStateOf<String?>(null) }
    var showQuickAdd by remember { mutableStateOf(false) }
    var showSteamConnectSheet by remember { mutableStateOf(false) }

    val tourSeen by remember(context) {
        AppTourSeenStore.observeSeen(context)
    }.collectAsStateWithLifecycle(initialValue = null)
    var replayingTour by remember { mutableStateOf(false) }
    var liveGuideStep by remember { mutableStateOf<LiveGuideStep?>(null) }
    var guidedMediaId by remember { mutableStateOf<String?>(null) }
    var guidedMediaTitle by remember { mutableStateOf<String?>(null) }
    var guidedMediaType by remember { mutableStateOf<MediaType?>(null) }
    var detailGuideProgress by remember { mutableStateOf(LiveDetailProgress()) }
    val tourAnchors = remember { mutableStateMapOf<String, Rect>() }

    fun startLiveGuide() {
        overlay = OverlayScreen.None
        selectedTab = MainTab.DISCOVER
        guidedMediaId = null
        guidedMediaTitle = null
        guidedMediaType = null
        detailGuideProgress = LiveDetailProgress()
        liveGuideStep = LiveGuideStep.PICK_MEDIA
    }

    fun stopLiveGuide() {
        liveGuideStep = null
        replayingTour = false
        scope.launch { AppTourSeenStore.markSeen(context, true) }
    }

    LaunchedEffect(tourSeen, replayingTour) {
        if ((tourSeen == false || replayingTour) && liveGuideStep == null) {
            startLiveGuide()
        }
    }

    LaunchedEffect(selectedTab, overlay, liveGuideStep) {
        if (liveGuideStep == LiveGuideStep.MARK_DETAIL && overlay !is OverlayScreen.MediaDetail) {
            liveGuideStep = LiveGuideStep.PICK_MEDIA
        }
        if (liveGuideStep == LiveGuideStep.GO_TO_TIER_LIST &&
            overlay == OverlayScreen.None &&
            selectedTab == MainTab.TIER_LIST
        ) {
            liveGuideStep = LiveGuideStep.RANK_ON_TIER_LIST
        }
    }

    val discoverListState = rememberLazyListState()
    val searchListState = rememberLazyListState()
    val tierListState = rememberLazyListState()
    val profileListState = rememberLazyListState()

    val currentListState = when (selectedTab) {
        MainTab.DISCOVER -> discoverListState
        MainTab.SEARCH -> searchListState
        MainTab.TIER_LIST -> tierListState
        MainTab.PROFILE -> profileListState
    }
    val navBarVisible = rememberScrollVisibility(currentListState)

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(snackbarMsg) {
        snackbarMsg?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    ArsivimTheme(themePreference = activeTheme) {
        when (val pState = profileState) {
            is UiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = ElectricViolet)
                }
            }
            else -> {
                val resolvedProfile = (pState as? UiState.Success)?.data
                    ?: UserProfile(id = currentUserId, userId = currentUserId, displayName = initialDisplayName, username = initialUsername)

                if (pState is UiState.Success && pState.data != null && !pState.data.onboardingCompleted) {
                    OnboardingFlowScreen(
                        catalog = catalog,
                        onComplete = { interests, favoriteIds ->
                            viewModel.completeOnboarding(interests, favoriteIds)
                        }
                    )
                } else {
                    val library = (libraryState as? UiState.Success)?.data ?: emptyList()
                    val tierLists = (tierListsState as? UiState.Success)?.data ?: emptyList()
                    val friends = (friendsState as? UiState.Success)?.data ?: emptyList()
                    val activities = (activitiesState as? UiState.Success)?.data ?: emptyList()

                    val morphController = remember { PosterMorphController() }

                    DeviceTiltProvider {
                        PosterMorphHost(controller = morphController) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                    ) {
                        AnimatedContent(
                            targetState = overlay,
                            transitionSpec = {
                                val involvesMediaDetail = targetState is OverlayScreen.MediaDetail || initialState is OverlayScreen.MediaDetail
                                if (involvesMediaDetail) {
                                    // Pure calm cross-fade so the spring-flying shared poster is the crisp visual anchor
                                    fadeIn(tween(240)) togetherWith fadeOut(tween(200))
                                } else {
                                    (fadeIn(tween(240)) + scaleIn(initialScale = 0.96f, animationSpec = tween(240))) togetherWith
                                        fadeOut(tween(200))
                                }
                            },
                            label = "overlay_transition",
                            modifier = Modifier.fillMaxSize()
                        ) { activeOverlay ->
                            when (activeOverlay) {
                                OverlayScreen.None -> {
                                    AnimatedContent(
                                        targetState = selectedTab,
                                        transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(180)) },
                                        label = "main_tab_transition",
                                        modifier = Modifier.fillMaxSize()
                                    ) { tab ->
                                        when (tab) {
                                            MainTab.DISCOVER -> DiscoverScreen(
                                                catalog = catalog,
                                                upcomingReleases = upcomingReleases,
                                                liveFeed = liveDiscoverFeed,
                                                isRefreshingFeed = isRefreshingFeed,
                                                libraryMap = libraryMap,
                                                activities = activities,
                                                listState = discoverListState,
                                                onRefreshFeed = { viewModel.refreshLiveDiscoverFeed(silent = false) },
                                                onOpenSearch = { selectedTab = MainTab.SEARCH },
                                                onOpenFriends = { overlay = OverlayScreen.Friends },
                                                onOpenVersusTournament = { cat -> overlay = OverlayScreen.VersusTournament(cat) },
                                                onStartGuide = {
                                                    replayingTour = true
                                                    startLiveGuide()
                                                },
                                                onOpenMedia = { item ->
                                                    if (liveGuideStep == LiveGuideStep.PICK_MEDIA) {
                                                        guidedMediaId = item.id
                                                        guidedMediaTitle = item.title
                                                        guidedMediaType = item.type
                                                        detailGuideProgress = LiveDetailProgress()
                                                        liveGuideStep = LiveGuideStep.MARK_DETAIL
                                                    }
                                                    overlay = OverlayScreen.MediaDetail(item.id)
                                                },
                                                onQuickStatus = { item, st -> viewModel.quickSetStatus(item, st) },
                                                onQuickAddTier = { item -> viewModel.addMediaToDefaultTier(item, "S") }
                                            )

                                            MainTab.SEARCH -> SearchScreen(
                                                catalog = catalog,
                                                remoteResults = remoteResults,
                                                isSearchingRemote = isSearchingRemote,
                                                recentSearches = recentSearches,
                                                libraryMap = libraryMap,
                                                listState = searchListState,
                                                onQueryChange = { viewModel.performSearch(it) },
                                                onClearRecent = { viewModel.clearRecentSearches() },
                                                onOpenMedia = { item ->
                                                    if (liveGuideStep == LiveGuideStep.PICK_MEDIA) {
                                                        guidedMediaId = item.id
                                                        guidedMediaTitle = item.title
                                                        guidedMediaType = item.type
                                                        detailGuideProgress = LiveDetailProgress()
                                                        liveGuideStep = LiveGuideStep.MARK_DETAIL
                                                    }
                                                    overlay = OverlayScreen.MediaDetail(item.id)
                                                },
                                                onQuickStatus = { item, st -> viewModel.quickSetStatus(item, st) }
                                            )

                                            MainTab.TIER_LIST -> TierListScreen(
                                                tierLists = tierLists,
                                                catalog = catalog,
                                                username = resolvedProfile.username,
                                                listState = tierListState,
                                                onSaveTierList = { id, title, cat, rows ->
                                                    viewModel.saveTierList(id, title, cat, rows)
                                                    if (liveGuideStep == LiveGuideStep.RANK_ON_TIER_LIST) {
                                                        liveGuideStep = LiveGuideStep.DONE
                                                    }
                                                },
                                                onShowMessage = { viewModel.showMessage(it) },
                                                onOpenVersusTournament = { overlay = OverlayScreen.VersusTournament() },
                                                requestedListId = requestedTierListId,
                                                onConsumeRequestedListId = { requestedTierListId = null },
                                                prioritizedMediaId = if (liveGuideStep != null) guidedMediaId else null,
                                                extraBottomPaddingDp = if (liveGuideStep != null) 140 else 0
                                            )

                                            MainTab.PROFILE -> ProfileScreen(
                                                profile = resolvedProfile,
                                                library = library,
                                                tierLists = tierLists,
                                                catalog = catalog,
                                                stats = stats,
                                                friendCount = friends.count { it.status == "ACCEPTED" },
                                                listState = profileListState,
                                                linkedSteamAccount = linkedSteamAccount,
                                                onOpenFriends = { overlay = OverlayScreen.Friends },
                                                onOpenSettings = { overlay = OverlayScreen.Settings },
                                                onOpenYearRecap = { overlay = OverlayScreen.YearRecap },
                                                onOpenSteamConnect = { showSteamConnectSheet = true },
                                                onOpenMedia = { item ->
                                                    if (liveGuideStep == LiveGuideStep.PICK_MEDIA) {
                                                        guidedMediaId = item.id
                                                        guidedMediaTitle = item.title
                                                        guidedMediaType = item.type
                                                        detailGuideProgress = LiveDetailProgress()
                                                        liveGuideStep = LiveGuideStep.MARK_DETAIL
                                                    }
                                                    overlay = OverlayScreen.MediaDetail(item.id)
                                                },
                                                onOpenTierTab = { selectedTab = MainTab.TIER_LIST },
                                                onQuickStatus = { item, st -> viewModel.quickSetStatus(item, st) },
                                                onQuickAddTier = { item -> viewModel.addMediaToDefaultTier(item, "S") },
                                                onUpdateProfile = { name, handle, bio, avatarIdx, favs ->
                                                    viewModel.updateProfile(name, handle, bio, avatarIdx, favs)
                                                }
                                            )
                                        }
                                    }
                                }

                                is OverlayScreen.MediaDetail -> {
                                    val targetItem = catalog.firstOrNull { it.id == activeOverlay.mediaId }
                                        ?: upcomingReleases.firstOrNull { it.item.id == activeOverlay.mediaId }?.item
                                        ?: remoteResults.firstOrNull { it.id == activeOverlay.mediaId }
                                        ?: viewModel.findMedia(activeOverlay.mediaId)
                                        ?: catalog.first()
                                    val returnDestination = activeOverlay.returnTo
                                    MediaDetailScreen(
                                        item = targetItem,
                                        userEntry = libraryMap[targetItem.id],
                                        catalog = catalog,
                                        libraryMap = libraryMap,
                                        isTimerRunningForThis = activeTimerMediaId == targetItem.id,
                                        activeTimerSeconds = activeTimerSeconds,
                                        isLoadingSeriesMeta = targetItem.id in loadingSeriesMetaIds,
                                        onEnsureSeriesMetadata = { viewModel.ensureSeriesMetadataLoaded(targetItem) },
                                        onBack = {
                                            morphController.beginReturnFlight(targetItem)
                                            overlay = returnDestination
                                        },
                                        onSaveEntry = { status, rating, mins, season, ep, review ->
                                            viewModel.saveFullMediaEntry(targetItem, status, rating, mins, season, ep, review)
                                            if (liveGuideStep == LiveGuideStep.MARK_DETAIL) {
                                                liveGuideStep = LiveGuideStep.GO_TO_TIER_LIST
                                            }
                                        },
                                        onDeleteEntry = {
                                            viewModel.removeLibraryEntry(targetItem.id, targetItem.title)
                                            morphController.cancelFlight()
                                            overlay = returnDestination
                                        },
                                        onTogglePlayTimer = { viewModel.togglePlayTimer(targetItem) },
                                        onAddToTier = { tierLabel ->
                                            viewModel.addMediaToDefaultTier(targetItem, tierLabel)
                                            if (liveGuideStep == LiveGuideStep.MARK_DETAIL) {
                                                liveGuideStep = LiveGuideStep.GO_TO_TIER_LIST
                                            }
                                        },
                                        onOpenSimilar = { sim: MediaItem -> overlay = OverlayScreen.MediaDetail(sim.id, returnDestination) },
                                        onQuickStatusSimilar = { sim, st -> viewModel.quickSetStatus(sim, st) },
                                        onQuickAddTierSimilar = { sim -> viewModel.addMediaToDefaultTier(sim, "S") },
                                        onGuideSignal = if (liveGuideStep == LiveGuideStep.MARK_DETAIL) {
                                            { signal ->
                                                detailGuideProgress = when (signal) {
                                                    "rating" -> detailGuideProgress.copy(rated = true)
                                                    "status" -> detailGuideProgress.copy(statusPicked = true)
                                                    "time" -> detailGuideProgress.copy(timeAdjusted = true)
                                                    else -> detailGuideProgress
                                                }
                                            }
                                        } else null,
                                        extraBottomPaddingDp = if (liveGuideStep != null) 148 else 0
                                    )
                                }

                                OverlayScreen.Friends -> FriendsScreen(
                                    myDisplayName = resolvedProfile.displayName,
                                    myUsername = resolvedProfile.username,
                                    myAvatarIndex = resolvedProfile.avatarIndex.toInt(),
                                    myLibrary = library,
                                    friends = friends,
                                    catalog = catalog,
                                    onBack = { overlay = OverlayScreen.None },
                                    onAddFriend = { viewModel.addFriend(it) },
                                    onAcceptRequest = { viewModel.acceptFriend(it) },
                                    onRemoveFriend = { viewModel.removeFriend(it) },
                                    onOpenMedia = { item -> overlay = OverlayScreen.MediaDetail(item.id, OverlayScreen.Friends) },
                                    onQuickWishlist = { item -> viewModel.quickSetStatus(item, com.example.data.TrackingStatus.WISHLIST) }
                                )

                                OverlayScreen.Settings -> SettingsScreen(
                                    profile = resolvedProfile,
                                    currentTheme = activeTheme,
                                    currentLanguage = currentLanguage,
                                    linkedSteamAccount = linkedSteamAccount,
                                    onSelectLanguage = { lang ->
                                        onSelectLanguage(lang)
                                        viewModel.showMessage(
                                            when (lang) {
                                                AppLanguage.TR -> "Uygulama dili Türkçe olarak ayarlandı."
                                                AppLanguage.EN -> "App language set to English."
                                                AppLanguage.DE -> "App-Sprache auf Deutsch eingestellt."
                                            }
                                        )
                                    },
                                    onBack = { overlay = OverlayScreen.None },
                                    onReplayIntro = onReplayIntro,
                                    onReplayTour = {
                                        replayingTour = true
                                        startLiveGuide()
                                    },
                                    onOpenSteamConnect = { showSteamConnectSheet = true },
                                    onUpdateSettings = { theme, vis, notif, pro, steam ->
                                        viewModel.updateSettings(theme, vis, notif, pro, steam)
                                    },
                                    onSignOut = {
                                        performSignOut(
                                            credentialManager = credentialManager,
                                            scope = scope,
                                            onSignOutComplete = onSignedOut
                                        )
                                    }
                                )

                                OverlayScreen.YearRecap -> YearRecapWrappedScreen(
                                    username = resolvedProfile.username,
                                    stats = stats,
                                    onClose = { overlay = OverlayScreen.None },
                                    onShowMessage = { viewModel.showMessage(it) }
                                )

                                is OverlayScreen.VersusTournament -> {
                                    VersusTournamentScreen(
                                        catalog = catalog,
                                        library = library,
                                        initialCategory = activeOverlay.initialCategory,
                                        onBack = { overlay = OverlayScreen.None },
                                        onSaveAsTierList = { title, cat, rows ->
                                            val newId = "versus_${System.currentTimeMillis()}"
                                            viewModel.saveTierList(newId, title, cat, rows)
                                            requestedTierListId = newId
                                            overlay = OverlayScreen.None
                                            selectedTab = MainTab.TIER_LIST
                                            viewModel.showMessage(
                                                when (currentLanguage) {
                                                    AppLanguage.TR -> "Turnuva Tier List'i kaydedildi!"
                                                    AppLanguage.EN -> "Tournament Tier List saved!"
                                                    AppLanguage.DE -> "Turnier-Tier-List gespeichert!"
                                                }
                                            )
                                        }
                                    )
                                }
                            }
                        }

                        // Floating Glass Navigation Bar (stays visible & interactive during live real-screen guide)
                        val showBottomNav = overlay == OverlayScreen.None && (navBarVisible || liveGuideStep != null)
                        FloatingGlassNavBar(
                            selectedTab = selectedTab,
                            visible = showBottomNav,
                            onSelectTab = { selectedTab = it },
                            onQuickAddClick = { showQuickAdd = true },
                            onReportAnchor = { key, rect -> tourAnchors[key] = rect },
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )

                        // Live Floating Coach directly over REAL screens (non-touch-blocking!)
                        val activeGuideStep = liveGuideStep
                        if (activeGuideStep != null &&
                            !showQuickAdd &&
                            !showSteamConnectSheet &&
                            overlay !is OverlayScreen.Settings &&
                            overlay !is OverlayScreen.VersusTournament
                        ) {
                            LiveRealScreenGuideBanner(
                                step = activeGuideStep,
                                language = currentLanguage,
                                guidedMediaTitle = guidedMediaTitle,
                                guidedMediaType = guidedMediaType,
                                detailProgress = detailGuideProgress,
                                isBottomNavVisible = showBottomNav,
                                onJumpToTierList = {
                                    overlay = OverlayScreen.None
                                    selectedTab = MainTab.TIER_LIST
                                    liveGuideStep = LiveGuideStep.RANK_ON_TIER_LIST
                                },
                                onCloseGuide = { stopLiveGuide() },
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        SnackbarHost(
                            hostState = snackbarHostState,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .navigationBarsPadding()
                                .padding(bottom = if (overlay == OverlayScreen.None) 88.dp else 16.dp)
                        )
                    }
                        }
                    }

                    if (showQuickAdd) {
                        QuickAddSheet(
                            catalog = catalog,
                            onDismiss = { showQuickAdd = false },
                            onQuickSave = { item, status, rating, mins ->
                                viewModel.saveFullMediaEntry(
                                    item = item,
                                    status = status,
                                    rating = rating,
                                    minutesSpent = mins,
                                    currentSeason = item.totalSeasons.toLong(),
                                    currentEpisode = item.totalEpisodes.toLong(),
                                    review = ""
                                )
                            }
                        )
                    }

                    if (showSteamConnectSheet) {
                        val lastSteamInput by viewModel.lastSteamInput.collectAsStateWithLifecycle()
                        SteamConnectSheet(
                            linkedAccount = linkedSteamAccount,
                            syncState = steamSyncState,
                            lastSteamInput = lastSteamInput,
                            existingLibraryMap = libraryMap,
                            onFetch = { query -> viewModel.fetchSteamLibrary(query) },
                            onResync = { viewModel.resyncSteamLibrary() },
                            onImportSelected = { acc, games -> viewModel.importSelectedSteamGames(acc, games) },
                            onDisconnect = { viewModel.disconnectSteamAccount() },
                            onResetState = { viewModel.resetSteamSyncState() },
                            onDismiss = { showSteamConnectSheet = false }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun rememberScrollVisibility(listState: LazyListState): Boolean {
    var previousIndex by remember(listState) { mutableIntStateOf(listState.firstVisibleItemIndex) }
    var previousOffset by remember(listState) { mutableIntStateOf(listState.firstVisibleItemScrollOffset) }
    return remember(listState) {
        derivedStateOf {
            val currentIndex = listState.firstVisibleItemIndex
            val currentOffset = listState.firstVisibleItemScrollOffset
            val visible = when {
                currentIndex == 0 && currentOffset < 80 -> true
                currentIndex < previousIndex -> true
                currentIndex > previousIndex -> false
                currentOffset < previousOffset -> true
                currentOffset > previousOffset + 12 -> false
                else -> true
            }
            previousIndex = currentIndex
            previousOffset = currentOffset
            visible
        }
    }.value
}

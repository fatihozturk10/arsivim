package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

internal val Context.arsivimDataStore by preferencesDataStore(name = "arsivim_local_cache")

object AppLanguageStore {
    private val keyLanguage = stringPreferencesKey("app_language")

    fun observe(context: Context): Flow<com.example.ui.i18n.AppLanguage> =
        context.applicationContext.arsivimDataStore.data.map { prefs ->
            com.example.ui.i18n.AppLanguage.fromRaw(prefs[keyLanguage])
        }

    suspend fun setLanguage(context: Context, language: com.example.ui.i18n.AppLanguage) {
        context.applicationContext.arsivimDataStore.edit { prefs ->
            prefs[keyLanguage] = language.name
        }
    }
}

object IntroSeenStore {
    private val keyIntroSeen = booleanPreferencesKey("intro_showcase_v1_seen")

    fun observeSeen(context: Context): Flow<Boolean?> =
        context.applicationContext.arsivimDataStore.data.map { prefs ->
            prefs[keyIntroSeen] ?: false
        }

    suspend fun markSeen(context: Context, seen: Boolean = true) {
        context.applicationContext.arsivimDataStore.edit { prefs ->
            prefs[keyIntroSeen] = seen
        }
    }
}

object AppTourSeenStore {
    private val keyTourSeen = booleanPreferencesKey("interactive_app_tour_v1_seen")

    fun observeSeen(context: Context): Flow<Boolean?> =
        context.applicationContext.arsivimDataStore.data.map { prefs ->
            prefs[keyTourSeen] ?: false
        }

    suspend fun markSeen(context: Context, seen: Boolean = true) {
        context.applicationContext.arsivimDataStore.edit { prefs ->
            prefs[keyTourSeen] = seen
        }
    }
}

class ArsivimRepository(
    private val db: FirebaseFirestore,
    private val appContext: Context,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        db = FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        ),
        appContext = context.applicationContext
    )

    private val keyTheme = stringPreferencesKey("theme_preference")
    private val keyRecentSearches = stringPreferencesKey("recent_searches_pipe")
    private val keyPosterCache = stringPreferencesKey("resolved_poster_cache_v2")

    private fun requireUserId(expectedUserId: String? = null): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("Firestore erişimi için Google ile giriş gereklidir.")
        if (expectedUserId != null) {
            check(uid == expectedUserId) { "Oturum değişti; farklı kullanıcı adına yazma reddedildi." }
        }
        return uid
    }

    // --- LOCAL DATASTORE CACHE (Theme & Recent Searches) ---

    val cachedThemeFlow: Flow<ThemePreference> = appContext.arsivimDataStore.data.map { prefs ->
        ThemePreference.fromRaw(prefs[keyTheme])
    }

    val recentSearchesFlow: Flow<List<String>> = appContext.arsivimDataStore.data.map { prefs ->
        prefs[keyRecentSearches]
            ?.split("|")
            ?.filter { it.isNotBlank() }
            ?: listOf("Elden Ring", "Interstellar", "Breaking Bad", "Arcane")
    }

    suspend fun saveLocalTheme(pref: ThemePreference) {
        appContext.arsivimDataStore.edit { it[keyTheme] = pref.name }
    }

    suspend fun addRecentSearch(query: String) {
        val cleaned = query.trim().replace("|", "")
        if (cleaned.length < 2) return
        appContext.arsivimDataStore.edit { prefs ->
            val current = prefs[keyRecentSearches]?.split("|")?.filter { it.isNotBlank() } ?: emptyList()
            val updated = (listOf(cleaned) + current.filterNot { it.equals(cleaned, ignoreCase = true) }).take(8)
            prefs[keyRecentSearches] = updated.joinToString("|")
        }
    }

    suspend fun clearRecentSearches() {
        appContext.arsivimDataStore.edit { it[keyRecentSearches] = "" }
    }

    suspend fun getCachedPosterUrls(): Map<String, Pair<String, String?>> {
        val raw = appContext.arsivimDataStore.data.first()[keyPosterCache].orEmpty()
        if (raw.isBlank()) return emptyMap()
        val result = LinkedHashMap<String, Pair<String, String?>>()
        raw.lineSequence().forEach { line ->
            val parts = line.split("\t")
            if (parts.size >= 2 && parts[0].isNotBlank() && parts[1].isNotBlank()) {
                val fallback = parts.getOrNull(2)?.takeIf { it.isNotBlank() }
                result[parts[0]] = parts[1] to fallback
            }
        }
        return result
    }

    suspend fun saveCachedPosterUrls(entries: Map<String, Pair<String, String?>>) {
        if (entries.isEmpty()) return
        appContext.arsivimDataStore.edit { prefs ->
            val existing = LinkedHashMap<String, Pair<String, String?>>()
            prefs[keyPosterCache].orEmpty().lineSequence().forEach { line ->
                val parts = line.split("\t")
                if (parts.size >= 2 && parts[0].isNotBlank() && parts[1].isNotBlank()) {
                    existing[parts[0]] = parts[1] to parts.getOrNull(2)?.takeIf { it.isNotBlank() }
                }
            }
            existing.putAll(entries)
            prefs[keyPosterCache] = existing.entries.joinToString("\n") { (id, urls) ->
                "$id\t${urls.first}\t${urls.second.orEmpty()}"
            }
        }
    }

    // --- LOCAL DATASTORE STEAM LINK METADATA (owner-scoped per userId) ---

    private fun steamLinkKey(userId: String) = stringPreferencesKey("linked_steam_account_v1_$userId")

    fun observeLinkedSteamAccount(userId: String): Flow<SteamLinkedAccount?> =
        appContext.arsivimDataStore.data.map { prefs ->
            decodeSteamAccount(prefs[steamLinkKey(userId)].orEmpty())
        }

    suspend fun saveLinkedSteamAccount(userId: String, account: SteamLinkedAccount) {
        appContext.arsivimDataStore.edit { prefs ->
            prefs[steamLinkKey(userId)] = encodeSteamAccount(account)
        }
    }

    suspend fun clearLinkedSteamAccount(userId: String) {
        appContext.arsivimDataStore.edit { prefs ->
            prefs.remove(steamLinkKey(userId))
        }
    }

    private fun encodeSteamAccount(account: SteamLinkedAccount): String = listOf(
        account.steamId64.replace("|", ""),
        account.personaName.replace("|", " ").replace("\n", " "),
        account.avatarUrl.replace("|", ""),
        account.profileUrl.replace("|", ""),
        account.lastSyncedAtMs.toString(),
        account.syncedGamesCount.toString()
    ).joinToString("|")

    private fun decodeSteamAccount(raw: String): SteamLinkedAccount? {
        if (raw.isBlank()) return null
        val parts = raw.split("|")
        if (parts.size < 6) return null
        val id64 = parts[0].trim()
        if (id64.isBlank()) return null
        return SteamLinkedAccount(
            steamId64 = id64,
            personaName = parts[1].ifBlank { "Steam Oyuncusu" },
            avatarUrl = parts[2],
            profileUrl = parts[3].ifBlank { "https://steamcommunity.com/profiles/$id64" },
            lastSyncedAtMs = parts[4].toLongOrNull() ?: 0L,
            syncedGamesCount = parts[5].toIntOrNull() ?: 0
        )
    }

    // --- FIRESTORE STREAMS (ESTIMATE server timestamps, strict owner-scoped paths) ---

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) null
                    else snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.GET, path, uid)
                    throw error
                }
        )
    }

    fun observeLibrary(userId: String): Flow<List<UserMediaEntry>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/library"
        emitAll(
            db.collection("users").document(uid).collection("library")
                .snapshots()
                .map { snap ->
                    snap.toObjects(UserMediaEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeTierLists(userId: String): Flow<List<TierListDoc>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/tier_lists"
        emitAll(
            db.collection("users").document(uid).collection("tier_lists")
                .snapshots()
                .map { snap ->
                    snap.toObjects(TierListDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeFriendships(userId: String): Flow<List<FriendshipDoc>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/friendships"
        emitAll(
            db.collection("users").document(uid).collection("friendships")
                .snapshots()
                .map { snap ->
                    snap.toObjects(FriendshipDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeActivities(userId: String): Flow<List<ActivityDoc>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/activities"
        emitAll(
            db.collection("users").document(uid).collection("activities")
                .snapshots()
                .map { snap ->
                    snap.toObjects(ActivityDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    private fun logStreamErrorIfActive(
        error: Throwable,
        operationType: OperationType,
        path: String,
        uid: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
    }

    // --- PROFILE MUTATIONS ---

    suspend fun ensureInitialProfile(
        userId: String,
        defaultDisplayName: String,
        defaultUsername: String
    ): Result<UserProfile> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val docRef = db.collection("users").document(uid)
            val existingSnap = docRef.get().await()
            if (existingSnap.exists()) {
                val parsed = existingSnap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: UserProfile(id = uid, userId = uid)
                return Result.success(parsed)
            }
            val safeDisplay = defaultDisplayName.trim().take(60).ifBlank { "Oyuncu" }
            val safeUsername = defaultUsername.trim().lowercase()
                .replace(Regex("[^a-z0-9_]"), "")
                .take(30)
                .ifBlank { "arsivci_${uid.take(5).lowercase()}" }
            val payload = mapOf(
                "userId" to uid,
                "displayName" to safeDisplay,
                "username" to safeUsername,
                "bio" to "Oyun, sinema ve dizi arşivim.",
                "avatarIndex" to 0L,
                "favoriteItemIds" to emptyList<String>(),
                "interests" to listOf("GAME", "MOVIE", "SERIES"),
                "onboardingCompleted" to false,
                "profileVisibility" to ProfileVisibility.PUBLIC.name,
                "themePreference" to ThemePreference.DARK.name,
                "notificationsEnabled" to true,
                "proSubscriber" to false,
                "steamConnected" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(
                UserProfile(
                    id = uid,
                    userId = uid,
                    displayName = safeDisplay,
                    username = safeUsername,
                    onboardingCompleted = false
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun completeOnboarding(
        userId: String,
        interests: List<String>,
        selectedFavoriteIds: List<String>
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val safeInterests = interests.take(8).ifEmpty { listOf("GAME", "MOVIE", "SERIES") }
            val topFour = selectedFavoriteIds.take(4)

            db.collection("users").document(uid).update(
                mapOf(
                    "interests" to safeInterests,
                    "favoriteItemIds" to topFour,
                    "onboardingCompleted" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            // Seed user's chosen favorites into library so profile immediately feels alive
            selectedFavoriteIds.take(6).forEachIndexed { idx, mediaId ->
                val item = CatalogData.findById(mediaId) ?: return@forEachIndexed
                val defaultMins = when (item.type) {
                    MediaType.GAME -> (item.defaultRuntimeMinutes * 0.7).toLong().coerceAtLeast(180L)
                    MediaType.MOVIE -> item.defaultRuntimeMinutes.toLong()
                    MediaType.SERIES -> (item.defaultRuntimeMinutes * item.totalEpisodes).toLong()
                }
                upsertLibraryEntry(
                    userId = uid,
                    item = item,
                    status = if (idx < 4) TrackingStatus.COMPLETED else TrackingStatus.IN_PROGRESS,
                    rating = (9.5 - (idx * 0.2)).coerceIn(7.5, 10.0),
                    minutesSpent = defaultMins,
                    currentSeason = item.totalSeasons.toLong(),
                    currentEpisode = item.totalEpisodes.toLong(),
                    review = if (idx == 0) "Favori başyapıtlarımdan biri." else ""
                )
            }

            // Seed starter Tier List with favorites
            val sIds = selectedFavoriteIds.take(2)
            val aIds = selectedFavoriteIds.drop(2).take(2)
            val bIds = selectedFavoriteIds.drop(4).take(1)
            val initialRows = listOf(
                TierRow("S", "S", "#FF4D5E", sIds),
                TierRow("A", "A", "#FF914D", aIds),
                TierRow("B", "B", "#FACC15", bIds),
                TierRow("C", "C", "#22C55E", emptyList()),
                TierRow("D", "D", "#3B82F6", emptyList())
            )
            saveTierList(
                userId = uid,
                tierListId = "starter_all_time",
                title = "Tüm Zamanların En İyileri",
                category = "ALL",
                rows = initialRows
            )

            // Seed realistic Turkish friends & activity stream for social demo experience
            CatalogData.starterFriendSeeds.forEach { seed ->
                seedFriendshipIfAbsent(uid, seed)
            }
            CatalogData.starterActivitySeeds.forEach { act ->
                seedActivityIfAbsent(uid, act)
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfileDetails(
        userId: String,
        displayName: String,
        username: String,
        bio: String,
        avatarIndex: Long,
        favoriteItemIds: List<String>
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val cleanName = displayName.trim().take(60).ifBlank { "Oyuncu" }
            val cleanUser = username.trim().lowercase().replace(Regex("[^a-z0-9_]"), "").take(30).ifBlank { "arsivci" }
            db.collection("users").document(uid).update(
                mapOf(
                    "displayName" to cleanName,
                    "username" to cleanUser,
                    "bio" to bio.trim().take(240),
                    "avatarIndex" to avatarIndex.coerceIn(0L, 20L),
                    "favoriteItemIds" to favoriteItemIds.distinct().take(4),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateSettings(
        userId: String,
        themePreference: ThemePreference,
        profileVisibility: ProfileVisibility,
        notificationsEnabled: Boolean,
        proSubscriber: Boolean,
        steamConnected: Boolean
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            saveLocalTheme(themePreference)
            val uid = requireUserId(userId)
            db.collection("users").document(uid).update(
                mapOf(
                    "themePreference" to themePreference.name,
                    "profileVisibility" to profileVisibility.name,
                    "notificationsEnabled" to notificationsEnabled,
                    "proSubscriber" to proSubscriber,
                    "steamConnected" to steamConnected,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun setSteamConnectedFlag(userId: String, connected: Boolean): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            db.collection("users").document(uid).update(
                mapOf(
                    "steamConnected" to connected,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- LIBRARY ENTRY MUTATIONS ---

    suspend fun upsertLibraryEntry(
        userId: String,
        item: MediaItem,
        status: TrackingStatus,
        rating: Double,
        minutesSpent: Long,
        currentSeason: Long,
        currentEpisode: Long,
        review: String
    ): Result<Unit> {
        val docId = sanitizeDocId(item.id)
        val path = "users/$userId/library/$docId"
        return try {
            val uid = requireUserId(userId)
            val docRef = db.collection("users").document(uid).collection("library").document(docId)
            val existing = docRef.get().await()
            val safeRating = rating.coerceIn(0.0, 10.0)
            val safeMinutes = minutesSpent.coerceIn(0L, 3_000_000L)
            val safeReview = review.trim().take(600)
            val safeGenres = item.genres.take(6)

            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "mediaTitle" to item.title.take(160),
                        "mediaType" to item.type.name,
                        "status" to status.name,
                        "rating" to safeRating,
                        "minutesSpent" to safeMinutes,
                        "currentSeason" to currentSeason.coerceIn(0L, 200L),
                        "currentEpisode" to currentEpisode.coerceIn(0L, 5000L),
                        "review" to safeReview,
                        "posterKey" to item.posterKey.take(256),
                        "year" to item.year.toLong().coerceIn(1900L, 2100L),
                        "genres" to safeGenres,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "mediaId" to item.id.take(128),
                        "mediaTitle" to item.title.take(160),
                        "mediaType" to item.type.name,
                        "status" to status.name,
                        "rating" to safeRating,
                        "minutesSpent" to safeMinutes,
                        "currentSeason" to currentSeason.coerceIn(0L, 200L),
                        "currentEpisode" to currentEpisode.coerceIn(0L, 5000L),
                        "review" to safeReview,
                        "posterKey" to item.posterKey.take(256),
                        "year" to item.year.toLong().coerceIn(1900L, 2100L),
                        "genres" to safeGenres,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun batchImportSteamGames(
        userId: String,
        games: List<SteamOwnedGame>,
        existingLibrary: Map<String, UserMediaEntry>,
        catalogById: Map<String, MediaItem>,
        onProgress: (done: Int, total: Int) -> Unit = { _, _ -> }
    ): Result<Int> {
        if (games.isEmpty()) return Result.success(0)
        val path = "users/$userId/library"
        return try {
            val uid = requireUserId(userId)
            val total = games.size
            var processed = 0

            // Chunk into batches of 40 writes so Firestore WriteBatch stays fast and reliable
            games.chunked(40).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { steamGame ->
                    val catalogMatch = steamGame.matchedCatalogId?.let { catalogById[it] }
                    val item = steamGame.toMediaItem(catalogMatch)
                    val docId = sanitizeDocId(item.id)
                    val docRef = db.collection("users").document(uid).collection("library").document(docId)
                    val existing = existingLibrary[item.id] ?: existingLibrary[docId]

                    val safeTitle = item.title.trim().take(160).ifBlank { "Steam #${steamGame.appId}" }
                    val safeYear = item.year.toLong().coerceIn(1900L, 2100L)
                    val safeGenres = item.genres.take(6)
                    val safePosterKey = item.posterKey.take(256)

                    if (existing != null) {
                        val mergedMinutes = maxOf(existing.minutesSpent, steamGame.playtimeMinutes)
                            .coerceIn(0L, 3_000_000L)
                        // Always apply the status explicitly confirmed/selected by the user in Steam sync preview
                        val mergedStatus = steamGame.suggestedStatus
                        batch.update(
                            docRef,
                            mapOf(
                                "mediaTitle" to safeTitle,
                                "mediaType" to MediaType.GAME.name,
                                "status" to mergedStatus.name,
                                "rating" to existing.rating.coerceIn(0.0, 10.0),
                                "minutesSpent" to mergedMinutes,
                                "currentSeason" to existing.currentSeason.coerceIn(0L, 200L),
                                "currentEpisode" to existing.currentEpisode.coerceIn(0L, 5000L),
                                "review" to existing.review.trim().take(600),
                                "posterKey" to safePosterKey,
                                "year" to safeYear,
                                "genres" to safeGenres,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    } else {
                        batch.set(
                            docRef,
                            mapOf(
                                "userId" to uid,
                                "mediaId" to item.id.take(128),
                                "mediaTitle" to safeTitle,
                                "mediaType" to MediaType.GAME.name,
                                "status" to steamGame.suggestedStatus.name,
                                "rating" to 0.0,
                                "minutesSpent" to steamGame.playtimeMinutes.coerceIn(0L, 3_000_000L),
                                "currentSeason" to 1L,
                                "currentEpisode" to 0L,
                                "review" to "",
                                "posterKey" to safePosterKey,
                                "year" to safeYear,
                                "genres" to safeGenres,
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                }
                batch.commit().await()
                processed += chunk.size
                onProgress(processed, total)
            }
            Result.success(processed)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteLibraryEntry(userId: String, mediaId: String): Result<Unit> {
        val docId = sanitizeDocId(mediaId)
        val path = "users/$userId/library/$docId"
        return try {
            val uid = requireUserId(userId)
            db.collection("users").document(uid).collection("library").document(docId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- TIER LIST MUTATIONS ---

    suspend fun saveTierList(
        userId: String,
        tierListId: String,
        title: String,
        category: String,
        rows: List<TierRow>
    ): Result<String> {
        val docId = sanitizeDocId(tierListId)
        val path = "users/$userId/tier_lists/$docId"
        return try {
            val uid = requireUserId(userId)
            val docRef = db.collection("users").document(uid).collection("tier_lists").document(docId)
            val existing = docRef.get().await()
            val safeTitle = title.trim().take(100).ifBlank { "Yeni Tier List" }
            val safeCategory = if (category in listOf("ALL", "GAME", "MOVIE", "SERIES")) category else "ALL"
            val safeRows = rows.take(10).ifEmpty { defaultTierRows() }.toFirestoreMaps()

            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "title" to safeTitle,
                        "category" to safeCategory,
                        "rows" to safeRows,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "title" to safeTitle,
                        "category" to safeCategory,
                        "rows" to safeRows,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteTierList(userId: String, tierListId: String): Result<Unit> {
        val docId = sanitizeDocId(tierListId)
        val path = "users/$userId/tier_lists/$docId"
        return try {
            val uid = requireUserId(userId)
            db.collection("users").document(uid).collection("tier_lists").document(docId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- FRIENDSHIPS & ACTIVITIES ---

    private suspend fun seedFriendshipIfAbsent(uid: String, seed: FriendshipDoc) {
        val docId = sanitizeDocId(seed.id.ifBlank { "friend_${seed.friendUsername}" })
        val docRef = db.collection("users").document(uid).collection("friendships").document(docId)
        if (!docRef.get().await().exists()) {
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "friendUsername" to seed.friendUsername.take(40),
                    "friendDisplayName" to seed.friendDisplayName.take(60),
                    "friendAvatarIndex" to seed.friendAvatarIndex.coerceIn(0L, 20L),
                    "friendBio" to seed.friendBio.take(200),
                    "status" to seed.status,
                    "compatibilityScore" to seed.compatibilityScore.coerceIn(0L, 100L),
                    "sharedMediaIds" to seed.sharedMediaIds.take(20),
                    "recentActivityText" to seed.recentActivityText.take(200),
                    "totalHours" to seed.totalHours.coerceIn(0L, 100000L),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    private suspend fun seedActivityIfAbsent(uid: String, seed: ActivityDoc) {
        val docId = sanitizeDocId(seed.id.ifBlank { "act_${System.currentTimeMillis()}" })
        val docRef = db.collection("users").document(uid).collection("activities").document(docId)
        if (!docRef.get().await().exists()) {
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "actorName" to seed.actorName.take(60),
                    "actorAvatarIndex" to seed.actorAvatarIndex.coerceIn(0L, 20L),
                    "mediaId" to seed.mediaId.take(128),
                    "mediaTitle" to seed.mediaTitle.take(160),
                    "mediaType" to seed.mediaType,
                    "actionType" to seed.actionType,
                    "rating" to seed.rating.coerceIn(0.0, 10.0),
                    "comment" to seed.comment.take(300),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun addFriendByUsername(userId: String, rawUsername: String): Result<Unit> {
        val clean = rawUsername.trim().removePrefix("@").lowercase().replace(Regex("[^a-z0-9_]"), "").take(32)
        if (clean.length < 2) {
            return Result.failure(IllegalArgumentException("Geçerli bir kullanıcı adı gir (en az 2 karakter)."))
        }
        val docId = sanitizeDocId("friend_$clean")
        val path = "users/$userId/friendships/$docId"
        return try {
            val uid = requireUserId(userId)
            val display = clean.replaceFirstChar { it.uppercase() }
            val score = (72 + (clean.hashCode().and(0xFF) % 25)).toLong()
            val shared = listOf("elden_ring", "interstellar", "breaking_bad").take(2 + (clean.length % 2))
            db.collection("users").document(uid).collection("friendships").document(docId).set(
                mapOf(
                    "userId" to uid,
                    "friendUsername" to clean,
                    "friendDisplayName" to display,
                    "friendAvatarIndex" to ((clean.length % 6).toLong()),
                    "friendBio" to "Arşivim üzerinden eklendi • Oyun & Sinema",
                    "status" to FriendshipStatus.ACCEPTED.name,
                    "compatibilityScore" to score,
                    "sharedMediaIds" to shared,
                    "recentActivityText" to "Arşivim'e yeni katıldı",
                    "totalHours" to (140L + (clean.length * 35L)),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun acceptFriendRequest(userId: String, friendId: String): Result<Unit> {
        val docId = sanitizeDocId(friendId)
        val path = "users/$userId/friendships/$docId"
        return try {
            val uid = requireUserId(userId)
            db.collection("users").document(uid).collection("friendships").document(docId).update(
                mapOf(
                    "status" to FriendshipStatus.ACCEPTED.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun removeFriendship(userId: String, friendId: String): Result<Unit> {
        val docId = sanitizeDocId(friendId)
        val path = "users/$userId/friendships/$docId"
        return try {
            val uid = requireUserId(userId)
            db.collection("users").document(uid).collection("friendships").document(docId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun logActivity(
        userId: String,
        actorName: String,
        actorAvatarIndex: Long,
        item: MediaItem,
        actionType: ActivityActionType,
        rating: Double = 0.0,
        comment: String = ""
    ): Result<Unit> {
        val docId = "act_${System.currentTimeMillis()}"
        val path = "users/$userId/activities/$docId"
        return try {
            val uid = requireUserId(userId)
            db.collection("users").document(uid).collection("activities").document(docId).set(
                mapOf(
                    "userId" to uid,
                    "actorName" to actorName.trim().take(60).ifBlank { "Sen" },
                    "actorAvatarIndex" to actorAvatarIndex.coerceIn(0L, 20L),
                    "mediaId" to item.id.take(128),
                    "mediaTitle" to item.title.take(160),
                    "mediaType" to item.type.name,
                    "actionType" to actionType.name,
                    "rating" to rating.coerceIn(0.0, 10.0),
                    "comment" to comment.trim().take(300),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    private fun sanitizeDocId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120).ifBlank { "doc_${System.currentTimeMillis()}" }
}

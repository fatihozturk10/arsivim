package com.example.data

import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.StatusCompleted
import com.example.ui.theme.StatusDropped
import com.example.ui.theme.StatusInProgress
import com.example.ui.theme.StatusWishlist
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class MediaType(val labelTr: String, val pluralTr: String) {
    GAME("Oyun", "Oyunlar"),
    MOVIE("Film", "Filmler"),
    SERIES("Dizi", "Diziler");

    companion object {
        fun fromRaw(raw: String?): MediaType =
            entries.firstOrNull { it.name == raw } ?: GAME
    }
}

enum class TrackingStatus(
    val labelGameTr: String,
    val labelWatchTr: String,
    val shortTr: String,
    val color: Color
) {
    COMPLETED("Bitirdim", "İzledim", "Tamamlandı", StatusCompleted),
    IN_PROGRESS("Oynuyorum", "İzliyorum", "Devam Ediyor", StatusInProgress),
    WISHLIST("İstek Listesi", "İzleyeceğim", "İstek Listesi", StatusWishlist),
    DROPPED("Bıraktım", "Bıraktım", "Bıraktım", StatusDropped);

    fun labelFor(type: MediaType): String =
        if (type == MediaType.GAME) labelGameTr else labelWatchTr

    companion object {
        fun fromRaw(raw: String?): TrackingStatus =
            entries.firstOrNull { it.name == raw } ?: WISHLIST
    }
}

enum class ThemePreference(val labelTr: String) {
    DARK("Koyu"),
    LIGHT("Açık"),
    SYSTEM("Sistem");

    companion object {
        fun fromRaw(raw: String?): ThemePreference =
            entries.firstOrNull { it.name == raw } ?: DARK
    }
}

enum class ProfileVisibility(val labelTr: String) {
    PUBLIC("Herkese Açık"),
    FRIENDS("Sadece Arkadaşlar");

    companion object {
        fun fromRaw(raw: String?): ProfileVisibility =
            entries.firstOrNull { it.name == raw } ?: PUBLIC
    }
}

enum class ActivityActionType(val verbTr: String) {
    RATED("puanladı"),
    COMPLETED("tamamladı"),
    STARTED("başladı"),
    TIER_CREATED("tier list oluşturdu"),
    WISHLISTED("istek listesine ekledi");

    companion object {
        fun fromRaw(raw: String?): ActivityActionType =
            entries.firstOrNull { it.name == raw } ?: RATED
    }
}

enum class FriendshipStatus(val labelTr: String) {
    ACCEPTED("Arkadaş"),
    PENDING_INCOMING("Gelen İstek"),
    PENDING_OUTGOING("Gönderildi");

    companion object {
        fun fromRaw(raw: String?): FriendshipStatus =
            entries.firstOrNull { it.name == raw } ?: ACCEPTED
    }
}

data class FriendRatingPreview(
    val name: String,
    val avatarIndex: Int,
    val rating: Double,
    val shortNote: String
)

data class MediaItem(
    val id: String,
    val title: String,
    val originalTitle: String = title,
    val type: MediaType,
    val year: Int,
    val genres: List<String>,
    val communityRating: Double,
    val ratingCountLabel: String,
    val creatorOrStudio: String,
    val synopsisTr: String,
    val defaultRuntimeMinutes: Int, // For movies: film duration; for series: avg episode duration; for games: avg HLTB hours * 60
    val totalSeasons: Int = 1,
    val totalEpisodes: Int = 1,
    val posterKey: String,
    val posterUrl: String? = null,
    val fallbackPosterUrl: String? = null,
    @DrawableRes val posterDrawableRes: Int? = null,
    val accentHex: String = "#7C5CFF",
    val secondaryHex: String = "#1B1B28",
    val taglineTr: String = "",
    val featuredHero: Boolean = false,
    val trendingRank: Int = 99,
    val friendRatings: List<FriendRatingPreview> = emptyList(),
    val similarIds: List<String> = emptyList()
)

// --- FIRESTORE DATA CLASSES (Zero is-prefixed booleans, @Keep, @IgnoreExtraProperties, @DocumentId) ---

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Oyuncu",
    val username: String = "arsivci",
    val bio: String = "Oyun, sinema ve dizi arşivim.",
    val avatarIndex: Long = 0L,
    val favoriteItemIds: List<String> = emptyList(),
    val interests: List<String> = listOf("GAME", "MOVIE", "SERIES"),
    val onboardingCompleted: Boolean = false,
    val profileVisibility: String = ProfileVisibility.PUBLIC.name,
    val themePreference: String = ThemePreference.DARK.name,
    val notificationsEnabled: Boolean = true,
    val proSubscriber: Boolean = false,
    val steamConnected: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserMediaEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val mediaId: String = "",
    val mediaTitle: String = "",
    val mediaType: String = MediaType.GAME.name,
    val status: String = TrackingStatus.WISHLIST.name,
    val rating: Double = 0.0,
    val minutesSpent: Long = 0L,
    val currentSeason: Long = 1L,
    val currentEpisode: Long = 0L,
    val review: String = "",
    val posterKey: String = "",
    val year: Long = 2024L,
    val genres: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedType: MediaType get() = MediaType.fromRaw(mediaType)
    val parsedStatus: TrackingStatus get() = TrackingStatus.fromRaw(status)
    val hoursFormatted: String
        get() {
            val hrs = minutesSpent / 60
            val mins = minutesSpent % 60
            return when {
                hrs > 0 && mins > 0 -> "${hrs} sa ${mins} dk"
                hrs > 0 -> "$hrs sa"
                else -> "$mins dk"
            }
        }
}

data class TierRow(
    val id: String,
    val label: String,
    val colorHex: String,
    val itemIds: List<String> = emptyList()
)

@Keep
@IgnoreExtraProperties
data class TierListDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "Favori Sıralamam",
    val category: String = "ALL",
    val rows: List<Map<String, Any>> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun parsedRows(): List<TierRow> {
        if (rows.isEmpty()) return defaultTierRows()
        return rows.mapIndexed { index, map ->
            val id = (map["id"] as? String).orEmpty().ifBlank { "row_$index" }
            val label = (map["label"] as? String).orEmpty().ifBlank { "T" }
            val colorHex = (map["colorHex"] as? String).orEmpty().ifBlank { "#7C5CFF" }
            val rawItems = map["itemIds"] as? List<*>
            val itemIds = rawItems?.mapNotNull { it as? String } ?: emptyList()
            TierRow(id = id, label = label, colorHex = colorHex, itemIds = itemIds)
        }
    }
}

fun defaultTierRows(): List<TierRow> = listOf(
    TierRow("S", "S", "#FF4D5E", emptyList()),
    TierRow("A", "A", "#FF914D", emptyList()),
    TierRow("B", "B", "#FACC15", emptyList()),
    TierRow("C", "C", "#22C55E", emptyList()),
    TierRow("D", "D", "#3B82F6", emptyList())
)

fun List<TierRow>.toFirestoreMaps(): List<Map<String, Any>> = map { row ->
    mapOf(
        "id" to row.id,
        "label" to row.label.take(12),
        "colorHex" to row.colorHex,
        "itemIds" to row.itemIds.take(24)
    )
}

@Keep
@IgnoreExtraProperties
data class FriendshipDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val friendUsername: String = "",
    val friendDisplayName: String = "",
    val friendAvatarIndex: Long = 0L,
    val friendBio: String = "",
    val status: String = FriendshipStatus.ACCEPTED.name,
    val compatibilityScore: Long = 80L,
    val sharedMediaIds: List<String> = emptyList(),
    val recentActivityText: String = "",
    val totalHours: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedStatus: FriendshipStatus get() = FriendshipStatus.fromRaw(status)
}

@Keep
@IgnoreExtraProperties
data class ActivityDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val actorName: String = "",
    val actorAvatarIndex: Long = 0L,
    val mediaId: String = "",
    val mediaTitle: String = "",
    val mediaType: String = MediaType.GAME.name,
    val actionType: String = ActivityActionType.RATED.name,
    val rating: Double = 0.0,
    val comment: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    val parsedType: MediaType get() = MediaType.fromRaw(mediaType)
    val parsedAction: ActivityActionType get() = ActivityActionType.fromRaw(actionType)
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

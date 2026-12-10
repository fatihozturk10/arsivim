package com.example.data

import com.example.ui.i18n.AppLanguage
import kotlin.math.abs
import kotlin.math.roundToInt

enum class MatchArchetype {
    TASTE_TWIN,         // 88–100%
    SAME_WAVELENGTH,    // 76–87%
    COMPLEMENTARY_DUO,  // 62–75%
    OPPOSITE_POLES      // 0–61%
}

data class CategoryAlignment(
    val type: MediaType,
    val percent: Int,
    val sharedCount: Int
)

data class SharedGenrePulse(
    val genre: String,
    val strength: Float // 0f..1f
)

data class FriendCompatibilityReport(
    val friend: FriendshipDoc,
    val overallScore: Int,
    val archetype: MatchArchetype,
    val categoryAlignments: List<CategoryAlignment>,
    val sharedGenres: List<SharedGenrePulse>,
    val sharedItems: List<MediaItem>,
    val friendPicksForYou: List<MediaItem>,
    val tonightTogetherPick: MediaItem?,
    val myTotalHours: Int,
    val friendTotalHours: Int
)

object FriendTasteCompatibilityEngine {

    fun buildReport(
        friend: FriendshipDoc,
        myLibrary: List<UserMediaEntry>,
        catalog: List<MediaItem>
    ): FriendCompatibilityReport {
        val catalogById = catalog.associateBy { it.id }
        val myByMediaId = myLibrary.associateBy { it.mediaId }

        val sharedItems = friend.sharedMediaIds
            .distinct()
            .mapNotNull { id -> catalogById[id] ?: myByMediaId[id]?.toMediaItem() }

        // Compute real library-boosted overall compatibility score
        val myCompletedIds = myLibrary
            .filter { it.parsedStatus == TrackingStatus.COMPLETED || it.parsedStatus == TrackingStatus.IN_PROGRESS }
            .map { it.mediaId }
            .toSet()

        val exactOverlapCount = sharedItems.count { it.id in myCompletedIds }
        val baseScore = friend.compatibilityScore.toInt().coerceIn(35, 99)

        // Blend friend's stored compatibility with live overlap & shared high ratings
        val myRatingsOnShared = sharedItems.mapNotNull { item ->
            myByMediaId[item.id]?.rating?.takeIf { it > 0.0 }
        }
        val ratingBonus = if (myRatingsOnShared.isNotEmpty()) {
            val avg = myRatingsOnShared.average()
            ((avg - 7.0) * 2.0).roundToInt().coerceIn(-5, 6)
        } else 0

        val overlapBonus = (exactOverlapCount * 2).coerceAtMost(8)
        val overallScore = (baseScore + ratingBonus + overlapBonus).coerceIn(38, 99)

        val archetype = when {
            overallScore >= 88 -> MatchArchetype.TASTE_TWIN
            overallScore >= 76 -> MatchArchetype.SAME_WAVELENGTH
            overallScore >= 62 -> MatchArchetype.COMPLEMENTARY_DUO
            else -> MatchArchetype.OPPOSITE_POLES
        }

        // Per-category alignment (Games / Movies / Series)
        val seedHash = abs((friend.friendUsername + friend.id).hashCode())
        val myTypeCounts = myLibrary.groupingBy { it.parsedType }.eachCount()
        val sharedByType = sharedItems.groupBy { it.type }

        val categoryAlignments = listOf(MediaType.GAME, MediaType.MOVIE, MediaType.SERIES).mapIndexed { idx, type ->
            val sharedInType = sharedByType[type].orEmpty().size
            val myCount = myTypeCounts[type] ?: 0
            val deterministicOffset = ((seedHash shr (idx * 4)) % 17) - 8 // -8..+8
            val presenceBoost = (sharedInType * 4).coerceAtMost(12) + if (myCount > 0) 3 else -4
            val catPercent = (overallScore + deterministicOffset + presenceBoost).coerceIn(32, 99)
            CategoryAlignment(
                type = type,
                percent = catPercent,
                sharedCount = sharedInType
            )
        }

        // Top Shared Genre DNA
        val genreWeights = linkedMapOf<String, Double>()
        sharedItems.forEach { item ->
            item.genres.forEach { g ->
                genreWeights[g] = (genreWeights[g] ?: 0.0) + 3.0
            }
        }
        myLibrary.forEach { entry ->
            val boost = if (entry.rating >= 8.0) 1.5 else 0.7
            val genres = entry.genres.ifEmpty { catalogById[entry.mediaId]?.genres.orEmpty() }
            genres.forEach { g ->
                genreWeights[g] = (genreWeights[g] ?: 0.0) + boost
            }
        }
        val topGenres = genreWeights.entries
            .sortedByDescending { it.value }
            .take(5)
        val maxWeight = topGenres.firstOrNull()?.value?.coerceAtLeast(1.0) ?: 1.0
        val sharedGenres = topGenres.map { (genre, weight) ->
            SharedGenrePulse(
                genre = genre,
                strength = (weight / maxWeight).toFloat().coerceIn(0.35f, 1f)
            )
        }

        // Friend's picks you haven't completed yet (from shared list + matching genres in catalog)
        val topGenreSet = sharedGenres.map { it.genre }.toSet()
        val unplayedFromShared = sharedItems.filter { item ->
            val entry = myByMediaId[item.id]
            entry == null || entry.parsedStatus == TrackingStatus.WISHLIST
        }
        val genreMatchedFromCatalog = catalog
            .asSequence()
            .filter { item ->
                val entry = myByMediaId[item.id]
                (entry == null || entry.parsedStatus == TrackingStatus.WISHLIST) &&
                    item.id !in unplayedFromShared.map { it.id }
            }
            .sortedByDescending { item ->
                val genreOverlap = item.genres.count { it in topGenreSet }
                genreOverlap * 10.0 + item.communityRating
            }
            .take(6)
            .toList()

        val friendPicksForYou = (unplayedFromShared + genreMatchedFromCatalog)
            .distinctBy { it.id }
            .take(8)

        val tonightTogetherPick = friendPicksForYou.firstOrNull() ?: sharedItems.firstOrNull()

        val myTotalHours = (myLibrary.sumOf { it.minutesSpent } / 60L).toInt()
        val friendTotalHours = friend.totalHours.toInt().coerceAtLeast(0)

        return FriendCompatibilityReport(
            friend = friend,
            overallScore = overallScore,
            archetype = archetype,
            categoryAlignments = categoryAlignments,
            sharedGenres = sharedGenres,
            sharedItems = sharedItems,
            friendPicksForYou = friendPicksForYou,
            tonightTogetherPick = tonightTogetherPick,
            myTotalHours = myTotalHours,
            friendTotalHours = friendTotalHours
        )
    }

    fun archetypeTitle(archetype: MatchArchetype, lang: AppLanguage): String = when (archetype) {
        MatchArchetype.TASTE_TWIN -> when (lang) {
            AppLanguage.TR -> "Zevk İkizi"
            AppLanguage.EN -> "Taste Twins"
            AppLanguage.DE -> "Geschmacks-Zwillinge"
        }
        MatchArchetype.SAME_WAVELENGTH -> when (lang) {
            AppLanguage.TR -> "Aynı Frekansta"
            AppLanguage.EN -> "Same Wavelength"
            AppLanguage.DE -> "Gleiche Wellenlänge"
        }
        MatchArchetype.COMPLEMENTARY_DUO -> when (lang) {
            AppLanguage.TR -> "Tamamlayıcı İkili"
            AppLanguage.EN -> "Complementary Duo"
            AppLanguage.DE -> "Perfekte Ergänzung"
        }
        MatchArchetype.OPPOSITE_POLES -> when (lang) {
            AppLanguage.TR -> "Farklı Dünyalar"
            AppLanguage.EN -> "Opposite Poles"
            AppLanguage.DE -> "Gegensätze"
        }
    }

    fun archetypeSummary(archetype: MatchArchetype, sharedCount: Int, lang: AppLanguage): String = when (archetype) {
        MatchArchetype.TASTE_TWIN -> when (lang) {
            AppLanguage.TR -> "Neredeyse aynı başyapıtlara hayransınız. $sharedCount ortak içerikte güçlü bir sinerjiniz var."
            AppLanguage.EN -> "You gravitate toward the same masterpieces with strong synergy across $sharedCount shared titles."
            AppLanguage.DE -> "Ihr liebt dieselben Meisterwerke mit starker Synergie bei $sharedCount gemeinsamen Titeln."
        }
        MatchArchetype.SAME_WAVELENGTH -> when (lang) {
            AppLanguage.TR -> "Benzer atmosfer ve hikâyelerden keyif alıyorsunuz. Birbirinize harika öneriler verebilirsiniz."
            AppLanguage.EN -> "You love similar atmospheres and storytelling — great source of recommendations for each other."
            AppLanguage.DE -> "Ihr mögt ähnliche Atmosphäre & Stories — perfekte Empfehlungsquelle füreinander."
        }
        MatchArchetype.COMPLEMENTARY_DUO -> when (lang) {
            AppLanguage.TR -> "Ortak klasiklerde buluşup farklı türlerle birbirinizin ufkunu açıyorsunuz."
            AppLanguage.EN -> "You meet on core favorites while expanding each other's horizons across fresh genres."
            AppLanguage.DE -> "Ihr trefft euch bei Klassikern und erweitert gegenseitig euren Horizont."
        }
        MatchArchetype.OPPOSITE_POLES -> when (lang) {
            AppLanguage.TR -> "Zevkleriniz bambaşka rotalarda — konfor alanından çıkmak için en iyi arkadaş!"
            AppLanguage.EN -> "Wildly different tastes — the best friend to pull you out of your comfort zone!"
            AppLanguage.DE -> "Völlig verschiedene Geschmäcker — perfekt, um Neues abseits deiner Komfortzone zu entdecken!"
        }
    }
}

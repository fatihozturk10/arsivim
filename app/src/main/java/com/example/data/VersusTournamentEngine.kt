package com.example.data

import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Source pool options for the 1v1 Versus Tournament Mode.
 */
enum class TournamentPoolSource {
    MY_LIBRARY,
    COMPLETED_ONLY,
    FULL_CATALOG
}

/**
 * Snapshot of a single contender's tournament performance.
 */
data class TournamentContender(
    val item: MediaItem,
    val userEntry: UserMediaEntry? = null,
    val seedRank: Int = 0,
    val wins: Int = 0,
    val losses: Int = 0,
    val eliminatedInRound: Int = Int.MAX_VALUE, // Int.MAX_VALUE means still alive or champion
    val defeatedById: String? = null,
    val eloScore: Double = 1000.0
)

/**
 * A single 1v1 matchup inside the active round.
 */
data class VersusMatchup(
    val roundNumber: Int,
    val roundSize: Int, // Effective bracket size for this round (e.g., 16, 8, 4, 2)
    val matchIndexInRound: Int,
    val totalMatchesInRound: Int,
    val left: MediaItem,
    val right: MediaItem
)

/**
 * Final ranked item produced once the tournament finishes.
 */
data class TournamentRankedEntry(
    val rank: Int,
    val tierLabel: String, // "S", "A", "B", "C", "D"
    val contender: TournamentContender,
    val eliminatedRoundSize: Int? // null for Champion
)

/**
 * Complete result bundle ready to preview and persist as a real TierList.
 */
data class TournamentResult(
    val champion: TournamentRankedEntry,
    val rankedEntries: List<TournamentRankedEntry>,
    val tierRows: List<TierRow>,
    val totalMatchesPlayed: Int
)

/**
 * Immutable tournament state so every pick can be undone cleanly in O(1).
 */
data class TournamentState(
    val contenders: Map<String, TournamentContender>,
    val activeRoundNumber: Int,
    val activeRoundBracketSize: Int,
    val pendingPairs: List<Pair<String, String>>,
    val currentPairIndex: Int,
    val nextRoundQueue: List<String>,
    val matchesPlayed: Int,
    val totalExpectedMatches: Int,
    val championId: String? = null
) {
    val isFinished: Boolean get() = championId != null

    val currentMatchup: VersusMatchup?
        get() {
            if (isFinished || currentPairIndex !in pendingPairs.indices) return null
            val (leftId, rightId) = pendingPairs[currentPairIndex]
            val left = contenders[leftId]?.item ?: return null
            val right = contenders[rightId]?.item ?: return null
            return VersusMatchup(
                roundNumber = activeRoundNumber,
                roundSize = activeRoundBracketSize,
                matchIndexInRound = currentPairIndex + 1,
                totalMatchesInRound = pendingPairs.size,
                left = left,
                right = right
            )
        }

    val progressFraction: Float
        get() = if (totalExpectedMatches <= 0) 1f
        else (matchesPlayed.toFloat() / totalExpectedMatches.toFloat()).coerceIn(0f, 1f)
}

/**
 * Pure-Kotlin 1v1 Versus Tournament engine.
 *
 * Handles ANY contender count >= 2 (powers of two and non-powers of two via fair top-seed byes),
 * updates Elo ratings + elimination depth + opponent-strength (Champion-path tiebreaker),
 * and produces a complete #1..#N ranking plus balanced S/A/B/C/D [TierRow]s.
 */
object VersusTournamentEngine {

    /**
     * Resolves eligible contenders from user's library + catalog according to [source] and [category].
     * Ensures Steam / remote library entries not present in static catalog are also included via `toMediaItem()`.
     */
    fun resolveEligiblePool(
        catalog: List<MediaItem>,
        library: List<UserMediaEntry>,
        source: TournamentPoolSource,
        category: MediaType?
    ): List<Pair<MediaItem, UserMediaEntry?>> {
        val catalogById = catalog.associateBy { it.id }
        val libraryById = library.associateBy { it.mediaId }

        val rawList: List<Pair<MediaItem, UserMediaEntry?>> = when (source) {
            TournamentPoolSource.MY_LIBRARY -> {
                library.map { entry ->
                    val item = catalogById[entry.mediaId] ?: entry.toMediaItem()
                    item to entry
                }
            }
            TournamentPoolSource.COMPLETED_ONLY -> {
                library
                    .filter { it.parsedStatus == TrackingStatus.COMPLETED }
                    .map { entry ->
                        val item = catalogById[entry.mediaId] ?: entry.toMediaItem()
                        item to entry
                    }
            }
            TournamentPoolSource.FULL_CATALOG -> {
                val combined = linkedMapOf<String, Pair<MediaItem, UserMediaEntry?>>()
                // Put user's archived titles first so personal favorites appear naturally
                library.forEach { entry ->
                    val item = catalogById[entry.mediaId] ?: entry.toMediaItem()
                    combined[item.id] = item to entry
                }
                catalog.forEach { item ->
                    if (item.id !in combined) {
                        combined[item.id] = item to libraryById[item.id]
                    }
                }
                combined.values.toList()
            }
        }

        return rawList
            .distinctBy { it.first.id }
            .filter { (item, _) -> category == null || item.type == category }
            .sortedWith(
                compareByDescending<Pair<MediaItem, UserMediaEntry?>> { (_, entry) ->
                    when (entry?.parsedStatus) {
                        TrackingStatus.COMPLETED -> 3
                        TrackingStatus.IN_PROGRESS -> 2
                        TrackingStatus.WISHLIST -> 1
                        TrackingStatus.DROPPED -> 0
                        null -> -1
                    }
                }
                    .thenByDescending { (_, entry) -> entry?.rating ?: 0.0 }
                    .thenByDescending { (_, entry) -> entry?.minutesSpent ?: 0L }
                    .thenByDescending { (item, _) -> item.communityRating }
            )
    }

    /**
     * Builds selectable bracket sizes for any pool size (including 200+ full-collection marathons),
     * always including the full [availableCount] option whenever [availableCount] >= 2.
     */
    fun buildSizeOptions(availableCount: Int): List<Int> {
        if (availableCount < 2) return emptyList()
        val standard = listOf(4, 8, 16, 32, 64, 128, 256, 512).filter { it < availableCount }
        return (standard + availableCount).distinct().sorted()
    }

    /**
     * Starts a new tournament with up to [targetSize] contenders selected from [pool].
     * Uses gentle randomized seeding so replays produce fresh matchups while keeping strong titles spread apart.
     */
    fun createTournament(
        pool: List<Pair<MediaItem, UserMediaEntry?>>,
        targetSize: Int,
        random: Random = Random.Default
    ): TournamentState? {
        val clampedSize = targetSize.coerceAtLeast(2).coerceAtMost(pool.size)
        if (clampedSize < 2) return null

        // Take a slightly wider slice of top candidates and shuffle so replaying feels varied
        val candidatePool = if (pool.size > clampedSize) {
            val topWindow = pool.take((clampedSize * 2).coerceAtMost(pool.size))
            topWindow.shuffled(random).take(clampedSize)
        } else {
            pool.shuffled(random)
        }

        // Lightly seed by rating/community score with subtle jitter so top favorites meet later
        val seeded = candidatePool
            .sortedByDescending { (item, entry) ->
                val baseScore = (entry?.rating?.takeIf { it > 0.0 } ?: item.communityRating)
                baseScore + random.nextDouble(-0.85, 0.85)
            }

        val contenders = seeded.mapIndexed { idx, (item, entry) ->
            val initialElo = 1000.0 + ((entry?.rating ?: item.communityRating) * 12.0)
            item.id to TournamentContender(
                item = item,
                userEntry = entry,
                seedRank = idx + 1,
                eloScore = initialElo
            )
        }.toMap()

        val orderedIds = seeded.map { it.first.id }
        val totalExpectedMatches = orderedIds.size - 1 // Exact for single-elimination tournament

        return buildRoundState(
            contenders = contenders,
            entrantIds = orderedIds,
            roundNumber = 1,
            matchesPlayed = 0,
            totalExpectedMatches = totalExpectedMatches,
            random = random
        )
    }

    /**
     * Records the user's pick ([winnerId] defeating [loserId]) and advances to the next matchup or next round.
     */
    fun recordPick(
        state: TournamentState,
        winnerId: String,
        random: Random = Random.Default
    ): TournamentState {
        if (state.isFinished) return state
        val pair = state.pendingPairs.getOrNull(state.currentPairIndex) ?: return state
        val (leftId, rightId) = pair
        if (winnerId != leftId && winnerId != rightId) return state
        val loserId = if (winnerId == leftId) rightId else leftId

        val winner = state.contenders[winnerId] ?: return state
        val loser = state.contenders[loserId] ?: return state

        // Standard Elo update so upset victories count for more
        val expectedWin = 1.0 / (1.0 + 10.0.pow((loser.eloScore - winner.eloScore) / 400.0))
        val kFactor = 48.0
        val delta = kFactor * (1.0 - expectedWin)

        val updatedWinner = winner.copy(
            wins = winner.wins + 1,
            eloScore = winner.eloScore + delta
        )
        val updatedLoser = loser.copy(
            losses = loser.losses + 1,
            eliminatedInRound = state.activeRoundNumber,
            defeatedById = winnerId,
            eloScore = loser.eloScore - delta
        )

        val updatedContenders = state.contenders.toMutableMap().apply {
            put(winnerId, updatedWinner)
            put(loserId, updatedLoser)
        }

        val updatedNextQueue = state.nextRoundQueue + winnerId
        val updatedMatchesPlayed = state.matchesPlayed + 1
        val nextPairIndex = state.currentPairIndex + 1

        // More matches remain in this round
        if (nextPairIndex < state.pendingPairs.size) {
            return state.copy(
                contenders = updatedContenders,
                currentPairIndex = nextPairIndex,
                nextRoundQueue = updatedNextQueue,
                matchesPlayed = updatedMatchesPlayed
            )
        }

        // Round finished! Check if we have our Champion
        if (updatedNextQueue.size <= 1) {
            return state.copy(
                contenders = updatedContenders,
                currentPairIndex = nextPairIndex,
                nextRoundQueue = updatedNextQueue,
                matchesPlayed = updatedMatchesPlayed,
                championId = updatedNextQueue.firstOrNull() ?: winnerId
            )
        }

        // Advance to next round with all advancing contenders
        return buildRoundState(
            contenders = updatedContenders,
            entrantIds = updatedNextQueue,
            roundNumber = state.activeRoundNumber + 1,
            matchesPlayed = updatedMatchesPlayed,
            totalExpectedMatches = state.totalExpectedMatches,
            random = random
        )
    }

    /**
     * Computes final #1..#N ranking using:
     * 1. Champion first, then further elimination round
     * 2. Number of wins
     * 3. Opponent strength (losing to the Champion ranks higher than losing to a quarterfinal exit)
     * 4. Elo rating
     *
     * Then maps contenders cleanly into S / A / B / C / D [TierRow]s.
     */
    fun buildResult(state: TournamentState): TournamentResult {
        val contendersMap = state.contenders
        val allContenders = contendersMap.values.toList()
        val maxElimRound = allContenders
            .filter { it.eliminatedInRound != Int.MAX_VALUE }
            .maxOfOrNull { it.eliminatedInRound } ?: 1

        fun defeaterStrength(c: TournamentContender): Double {
            val defeater = c.defeatedById?.let { contendersMap[it] } ?: return 0.0
            val championBonus = if (defeater.item.id == state.championId) 100.0 else 0.0
            val roundBonus = if (defeater.eliminatedInRound == Int.MAX_VALUE) 50.0 else defeater.eliminatedInRound * 10.0
            return championBonus + roundBonus + defeater.wins * 5.0 + (defeater.eloScore / 1000.0)
        }

        val sorted = allContenders.sortedWith(
            compareByDescending<TournamentContender> { it.item.id == state.championId }
                .thenByDescending { if (it.eliminatedInRound == Int.MAX_VALUE) maxElimRound + 1 else it.eliminatedInRound }
                .thenByDescending { it.wins }
                .thenByDescending { defeaterStrength(it) }
                .thenByDescending { it.eloScore }
                .thenBy { it.seedRank }
        )

        val total = sorted.size
        val tierLabels = assignTiers(total)

        val rankedEntries = sorted.mapIndexed { index, contender ->
            val roundSizeAtElim = if (contender.item.id == state.championId) {
                null
            } else {
                // Estimate bracket label for round where they exited
                val roundsFromFinal = (maxElimRound - contender.eliminatedInRound).coerceIn(0, 20)
                2 shl roundsFromFinal
            }
            TournamentRankedEntry(
                rank = index + 1,
                tierLabel = tierLabels[index],
                contender = contender,
                eliminatedRoundSize = roundSizeAtElim
            )
        }

        val grouped = rankedEntries.groupBy { it.tierLabel }
        val baseRows = defaultTierRows()
        val populatedRows = baseRows.map { row ->
            row.copy(itemIds = grouped[row.label].orEmpty().map { it.contender.item.id })
        }

        return TournamentResult(
            champion = rankedEntries.first(),
            rankedEntries = rankedEntries,
            tierRows = populatedRows,
            totalMatchesPlayed = state.matchesPlayed
        )
    }

    /**
     * Balanced, satisfying S/A/B/C/D distribution for any tournament size >= 2 (including 200+ marathons).
     */
    internal fun assignTiers(total: Int): List<String> {
        if (total <= 0) return emptyList()
        return when (total) {
            1 -> listOf("S")
            2 -> listOf("S", "A")
            3 -> listOf("S", "A", "B")
            4 -> listOf("S", "A", "B", "C")
            5 -> listOf("S", "A", "B", "C", "D")
            else -> {
                val sCount = if (total <= 32) {
                    max(1, ceil(total * 0.16).toInt()).coerceAtMost(4)
                } else {
                    max(4, ceil(total * 0.10).toInt()).coerceAtMost(24)
                }
                val aCount = max(1, ceil(total * 0.20).toInt())
                val bCount = max(1, ceil(total * 0.25).toInt())
                val cCount = max(1, ceil(total * 0.23).toInt())
                List(total) { idx ->
                    when {
                        idx < sCount -> "S"
                        idx < sCount + aCount -> "A"
                        idx < sCount + aCount + bCount -> "B"
                        idx < sCount + aCount + bCount + cCount -> "C"
                        else -> "D"
                    }
                }
            }
        }
    }

    /**
     * Builds pairs for a round. If [entrantIds] is not a power of 2 (e.g., 6 or 10),
     * highest-seeded contenders receive first-round byes so subsequent rounds become an exact power-of-2 bracket.
     */
    private fun buildRoundState(
        contenders: Map<String, TournamentContender>,
        entrantIds: List<String>,
        roundNumber: Int,
        matchesPlayed: Int,
        totalExpectedMatches: Int,
        random: Random
    ): TournamentState {
        val count = entrantIds.size
        val lowerPow2 = highestPowerOfTwoAtMost(count)
        val byeCount = if (count == lowerPow2) 0 else (lowerPow2 * 2 - count)

        val byes = entrantIds.take(byeCount)
        val playInEntrants = entrantIds.drop(byeCount)

        // Pair top vs bottom within the playing group for exciting matchups, then shuffle pair order
        val pairs = mutableListOf<Pair<String, String>>()
        val half = playInEntrants.size / 2
        for (i in 0 until half) {
            val left = playInEntrants[i]
            val right = playInEntrants[playInEntrants.lastIndex - i]
            if (random.nextBoolean()) pairs.add(left to right) else pairs.add(right to left)
        }
        pairs.shuffle(random)

        val effectiveBracketSize = if (byeCount == 0) count else lowerPow2 * 2

        return TournamentState(
            contenders = contenders,
            activeRoundNumber = roundNumber,
            activeRoundBracketSize = effectiveBracketSize,
            pendingPairs = pairs,
            currentPairIndex = 0,
            nextRoundQueue = byes,
            matchesPlayed = matchesPlayed,
            totalExpectedMatches = totalExpectedMatches,
            championId = null
        )
    }

    private fun highestPowerOfTwoAtMost(n: Int): Int {
        var p = 1
        while (p * 2 <= n) {
            p *= 2
        }
        return p
    }
}

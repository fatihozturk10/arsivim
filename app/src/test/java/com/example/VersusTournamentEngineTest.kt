package com.example

import com.example.data.MediaItem
import com.example.data.MediaType
import com.example.data.TournamentPoolSource
import com.example.data.TrackingStatus
import com.example.data.UserMediaEntry
import com.example.data.VersusTournamentEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class VersusTournamentEngineTest {

    private fun sampleItem(id: String, type: MediaType = MediaType.GAME, rating: Double = 8.0): MediaItem =
        MediaItem(
            id = id,
            title = "Title $id",
            type = type,
            year = 2024,
            genres = listOf("Action"),
            communityRating = rating,
            ratingCountLabel = "1K",
            creatorOrStudio = "Studio",
            synopsisTr = "Desc",
            defaultRuntimeMinutes = 120,
            posterKey = id
        )

    private fun runTournamentToCompletion(size: Int, seed: Int = 42): Pair<Int, com.example.data.TournamentResult> {
        val pool = (1..size).map { idx ->
            sampleItem("item_$idx", rating = 6.0 + (idx % 4)) to null
        }
        val rng = Random(seed)
        var state = VersusTournamentEngine.createTournament(pool, size, rng)
        assertNotNull(state)
        var safety = 0
        val maxIterations = size + 10
        while (state != null && !state.isFinished && safety < maxIterations) {
            val matchup = state.currentMatchup
            assertNotNull("Expected active matchup before tournament finishes", matchup)
            // Always prefer smaller numeric index as deterministic "user favorite"
            val leftNum = matchup!!.left.id.removePrefix("item_").toInt()
            val rightNum = matchup.right.id.removePrefix("item_").toInt()
            val pickId = if (leftNum < rightNum) matchup.left.id else matchup.right.id
            state = VersusTournamentEngine.recordPick(state, pickId, rng)
            safety++
        }
        assertNotNull(state)
        assertTrue("Tournament must finish cleanly", state!!.isFinished)
        val result = VersusTournamentEngine.buildResult(state)
        return state.matchesPlayed to result
    }

    @Test
    fun powerOfTwoTournamentsCompleteInExactMatchesAndPlaceEveryContender() {
        listOf(2, 4, 8, 16).forEach { size ->
            val (matchesPlayed, result) = runTournamentToCompletion(size)
            assertEquals("Exact N-1 matches for size=$size", size - 1, matchesPlayed)
            assertEquals("Champion should be item_1", "item_1", result.champion.contender.item.id)
            assertEquals("Champion must be S tier", "S", result.champion.tierLabel)
            assertEquals("All contenders ranked", size, result.rankedEntries.size)
            val allPlacedInTiers = result.tierRows.flatMap { it.itemIds }
            assertEquals("Every contender placed into exactly one Tier Row", size, allPlacedInTiers.size)
            assertEquals("No duplicates in Tier Rows", size, allPlacedInTiers.toSet().size)
        }
    }

    @Test
    fun nonPowerOfTwoTournamentsHandleByesCleanly() {
        listOf(3, 5, 6, 7, 11, 13).forEach { size ->
            val (matchesPlayed, result) = runTournamentToCompletion(size, seed = 99 + size)
            assertEquals("Exact N-1 matches with byes for size=$size", size - 1, matchesPlayed)
            assertEquals("Champion should be item_1", "item_1", result.champion.contender.item.id)
            assertEquals("Every contender placed in Tier Rows", size, result.tierRows.flatMap { it.itemIds }.size)
        }
    }

    @Test
    fun supportsFullCollectionTournamentsWith200PlusContenders() {
        listOf(64, 220, 256).forEach { size ->
            val (matchesPlayed, result) = runTournamentToCompletion(size, seed = 300 + size)
            assertEquals("Exact N-1 matches for marathon size=$size", size - 1, matchesPlayed)
            assertEquals("Champion should be item_1", "item_1", result.champion.contender.item.id)
            assertEquals("All $size contenders ranked", size, result.rankedEntries.size)
            val allIds = result.tierRows.flatMap { it.itemIds }
            assertEquals("All $size contenders placed into tiers", size, allIds.size)
            assertEquals("No duplicate tier ids", size, allIds.toSet().size)
            val sTierCount = result.tierRows.first { it.label == "S" }.itemIds.size
            assertTrue("S tier scales smoothly for $size items (was $sTierCount)", sTierCount in 4..24)
        }
    }

    @Test
    fun buildSizeOptionsIncludes200PlusAndFullPoolCount() {
        assertEquals(emptyList<Int>(), VersusTournamentEngine.buildSizeOptions(1))
        assertEquals(listOf(2), VersusTournamentEngine.buildSizeOptions(2))
        assertEquals(listOf(4, 5), VersusTournamentEngine.buildSizeOptions(5))
        assertEquals(listOf(4, 8, 16, 32, 64, 128, 220), VersusTournamentEngine.buildSizeOptions(220))
        assertEquals(listOf(4, 8, 16, 32, 64, 128, 256, 320), VersusTournamentEngine.buildSizeOptions(320))
    }

    @Test
    fun returnsNullWhenFewerThanTwoContenders() {
        val single = listOf(sampleItem("only_one") to null)
        assertNull(VersusTournamentEngine.createTournament(single, 8))
        assertNull(VersusTournamentEngine.createTournament(emptyList(), 8))
    }

    @Test
    fun resolvesSteamAndRemoteLibraryEntriesNotInStaticCatalog() {
        val staticCatalog = listOf(sampleItem("cat_movie", MediaType.MOVIE))
        val library = listOf(
            UserMediaEntry(
                id = "e1",
                mediaId = "steam_game_70",
                mediaTitle = "Half-Life",
                mediaType = MediaType.GAME.name,
                status = TrackingStatus.COMPLETED.name,
                rating = 9.5,
                minutesSpent = 720L,
                posterKey = "steam_70"
            ),
            UserMediaEntry(
                id = "e2",
                mediaId = "steam_game_620",
                mediaTitle = "Portal 2",
                mediaType = MediaType.GAME.name,
                status = TrackingStatus.IN_PROGRESS.name,
                rating = 9.0,
                minutesSpent = 300L,
                posterKey = "steam_620"
            )
        )

        val myGames = VersusTournamentEngine.resolveEligiblePool(
            catalog = staticCatalog,
            library = library,
            source = TournamentPoolSource.MY_LIBRARY,
            category = MediaType.GAME
        )
        assertEquals(2, myGames.size)
        assertEquals("steam_game_70", myGames.first().first.id)
        assertTrue(myGames.first().first.posterUrl?.contains("70") == true)

        val completedOnly = VersusTournamentEngine.resolveEligiblePool(
            catalog = staticCatalog,
            library = library,
            source = TournamentPoolSource.COMPLETED_ONLY,
            category = MediaType.GAME
        )
        assertEquals(1, completedOnly.size)
        assertEquals("steam_game_70", completedOnly.first().first.id)
    }
}

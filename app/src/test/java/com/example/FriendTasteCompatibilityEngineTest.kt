package com.example

import com.example.data.FriendTasteCompatibilityEngine
import com.example.data.FriendshipDoc
import com.example.data.MatchArchetype
import com.example.data.MediaItem
import com.example.data.MediaType
import com.example.data.TrackingStatus
import com.example.data.UserMediaEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FriendTasteCompatibilityEngineTest {

    private fun item(id: String, type: MediaType, genres: List<String>, rating: Double = 8.5): MediaItem =
        MediaItem(
            id = id,
            title = "Title $id",
            type = type,
            year = 2023,
            genres = genres,
            communityRating = rating,
            ratingCountLabel = "1K",
            creatorOrStudio = "Studio",
            synopsisTr = "Synopsis",
            defaultRuntimeMinutes = 120,
            posterKey = id
        )

    @Test
    fun buildsFullCompatibilityReportWithCategoryBreakdownAndTonightPick() {
        val catalog = listOf(
            item("g1", MediaType.GAME, listOf("RPG", "Aksiyon"), 9.3),
            item("m1", MediaType.MOVIE, listOf("Bilim Kurgu", "Dram"), 9.0),
            item("s1", MediaType.SERIES, listOf("Bilim Kurgu", "Gerilim"), 8.8),
            item("m2", MediaType.MOVIE, listOf("Bilim Kurgu", "Aksiyon"), 8.7)
        )
        val myLibrary = listOf(
            UserMediaEntry(
                id = "l1",
                mediaId = "g1",
                mediaTitle = "Title g1",
                mediaType = MediaType.GAME.name,
                status = TrackingStatus.COMPLETED.name,
                rating = 9.5,
                minutesSpent = 3600L,
                genres = listOf("RPG", "Aksiyon")
            ),
            UserMediaEntry(
                id = "l2",
                mediaId = "m1",
                mediaTitle = "Title m1",
                mediaType = MediaType.MOVIE.name,
                status = TrackingStatus.COMPLETED.name,
                rating = 9.0,
                minutesSpent = 150L,
                genres = listOf("Bilim Kurgu", "Dram")
            )
        )
        val friend = FriendshipDoc(
            id = "f1",
            friendUsername = "cinemaphile",
            friendDisplayName = "Deniz",
            compatibilityScore = 88L,
            sharedMediaIds = listOf("g1", "m1", "s1"),
            totalHours = 410L
        )

        val report = FriendTasteCompatibilityEngine.buildReport(friend, myLibrary, catalog)

        assertTrue("Overall score should be in valid 38..99 range", report.overallScore in 38..99)
        assertEquals(MatchArchetype.TASTE_TWIN, report.archetype)
        assertEquals(3, report.categoryAlignments.size)
        assertEquals(3, report.sharedItems.size)
        assertTrue("Shared genres should include Bilim Kurgu", report.sharedGenres.any { it.genre == "Bilim Kurgu" })
        assertNotNull("Should recommend an uncompleted pick for tonight", report.tonightTogetherPick)
        assertEquals("s1", report.tonightTogetherPick?.id)
        assertEquals(62, report.myTotalHours)
        assertEquals(410, report.friendTotalHours)
    }
}

package com.example.data

import android.util.Log
import com.example.BuildConfig
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit
import kotlin.math.abs

// --- TMDB v3 DTOs & API (optional when TMDB_API_KEY is configured) ---

@JsonClass(generateAdapter = true)
data class TmdbSearchResponse(
    val results: List<TmdbMediaResult> = emptyList()
)

@JsonClass(generateAdapter = true)
data class TmdbMediaResult(
    val id: Long = 0L,
    @Json(name = "media_type") val mediaType: String? = null,
    val title: String? = null,
    val name: String? = null,
    val overview: String? = null,
    @Json(name = "poster_path") val posterPath: String? = null,
    @Json(name = "release_date") val releaseDate: String? = null,
    @Json(name = "first_air_date") val firstAirDate: String? = null,
    @Json(name = "vote_average") val voteAverage: Double = 0.0,
    @Json(name = "vote_count") val voteCount: Int = 0
)

interface TmdbApiService {
    @GET("trending/all/week")
    suspend fun getTrending(
        @Query("api_key") apiKey: String,
        @Query("language") language: String = "tr-TR"
    ): TmdbSearchResponse

    @GET("search/multi")
    suspend fun searchMulti(
        @Query("api_key") apiKey: String,
        @Query("query") query: String,
        @Query("language") language: String = "tr-TR"
    ): TmdbSearchResponse
}

// --- IGDB v4 DTOs & API (optional when IGDB credentials are configured) ---

@JsonClass(generateAdapter = true)
data class IgdbCover(
    @Json(name = "image_id") val imageId: String? = null
)

@JsonClass(generateAdapter = true)
data class IgdbGameResult(
    val id: Long = 0L,
    val name: String = "",
    val summary: String? = null,
    val rating: Double? = null,
    @Json(name = "first_release_date") val firstReleaseDate: Long? = null,
    val cover: IgdbCover? = null
)

interface IgdbApiService {
    @POST("games")
    suspend fun queryGames(
        @Header("Client-ID") clientId: String,
        @Header("Authorization") bearerAuth: String,
        @Body body: RequestBody
    ): List<IgdbGameResult>
}

// --- TVMaze Public API (Key-Free Official TV Series Posters & Search) ---

@JsonClass(generateAdapter = true)
data class TvMazeImage(
    val medium: String? = null,
    val original: String? = null
)

@JsonClass(generateAdapter = true)
data class TvMazeRating(
    val average: Double? = null
)

@JsonClass(generateAdapter = true)
data class TvMazeNetwork(
    val name: String? = null
)

@JsonClass(generateAdapter = true)
data class TvMazeShow(
    val id: Long = 0L,
    val name: String = "",
    val genres: List<String> = emptyList(),
    val premiered: String? = null,
    val averageRuntime: Int? = null,
    val runtime: Int? = null,
    val rating: TvMazeRating? = null,
    val image: TvMazeImage? = null,
    val network: TvMazeNetwork? = null,
    val webChannel: TvMazeNetwork? = null,
    val summary: String? = null
)

@JsonClass(generateAdapter = true)
data class TvMazeSearchItem(
    val score: Double = 0.0,
    val show: TvMazeShow? = null
)

interface TvMazeApiService {
    @GET("search/shows")
    suspend fun searchShows(
        @Query("q") query: String
    ): List<TvMazeSearchItem>
}

// --- Apple iTunes Search API (Key-Free Official Movie Posters & Search) ---

@JsonClass(generateAdapter = true)
data class ItunesSearchResponse(
    val resultCount: Int = 0,
    val results: List<ItunesMovieResult> = emptyList()
)

@JsonClass(generateAdapter = true)
data class ItunesMovieResult(
    val trackId: Long = 0L,
    val trackName: String? = null,
    val artistName: String? = null,
    val artworkUrl100: String? = null,
    val releaseDate: String? = null,
    val primaryGenreName: String? = null,
    val longDescription: String? = null,
    val shortDescription: String? = null,
    val trackTimeMillis: Long? = null
)

interface ItunesApiService {
    @GET("search")
    suspend fun searchMovies(
        @Query("term") term: String,
        @Query("media") media: String = "movie",
        @Query("entity") entity: String = "movie",
        @Query("limit") limit: Int = 8
    ): ItunesSearchResponse
}

// --- Steam Store Search API (Key-Free Official Game Covers & Search) ---

@JsonClass(generateAdapter = true)
data class SteamStoreSearchResponse(
    val total: Int = 0,
    val items: List<SteamStoreItem> = emptyList()
)

@JsonClass(generateAdapter = true)
data class SteamStoreItem(
    val id: Long = 0L,
    val name: String = "",
    @Json(name = "tiny_image") val tinyImage: String? = null
)

interface SteamStoreApiService {
    @GET("storesearch/")
    suspend fun searchStore(
        @Query("term") term: String,
        @Query("l") language: String = "turkish",
        @Query("cc") countryCode: String = "TR"
    ): SteamStoreSearchResponse
}

class ExternalMediaClient {

    private companion object {
        const val TAG = "ExternalMediaClient"
        val ITUNES_SIZE_REGEX = Regex("\\d+x\\d+bb")
        val HTML_TAG_REGEX = Regex("<[^>]*>")
    }

    private val okHttp = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val tmdbApi: TmdbApiService = Retrofit.Builder()
        .baseUrl("https://api.themoviedb.org/3/")
        .client(okHttp)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(TmdbApiService::class.java)

    private val igdbApi: IgdbApiService = Retrofit.Builder()
        .baseUrl("https://api.igdb.com/v4/")
        .client(okHttp)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(IgdbApiService::class.java)

    private val tvMazeApi: TvMazeApiService = Retrofit.Builder()
        .baseUrl("https://api.tvmaze.com/")
        .client(okHttp)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(TvMazeApiService::class.java)

    private val itunesApi: ItunesApiService = Retrofit.Builder()
        .baseUrl("https://itunes.apple.com/")
        .client(okHttp)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(ItunesApiService::class.java)

    private val steamApi: SteamStoreApiService = Retrofit.Builder()
        .baseUrl("https://store.steampowered.com/api/")
        .client(okHttp)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(SteamStoreApiService::class.java)

    val hasTmdbKey: Boolean
        get() = BuildConfig.TMDB_API_KEY.isNotBlank() &&
            BuildConfig.TMDB_API_KEY != "YOUR_TMDB_API_KEY"

    val hasIgdbKeys: Boolean
        get() = BuildConfig.IGDB_CLIENT_ID.isNotBlank() &&
            BuildConfig.IGDB_CLIENT_ID != "YOUR_IGDB_CLIENT_ID" &&
            BuildConfig.IGDB_ACCESS_TOKEN.isNotBlank() &&
            BuildConfig.IGDB_ACCESS_TOKEN != "YOUR_IGDB_ACCESS_TOKEN"

    /**
     * Resolves real official posters for any catalog item lacking a remote posterUrl,
     * using key-free official APIs (Apple iTunes for Movies, TVMaze for TV Series, Steam CDN for Games).
     */
    suspend fun enrichCatalogPosters(items: List<MediaItem>): List<MediaItem> = withContext(Dispatchers.IO) {
        coroutineScope {
            items.map { item ->
                async {
                    if (!item.posterUrl.isNullOrBlank()) {
                        item
                    } else {
                        resolveOfficialPoster(item)
                    }
                }
            }.awaitAll()
        }
    }

    private suspend fun resolveOfficialPoster(item: MediaItem): MediaItem {
        return when (item.type) {
            MediaType.SERIES -> resolveSeriesPosterFromTvMaze(item)
            MediaType.MOVIE -> resolveMoviePosterFromItunes(item)
            MediaType.GAME -> resolveGamePosterFromSteam(item)
        }
    }

    private suspend fun resolveSeriesPosterFromTvMaze(item: MediaItem): MediaItem {
        return try {
            val hits = tvMazeApi.searchShows(item.originalTitle)
            val best = hits
                .mapNotNull { it.show }
                .filter { !it.image?.original.isNullOrBlank() || !it.image?.medium.isNullOrBlank() }
                .minByOrNull { show ->
                    val showYear = show.premiered?.take(4)?.toIntOrNull()
                    val yearPenalty = if (showYear != null) abs(showYear - item.year) * 10 else 50
                    val exactPenalty = if (show.name.equals(item.originalTitle, ignoreCase = true) ||
                        show.name.equals(item.title, ignoreCase = true)
                    ) 0 else 15
                    yearPenalty + exactPenalty
                }
            val highRes = best?.image?.original ?: best?.image?.medium
            val fallback = best?.image?.medium
            if (!highRes.isNullOrBlank()) {
                item.copy(posterUrl = highRes, fallbackPosterUrl = fallback)
            } else {
                item
            }
        } catch (e: Exception) {
            Log.w(TAG, "TVMaze poster lookup failed for ${item.originalTitle}: ${e.message}")
            item
        }
    }

    private suspend fun resolveMoviePosterFromItunes(item: MediaItem): MediaItem {
        return try {
            val resp = itunesApi.searchMovies(term = item.originalTitle, limit = 8)
            val best = resp.results
                .filter { !it.artworkUrl100.isNullOrBlank() }
                .minByOrNull { movie ->
                    val movieYear = movie.releaseDate?.take(4)?.toIntOrNull()
                    val yearPenalty = if (movieYear != null) abs(movieYear - item.year) * 12 else 50
                    val name = movie.trackName.orEmpty()
                    val titlePenalty = when {
                        name.equals(item.originalTitle, ignoreCase = true) -> 0
                        name.contains(item.originalTitle, ignoreCase = true) -> 5
                        else -> 25
                    }
                    yearPenalty + titlePenalty
                }
            val rawArt = best?.artworkUrl100
            if (!rawArt.isNullOrBlank()) {
                item.copy(
                    posterUrl = upgradeItunesArtwork(rawArt, "600x900bb"),
                    fallbackPosterUrl = upgradeItunesArtwork(rawArt, "600x600bb")
                )
            } else {
                item
            }
        } catch (e: Exception) {
            Log.w(TAG, "iTunes poster lookup failed for ${item.originalTitle}: ${e.message}")
            item
        }
    }

    private suspend fun resolveGamePosterFromSteam(item: MediaItem): MediaItem {
        return try {
            val resp = steamApi.searchStore(term = item.originalTitle)
            val hit = resp.items.firstOrNull { it.id > 0L } ?: return item
            item.copy(
                posterUrl = steamVerticalCoverUrl(hit.id),
                fallbackPosterUrl = steamHeaderUrl(hit.id)
            )
        } catch (e: Exception) {
            Log.w(TAG, "Steam poster lookup failed for ${item.originalTitle}: ${e.message}")
            item
        }
    }

    suspend fun fetchLiveTrending(): List<MediaItem> = withContext(Dispatchers.IO) {
        val merged = mutableListOf<MediaItem>()
        if (hasTmdbKey) {
            try {
                val tmdb = tmdbApi.getTrending(BuildConfig.TMDB_API_KEY)
                merged += tmdb.results.mapNotNull { it.toMediaItem() }.take(10)
            } catch (e: Exception) {
                Log.w(TAG, "TMDB trending fallback: ${e.message}")
            }
        }
        if (hasIgdbKeys) {
            try {
                val query = "fields name,summary,rating,first_release_date,cover.image_id; sort rating_count desc; where rating != null & cover != null; limit 8;"
                val games = igdbApi.queryGames(
                    clientId = BuildConfig.IGDB_CLIENT_ID,
                    bearerAuth = "Bearer ${BuildConfig.IGDB_ACCESS_TOKEN}",
                    body = query.toRequestBody("text/plain".toMediaType())
                )
                merged += games.map { it.toMediaItem() }
            } catch (e: Exception) {
                Log.w(TAG, "IGDB popular fallback: ${e.message}")
            }
        }
        merged
    }

    suspend fun searchRemote(query: String): List<MediaItem> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.length < 2) return@withContext emptyList()

        coroutineScope {
            val tmdbJob = async {
                if (!hasTmdbKey) return@async emptyList()
                try {
                    tmdbApi.searchMulti(BuildConfig.TMDB_API_KEY, trimmed)
                        .results.mapNotNull { it.toMediaItem() }.take(8)
                } catch (e: Exception) {
                    Log.w(TAG, "TMDB search failed: ${e.message}")
                    emptyList()
                }
            }

            val igdbJob = async {
                if (!hasIgdbKeys) return@async emptyList()
                try {
                    val safeQ = trimmed.replace("\"", "")
                    val body = "search \"$safeQ\"; fields name,summary,rating,first_release_date,cover.image_id; limit 6;"
                    igdbApi.queryGames(
                        clientId = BuildConfig.IGDB_CLIENT_ID,
                        bearerAuth = "Bearer ${BuildConfig.IGDB_ACCESS_TOKEN}",
                        body = body.toRequestBody("text/plain".toMediaType())
                    ).map { it.toMediaItem() }
                } catch (e: Exception) {
                    Log.w(TAG, "IGDB search failed: ${e.message}")
                    emptyList()
                }
            }

            val itunesMoviesJob = async {
                if (hasTmdbKey) return@async emptyList()
                try {
                    itunesApi.searchMovies(term = trimmed, limit = 6)
                        .results.mapNotNull { it.toMediaItem() }
                } catch (e: Exception) {
                    Log.w(TAG, "iTunes search failed: ${e.message}")
                    emptyList()
                }
            }

            val tvMazeSeriesJob = async {
                if (hasTmdbKey) return@async emptyList()
                try {
                    tvMazeApi.searchShows(trimmed)
                        .mapNotNull { it.show?.toMediaItem() }
                        .take(6)
                } catch (e: Exception) {
                    Log.w(TAG, "TVMaze search failed: ${e.message}")
                    emptyList()
                }
            }

            val steamGamesJob = async {
                if (hasIgdbKeys) return@async emptyList()
                try {
                    steamApi.searchStore(term = trimmed)
                        .items.take(6).mapNotNull { it.toMediaItem() }
                } catch (e: Exception) {
                    Log.w(TAG, "Steam search failed: ${e.message}")
                    emptyList()
                }
            }

            val combined = tmdbJob.await() +
                igdbJob.await() +
                steamGamesJob.await() +
                itunesMoviesJob.await() +
                tvMazeSeriesJob.await()

            combined.distinctBy { "${it.type.name}:${it.title.lowercase()}" }
        }
    }

    private fun upgradeItunesArtwork(url: String, sizeToken: String): String {
        val upgraded = url.replace(ITUNES_SIZE_REGEX, sizeToken)
        return upgraded.replace("http://", "https://")
    }

    private fun steamVerticalCoverUrl(appId: Long): String =
        "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/$appId/library_600x900_2x.jpg"

    private fun steamHeaderUrl(appId: Long): String =
        "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/$appId/header.jpg"

    private fun TvMazeShow.toMediaItem(): MediaItem? {
        if (name.isBlank()) return null
        val poster = image?.original ?: image?.medium ?: return null
        val parsedYear = premiered?.take(4)?.toIntOrNull() ?: 2024
        val cleanSummary = summary
            ?.replace(HTML_TAG_REGEX, "")
            ?.replace("&nbsp;", " ")
            ?.trim()
            ?.takeIf { it.isNotBlank() }
            ?: "Dizi arşivi içeriği."
        val studio = network?.name ?: webChannel?.name ?: "TV Dizisi"
        val score = ((rating?.average ?: 8.0).coerceIn(0.0, 10.0) * 10).toInt() / 10.0
        return MediaItem(
            id = "tvmaze_series_$id",
            title = name,
            originalTitle = name,
            type = MediaType.SERIES,
            year = parsedYear,
            genres = genres.ifEmpty { listOf("Dizi") }.take(3),
            communityRating = score,
            ratingCountLabel = "TVMaze",
            creatorOrStudio = studio,
            synopsisTr = cleanSummary,
            defaultRuntimeMinutes = averageRuntime ?: runtime ?: 48,
            totalSeasons = 2,
            totalEpisodes = 16,
            posterKey = "tvmaze_$id",
            posterUrl = poster,
            fallbackPosterUrl = image?.medium,
            accentHex = "#38BDF8",
            secondaryHex = "#101E2E"
        )
    }

    private fun ItunesMovieResult.toMediaItem(): MediaItem? {
        val title = trackName?.takeIf { it.isNotBlank() } ?: return null
        val rawArt = artworkUrl100?.takeIf { it.isNotBlank() } ?: return null
        val parsedYear = releaseDate?.take(4)?.toIntOrNull() ?: 2024
        val runtimeMins = trackTimeMillis?.let { (it / 60_000L).toInt().coerceIn(60, 240) } ?: 124
        val synopsis = (longDescription ?: shortDescription)?.takeIf { it.isNotBlank() }
            ?: "Sinema arşivi içeriği."
        return MediaItem(
            id = "itunes_movie_$trackId",
            title = title,
            originalTitle = title,
            type = MediaType.MOVIE,
            year = parsedYear,
            genres = listOfNotNull(primaryGenreName?.takeIf { it.isNotBlank() } ?: "Sinema"),
            communityRating = 8.4,
            ratingCountLabel = "Sinema",
            creatorOrStudio = artistName?.takeIf { it.isNotBlank() } ?: "Sinema",
            synopsisTr = synopsis,
            defaultRuntimeMinutes = runtimeMins,
            posterKey = "itunes_$trackId",
            posterUrl = upgradeItunesArtwork(rawArt, "600x900bb"),
            fallbackPosterUrl = upgradeItunesArtwork(rawArt, "600x600bb"),
            accentHex = "#F59E0B",
            secondaryHex = "#1C1726"
        )
    }

    private fun SteamStoreItem.toMediaItem(): MediaItem? {
        if (id <= 0L || name.isBlank()) return null
        return MediaItem(
            id = "steam_game_$id",
            title = name,
            originalTitle = name,
            type = MediaType.GAME,
            year = 2024,
            genres = listOf("Oyun", "Steam"),
            communityRating = 8.6,
            ratingCountLabel = "Steam",
            creatorOrStudio = "Steam Kataloğu",
            synopsisTr = "Steam oyun kataloğundan canlı olarak getirildi.",
            defaultRuntimeMinutes = 1800,
            posterKey = "steam_$id",
            posterUrl = steamVerticalCoverUrl(id),
            fallbackPosterUrl = steamHeaderUrl(id),
            accentHex = "#7C5CFF",
            secondaryHex = "#141628"
        )
    }

    private fun TmdbMediaResult.toMediaItem(): MediaItem? {
        val type = when (mediaType) {
            "movie" -> MediaType.MOVIE
            "tv" -> MediaType.SERIES
            else -> return null
        }
        val itemTitle = (title ?: name)?.takeIf { it.isNotBlank() } ?: return null
        val yearStr = (releaseDate ?: firstAirDate)?.take(4)
        val parsedYear = yearStr?.toIntOrNull() ?: 2024
        val url = posterPath?.let { "https://image.tmdb.org/t/p/w500$it" }
        return MediaItem(
            id = "tmdb_${type.name.lowercase()}_$id",
            title = itemTitle,
            type = type,
            year = parsedYear,
            genres = if (type == MediaType.MOVIE) listOf("Sinema", "Trend") else listOf("Dizi", "Trend"),
            communityRating = (voteAverage.coerceIn(0.0, 10.0) * 10).toInt() / 10.0,
            ratingCountLabel = if (voteCount >= 1000) "${voteCount / 1000}B" else "$voteCount",
            creatorOrStudio = "TMDB",
            synopsisTr = overview?.takeIf { it.isNotBlank() } ?: "TMDB üzerinden senkronize edilen içerik.",
            defaultRuntimeMinutes = if (type == MediaType.MOVIE) 128 else 48,
            totalSeasons = if (type == MediaType.SERIES) 2 else 1,
            totalEpisodes = if (type == MediaType.SERIES) 16 else 1,
            posterKey = "tmdb_$id",
            posterUrl = url,
            accentHex = "#7C5CFF",
            secondaryHex = "#1B1B28"
        )
    }

    private fun IgdbGameResult.toMediaItem(): MediaItem {
        val year = firstReleaseDate?.let { ts ->
            val cal = java.util.Calendar.getInstance()
            cal.timeInMillis = ts * 1000L
            cal.get(java.util.Calendar.YEAR)
        } ?: 2024
        val coverUrl = cover?.imageId?.let { "https://images.igdb.com/igdb/image/upload/t_cover_big/$it.jpg" }
        val scaledRating = ((rating ?: 82.0) / 10.0).coerceIn(0.0, 10.0)
        return MediaItem(
            id = "igdb_game_$id",
            title = name,
            type = MediaType.GAME,
            year = year,
            genres = listOf("Oyun", "IGDB"),
            communityRating = (scaledRating * 10).toInt() / 10.0,
            ratingCountLabel = "IGDB",
            creatorOrStudio = "IGDB Kataloğu",
            synopsisTr = summary?.takeIf { it.isNotBlank() } ?: "IGDB oyun veritabanından senkronize edildi.",
            defaultRuntimeMinutes = 1800,
            posterKey = "igdb_$id",
            posterUrl = coverUrl,
            accentHex = "#A28BFF",
            secondaryHex = "#1A172D"
        )
    }
}

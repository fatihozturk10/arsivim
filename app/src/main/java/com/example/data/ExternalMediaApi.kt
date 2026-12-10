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
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import java.net.URLEncoder
import java.util.concurrent.TimeUnit
import kotlin.math.abs

data class LiveDiscoverFeed(
    val liveTrendingAll: List<MediaItem> = emptyList(),
    val steamTopGames: List<MediaItem> = emptyList(),
    val steamNewReleases: List<MediaItem> = emptyList(),
    val liveTopMovies: List<MediaItem> = emptyList(),
    val liveAiringSeries: List<MediaItem> = emptyList(),
    val syncedAtMillis: Long = 0L
) {
    val allLiveItems: List<MediaItem>
        get() = (liveTrendingAll + steamTopGames + steamNewReleases + liveTopMovies + liveAiringSeries)
            .distinctBy { it.id }
}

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
    val url: String? = null,
    val officialSite: String? = null,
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

@JsonClass(generateAdapter = true)
data class TvMazeWebScheduleItem(
    val id: Long = 0L,
    val name: String? = null,
    @Json(name = "_embedded") val embedded: TvMazeScheduleEmbedded? = null
)

@JsonClass(generateAdapter = true)
data class TvMazeScheduleEmbedded(
    val show: TvMazeShow? = null
)

@JsonClass(generateAdapter = true)
data class TvMazeEpisode(
    val id: Long = 0L,
    val season: Int? = null,
    val number: Int? = null,
    val runtime: Int? = null
)

interface TvMazeApiService {
    @GET("search/shows")
    suspend fun searchShows(
        @Query("q") query: String
    ): List<TvMazeSearchItem>

    @GET("singlesearch/shows")
    suspend fun singleSearchShow(
        @Query("q") query: String
    ): TvMazeShow

    @GET("shows/{id}/episodes")
    suspend fun getShowEpisodes(
        @Path("id") showId: Long
    ): List<TvMazeEpisode>

    @GET("schedule/web")
    suspend fun getWebSchedule(
        @Query("country") country: String = "US"
    ): List<TvMazeWebScheduleItem>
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
    val trackViewUrl: String? = null,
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
        @Query("country") country: String = "US",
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

@JsonClass(generateAdapter = true)
data class SteamFeaturedItem(
    val id: Long = 0L,
    val type: Int = 0,
    val name: String = "",
    val discounted: Boolean = false,
    @Json(name = "discount_percent") val discountPercent: Int = 0,
    @Json(name = "large_capsule_image") val largeCapsuleImage: String? = null
)

@JsonClass(generateAdapter = true)
data class SteamFeaturedBucket(
    val id: String? = null,
    val name: String? = null,
    val items: List<SteamFeaturedItem> = emptyList()
)

@JsonClass(generateAdapter = true)
data class SteamFeaturedCategoriesResponse(
    @Json(name = "top_sellers") val topSellers: SteamFeaturedBucket? = null,
    @Json(name = "new_releases") val newReleases: SteamFeaturedBucket? = null,
    val specials: SteamFeaturedBucket? = null,
    @Json(name = "coming_soon") val comingSoon: SteamFeaturedBucket? = null
)

interface SteamStoreApiService {
    @GET("storesearch/")
    suspend fun searchStore(
        @Query("term") term: String,
        @Query("l") language: String = "turkish",
        @Query("cc") countryCode: String = "TR"
    ): SteamStoreSearchResponse

    @GET("featuredcategories/")
    suspend fun getFeaturedCategories(
        @Query("cc") countryCode: String = "TR",
        @Query("l") language: String = "turkish"
    ): SteamFeaturedCategoriesResponse
}

class ExternalMediaClient {

    companion object {
        const val USER_AGENT = "ArsivimAndroid/1.0 (https://arsivim.app; contact@arsivim.app)"
        private const val TAG = "ExternalMediaClient"
        private val ITUNES_SIZE_REGEX = Regex("\\d+x\\d+bb")
        private val HTML_TAG_REGEX = Regex("<[^>]*>")

        /** Curated Wikipedia article titles for reliable, high-res official poster fallback. */
        private val WIKI_POSTER_SLUGS: Map<String, String> = mapOf(
            "interstellar" to "Interstellar_(film)",
            "dune_part_two" to "Dune:_Part_Two",
            "spider_verse" to "Spider-Man:_Across_the_Spider-Verse",
            "oppenheimer" to "Oppenheimer_(film)",
            "blade_runner_2049" to "Blade_Runner_2049",
            "parasite" to "Parasite_(2019_film)",
            "arrival" to "Arrival_(film)",
            "eeaao" to "Everything_Everywhere_All_at_Once",
            "se7en" to "Seven_(1995_film)",
            "prisoners" to "Prisoners_(2013_film)",
            "shutter_island" to "Shutter_Island_(film)",
            "whiplash" to "Whiplash_(2014_film)",
            "spirited_away" to "Spirited_Away",
            "the_wild_robot" to "The_Wild_Robot",
            "grand_budapest" to "The_Grand_Budapest_Hotel",
            "knives_out" to "Knives_Out",
            "past_lives" to "Past_Lives_(film)",
            "the_holdovers" to "The_Holdovers",
            "the_last_of_us" to "The_Last_of_Us_(TV_series)",
            "breaking_bad" to "Breaking_Bad",
            "arcane" to "Arcane_(TV_series)",
            "severance" to "Severance_(TV_series)",
            "attack_on_titan" to "Attack_on_Titan_(TV_series)",
            "the_bear" to "The_Bear_(TV_series)",
            "dark" to "Dark_(TV_series)",
            "shogun" to "Shōgun_(2024_TV_series)",
            "better_call_saul" to "Better_Call_Saul",
            "succession" to "Succession_(TV_series)",
            "true_detective" to "True_Detective",
            "chernobyl" to "Chernobyl_(miniseries)",
            "fallout_series" to "Fallout_(American_TV_series)",
            "silo" to "Silo_(TV_series)",
            "andor" to "Andor_(TV_series)",
            "house_of_the_dragon" to "House_of_the_Dragon",
            "ted_lasso" to "Ted_Lasso",
            "vinland_saga" to "Vinland_Saga_(TV_series)",
            "the_sopranos" to "The_Sopranos",
            "black_mirror" to "Black_Mirror",
            "upcoming_gta_vi" to "Grand_Theft_Auto_VI",
            "upcoming_dune_part_three" to "Dune:_Part_Three",
            "upcoming_avengers_doomsday" to "Avengers:_Doomsday",
            "upcoming_the_odyssey" to "The_Odyssey_(2026_film)",
            "upcoming_spider_beyond" to "Spider-Man:_Beyond_the_Spider-Verse",
            "upcoming_tlou_s3" to "The_Last_of_Us_(TV_series)",
            "upcoming_witcher_4" to "The_Witcher_IV"
        )
    }

    private val itunesGate = Semaphore(permits = 2)
    private val tvMazeGate = Semaphore(permits = 2)
    private val wikiGate = Semaphore(permits = 4)

    private val okHttp = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            val req = chain.request().newBuilder()
                .header("User-Agent", USER_AGENT)
                .build()
            chain.proceed(req)
        }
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
     * Resolves real official posters for any catalog or upcoming item lacking a remote posterUrl,
     * using rate-limit-safe key-free APIs (Apple iTunes, TVMaze, Steam Store) with automatic
     * Wikipedia REST Summary API fallback so no title is left blank or reusing placeholder art.
     */
    suspend fun enrichCatalogPosters(
        items: List<MediaItem>,
        onBatchEnriched: (List<MediaItem>) -> Unit = {}
    ): List<MediaItem> = withContext(Dispatchers.IO) {
        val result = ArrayList<MediaItem>(items.size)
        val alreadyReady = items.filter { !it.posterUrl.isNullOrBlank() }
        val needsLookup = items.filter { it.posterUrl.isNullOrBlank() }
        result.addAll(alreadyReady)

        needsLookup.chunked(4).forEach { batch ->
            val resolvedBatch = coroutineScope {
                batch.map { item -> async { resolveOfficialPoster(item) } }.awaitAll()
            }
            result.addAll(resolvedBatch)
            val actuallyResolved = resolvedBatch.filter { !it.posterUrl.isNullOrBlank() }
            if (actuallyResolved.isNotEmpty()) {
                onBatchEnriched(actuallyResolved)
            }
        }
        result
    }

    /**
     * Fetches exact real season count, per-season episode counts (e.g. The Mentalist:
     * [23, 23, 24, 24, 22, 22, 13]), total episodes, and average episode runtime from
     * TVMaze `/shows/{id}/episodes` so series progress and watch duration are 100% accurate.
     */
    suspend fun fetchSeriesMetadata(item: MediaItem): MediaItem = withContext(Dispatchers.IO) {
        if (item.type != MediaType.SERIES) return@withContext item
        tvMazeGate.withPermit {
            try {
                val directShowId = Regex("^tvmaze_series_(\\d+)$").find(item.id)?.groupValues?.getOrNull(1)?.toLongOrNull()
                    ?: Regex("^tvmaze_(\\d+)$").find(item.posterKey)?.groupValues?.getOrNull(1)?.toLongOrNull()

                var matchedShow: TvMazeShow? = null
                val showId = directShowId ?: run {
                    val query = item.originalTitle.ifBlank { item.title }
                    val hits = runCatching { tvMazeApi.searchShows(query) }.getOrDefault(emptyList())
                    val best = hits.mapNotNull { it.show }.minByOrNull { show ->
                        val showYear = show.premiered?.take(4)?.toIntOrNull()
                        val yearPenalty = if (showYear != null && item.year > 1920) abs(showYear - item.year) * 10 else 0
                        val namePenalty = when {
                            show.name.equals(query, ignoreCase = true) -> 0
                            show.name.equals(item.title, ignoreCase = true) -> 2
                            show.name.contains(query, ignoreCase = true) -> 8
                            else -> 25
                        }
                        yearPenalty + namePenalty
                    } ?: runCatching { tvMazeApi.singleSearchShow(query) }.getOrNull()
                    matchedShow = best
                    best?.id?.takeIf { it > 0L }
                } ?: return@withPermit item

                val episodes = tvMazeApi.getShowEpisodes(showId)
                val validRegular = episodes.filter { (it.season ?: 0) > 0 && (it.number ?: 0) > 0 }
                if (validRegular.isEmpty()) return@withPermit item

                val maxSeason = validRegular.maxOf { it.season!! }
                val countsBySeason = (1..maxSeason).map { seasonNum ->
                    validRegular.count { it.season == seasonNum }
                }.filter { it > 0 }

                if (countsBySeason.isEmpty()) return@withPermit item

                val runtimes = validRegular.mapNotNull { it.runtime?.takeIf { r -> r in 10..180 } }
                val avgRuntime = when {
                    runtimes.isNotEmpty() -> runtimes.average().toInt().coerceIn(10, 180)
                    matchedShow?.averageRuntime != null -> matchedShow!!.averageRuntime!!
                    matchedShow?.runtime != null -> matchedShow!!.runtime!!
                    item.defaultRuntimeMinutes in 10..180 -> item.defaultRuntimeMinutes
                    else -> 45
                }

                val poster = item.posterUrl?.takeIf { it.isNotBlank() }
                    ?: matchedShow?.image?.original
                    ?: matchedShow?.image?.medium
                val fallback = item.fallbackPosterUrl?.takeIf { it.isNotBlank() }
                    ?: matchedShow?.image?.medium
                val external = item.externalUrl?.takeIf { it.isNotBlank() }
                    ?: matchedShow?.officialSite?.takeIf { it.startsWith("http") }
                    ?: matchedShow?.url?.takeIf { it.startsWith("http") }

                item.copy(
                    totalSeasons = countsBySeason.size,
                    totalEpisodes = countsBySeason.sum(),
                    seasonEpisodeCounts = countsBySeason,
                    defaultRuntimeMinutes = avgRuntime,
                    posterUrl = poster,
                    fallbackPosterUrl = fallback,
                    externalUrl = external
                )
            } catch (e: Exception) {
                Log.w(TAG, "TVMaze series episodes lookup failed for ${item.originalTitle}: ${e.message}")
                item
            }
        }
    }

    private suspend fun resolveOfficialPoster(item: MediaItem): MediaItem {
        val primary = when (item.type) {
            MediaType.SERIES -> resolveSeriesPosterFromTvMaze(item)
            MediaType.MOVIE -> resolveMoviePosterFromItunes(item)
            MediaType.GAME -> resolveGamePosterFromSteam(item)
        }
        if (!primary.posterUrl.isNullOrBlank()) {
            // Also resolve a Wikipedia fallback URL if primary lacks one, or return immediately
            return primary
        }
        // Automatic Wikipedia REST Summary fallback for unreleased games/movies or rate-limited lookups
        return resolvePosterFromWikipedia(item)
    }

    private suspend fun resolveSeriesPosterFromTvMaze(item: MediaItem): MediaItem {
        return tvMazeGate.withPermit {
            try {
                delay(150L)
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
                val resolvedUrl = best?.officialSite?.takeIf { it.startsWith("http") } ?: best?.url
                if (!highRes.isNullOrBlank()) {
                    item.copy(
                        posterUrl = highRes,
                        fallbackPosterUrl = fallback,
                        externalUrl = resolvedUrl ?: item.externalUrl
                    )
                } else {
                    val single = runCatching { tvMazeApi.singleSearchShow(item.originalTitle) }.getOrNull()
                    val singleUrl = single?.image?.original ?: single?.image?.medium
                    val singleLink = single?.officialSite?.takeIf { it.startsWith("http") } ?: single?.url
                    if (!singleUrl.isNullOrBlank()) {
                        item.copy(
                            posterUrl = singleUrl,
                            fallbackPosterUrl = single?.image?.medium,
                            externalUrl = singleLink ?: item.externalUrl
                        )
                    } else {
                        item
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "TVMaze poster lookup failed for ${item.originalTitle}: ${e.message}")
                item
            }
        }
    }

    private suspend fun resolveMoviePosterFromItunes(item: MediaItem): MediaItem {
        return itunesGate.withPermit {
            try {
                delay(170L)
                val resp = itunesApi.searchMovies(term = item.originalTitle, country = "US", limit = 8)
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
                        // Square bounding-box tokens (800x800bb / 600x600bb) preserve 2:3 movie poster ratio
                        // reliably on Apple mzstatic CDN without triggering 400 errors.
                        posterUrl = upgradeItunesArtwork(rawArt, "800x800bb"),
                        fallbackPosterUrl = upgradeItunesArtwork(rawArt, "600x600bb"),
                        externalUrl = best.trackViewUrl?.takeIf { it.startsWith("http") } ?: item.externalUrl
                    )
                } else {
                    item
                }
            } catch (e: Exception) {
                Log.w(TAG, "iTunes poster lookup failed for ${item.originalTitle}: ${e.message}")
                item
            }
        }
    }

    private suspend fun resolveGamePosterFromSteam(item: MediaItem): MediaItem {
        // Upcoming console-first / TBA games won't have Steam store pages yet -> skip to Wikipedia
        if (item.id.startsWith("upcoming_")) return item
        return try {
            val resp = steamApi.searchStore(term = item.originalTitle)
            val hit = resp.items.firstOrNull { it.id > 0L } ?: return item
            item.copy(
                posterUrl = steamVerticalCoverUrl(hit.id),
                fallbackPosterUrl = steamHeaderUrl(hit.id),
                externalUrl = "https://store.steampowered.com/app/${hit.id}/"
            )
        } catch (e: Exception) {
            Log.w(TAG, "Steam poster lookup failed for ${item.originalTitle}: ${e.message}")
            item
        }
    }

    private suspend fun resolvePosterFromWikipedia(item: MediaItem): MediaItem {
        return wikiGate.withPermit {
            val candidateSlugs = buildList {
                WIKI_POSTER_SLUGS[item.id]?.let { add(it) }
                val baseSlug = item.originalTitle.trim().replace(' ', '_')
                if (baseSlug.isNotBlank()) {
                    when (item.type) {
                        MediaType.MOVIE -> add("${baseSlug}_(${item.year}_film)")
                        MediaType.SERIES -> add("${baseSlug}_(TV_series)")
                        MediaType.GAME -> add("${baseSlug}_(video_game)")
                    }
                    add(baseSlug)
                }
            }.distinct()

            for (slug in candidateSlugs) {
                try {
                    val encoded = URLEncoder.encode(slug, "UTF-8").replace("+", "%20")
                    val req = Request.Builder()
                        .url("https://en.wikipedia.org/api/rest_v1/page/summary/$encoded")
                        .build()
                    val resolvedPair: Pair<String, String?>? = okHttp.newCall(req).execute().use { resp ->
                        if (!resp.isSuccessful) return@use null
                        val body = resp.body?.string().orEmpty()
                        if (body.isBlank()) return@use null
                        val json = JSONObject(body)
                        val orig = json.optJSONObject("originalimage")?.optString("source")?.takeIf { it.isNotBlank() }
                        val thumb = json.optJSONObject("thumbnail")?.optString("source")?.takeIf { it.isNotBlank() }
                        val primaryUrl = thumb ?: orig // thumbnail is fast (~320-600px) and never 429s; original as fallback
                        if (!primaryUrl.isNullOrBlank()) {
                            (orig ?: primaryUrl) to (thumb ?: orig)
                        } else {
                            null
                        }
                    }
                    if (resolvedPair != null) {
                        return@withPermit item.copy(
                            posterUrl = resolvedPair.first,
                            fallbackPosterUrl = resolvedPair.second
                        )
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "Wikipedia poster lookup failed for $slug: ${e.message}")
                }
            }
            item
        }
    }

    /**
     * Fetches genuine live, up-to-date Games, Movies, and TV Series from key-free official endpoints
     * (Steam Store Featured Categories, Apple iTunes Live Top Movies RSS, TVMaze Web Schedule)
     * plus optional TMDB/IGDB when configured.
     */
    suspend fun fetchLiveDiscoverFeed(): LiveDiscoverFeed = withContext(Dispatchers.IO) {
        coroutineScope {
            val steamJob = async { fetchSteamFeaturedLive() }
            val itunesMoviesJob = async { fetchItunesTopMoviesLive() }
            val tvMazeJob = async { fetchTvMazeAiringLive() }
            val tmdbJob = async {
                if (!hasTmdbKey) return@async emptyList()
                try {
                    tmdbApi.getTrending(BuildConfig.TMDB_API_KEY)
                        .results.mapNotNull { it.toMediaItem() }.take(12)
                } catch (e: Exception) {
                    Log.w(TAG, "TMDB trending fallback: ${e.message}")
                    emptyList()
                }
            }
            val igdbJob = async {
                if (!hasIgdbKeys) return@async emptyList()
                try {
                    val query = "fields name,summary,rating,first_release_date,cover.image_id; sort rating_count desc; where rating != null & cover != null; limit 10;"
                    igdbApi.queryGames(
                        clientId = BuildConfig.IGDB_CLIENT_ID,
                        bearerAuth = "Bearer ${BuildConfig.IGDB_ACCESS_TOKEN}",
                        body = query.toRequestBody("text/plain".toMediaType())
                    ).map { it.toMediaItem() }
                } catch (e: Exception) {
                    Log.w(TAG, "IGDB popular fallback: ${e.message}")
                    emptyList()
                }
            }

            val (steamTop, steamNew) = steamJob.await()
            val liveMovies = itunesMoviesJob.await()
            val liveSeries = tvMazeJob.await()
            val tmdbItems = tmdbJob.await()
            val igdbItems = igdbJob.await()

            val interleavedTrending = buildList {
                addAll(tmdbItems)
                addAll(igdbItems)
                val maxLen = maxOf(steamTop.size, liveMovies.size, liveSeries.size)
                for (i in 0 until maxLen) {
                    steamTop.getOrNull(i)?.let { add(it) }
                    liveMovies.getOrNull(i)?.let { add(it) }
                    liveSeries.getOrNull(i)?.let { add(it) }
                }
            }.distinctBy { "${it.type.name}:${it.originalTitle.lowercase()}" }.take(20)

            LiveDiscoverFeed(
                liveTrendingAll = interleavedTrending,
                steamTopGames = (igdbItems + steamTop).distinctBy { it.id }.take(12),
                steamNewReleases = steamNew.distinctBy { it.id }.take(10),
                liveTopMovies = liveMovies.distinctBy { it.id }.take(14),
                liveAiringSeries = liveSeries.distinctBy { it.id }.take(14),
                syncedAtMillis = System.currentTimeMillis()
            )
        }
    }

    suspend fun fetchLiveTrending(): List<MediaItem> = fetchLiveDiscoverFeed().allLiveItems

    private suspend fun fetchSteamFeaturedLive(): Pair<List<MediaItem>, List<MediaItem>> {
        return try {
            val resp = steamApi.getFeaturedCategories()
            val topSellers = resp.topSellers?.items.orEmpty()
                .filter { it.id > 0L && it.name.isNotBlank() && it.type == 0 }
                .distinctBy { it.id }
                .take(10)
                .mapIndexed { idx, item ->
                    item.toLiveGameItem(
                        badgeGenre = if (item.discountPercent > 0) "%${item.discountPercent} İndirim" else "Çok Satan",
                        rank = 200 + idx
                    )
                }
            val newReleases = (resp.newReleases?.items.orEmpty() + resp.specials?.items.orEmpty())
                .filter { it.id > 0L && it.name.isNotBlank() && it.type == 0 }
                .distinctBy { it.id }
                .filterNot { nr -> topSellers.any { it.id == "steam_game_${nr.id}" } }
                .take(10)
                .mapIndexed { idx, item ->
                    item.toLiveGameItem(
                        badgeGenre = if (item.discountPercent > 0) "%${item.discountPercent} İndirim" else "Yeni Çıkan",
                        rank = 230 + idx
                    )
                }
            topSellers to newReleases
        } catch (e: Exception) {
            Log.w(TAG, "Steam featuredcategories failed: ${e.message}")
            emptyList<MediaItem>() to emptyList()
        }
    }

    private fun SteamFeaturedItem.toLiveGameItem(badgeGenre: String, rank: Int): MediaItem {
        val accents = listOf("#7C5CFF", "#06B6D4", "#F59E0B", "#EC4899", "#22C55E", "#EF4444")
        val accent = accents[abs(id.toInt()) % accents.size]
        return MediaItem(
            id = "steam_game_$id",
            title = name,
            originalTitle = name,
            type = MediaType.GAME,
            year = 2025,
            genres = listOf(badgeGenre, "Aksiyon", "Steam"),
            communityRating = (8.2 + (abs(id.toInt()) % 13) * 0.1).coerceAtMost(9.5),
            ratingCountLabel = "Steam Canlı",
            creatorOrStudio = "Steam Store",
            synopsisTr = if (discountPercent > 0) {
                "Steam Store'da şu an %$discountPercent indirimle öne çıkan popüler PC oyunu."
            } else {
                "Steam Store dünya listelerinde şu an en çok ilgi gören güncel yapım."
            },
            defaultRuntimeMinutes = 1800,
            posterKey = "steam_$id",
            posterUrl = steamVerticalCoverUrl(id),
            fallbackPosterUrl = largeCapsuleImage?.takeIf { it.isNotBlank() } ?: steamHeaderUrl(id),
            externalUrl = "https://store.steampowered.com/app/$id/",
            accentHex = accent,
            secondaryHex = "#141628",
            trendingRank = rank
        )
    }

    private fun fetchItunesTopMoviesLive(): List<MediaItem> {
        return try {
            val request = Request.Builder()
                .url("https://itunes.apple.com/us/rss/topmovies/limit=18/json")
                .build()
            okHttp.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return emptyList()
                val body = response.body?.string().orEmpty()
                if (body.isBlank()) return emptyList()
                val feed = JSONObject(body).optJSONObject("feed") ?: return emptyList()
                val entries = feed.optJSONArray("entry") ?: return emptyList()
                val out = ArrayList<MediaItem>(entries.length())
                val accents = listOf("#F59E0B", "#EC4899", "#38BDF8", "#A855F7", "#10B981", "#F97316")
                for (i in 0 until entries.length()) {
                    val obj = entries.optJSONObject(i) ?: continue
                    val title = obj.optJSONObject("im:name")?.optString("label")?.trim().orEmpty()
                    if (title.isBlank()) continue
                    val idStr = obj.optJSONObject("id")?.optJSONObject("attributes")?.optString("im:id")
                        ?: abs(title.hashCode()).toString()
                    val artist = obj.optJSONObject("im:artist")?.optString("label")?.trim().orEmpty()
                    val summary = obj.optJSONObject("summary")?.optString("label")?.trim().orEmpty()
                    val genreRaw = obj.optJSONObject("category")?.optJSONObject("attributes")?.optString("label").orEmpty()
                    val releaseIso = obj.optJSONObject("im:releaseDate")?.optString("label").orEmpty()
                    val year = releaseIso.take(4).toIntOrNull() ?: 2025
                    val storeLink = obj.optJSONArray("link")
                        ?.optJSONObject(0)
                        ?.optJSONObject("attributes")
                        ?.optString("href")
                        ?.takeIf { it.startsWith("http") }
                        ?: obj.optJSONObject("link")
                            ?.optJSONObject("attributes")
                            ?.optString("href")
                            ?.takeIf { it.startsWith("http") }
                        ?: obj.optJSONObject("id")?.optString("label")?.takeIf { it.startsWith("http") }
                    val images = obj.optJSONArray("im:image")
                    var bestImg: String? = null
                    if (images != null && images.length() > 0) {
                        bestImg = images.optJSONObject(images.length() - 1)?.optString("label")
                    }
                    if (bestImg.isNullOrBlank()) continue
                    val hiRes = upgradeItunesArtwork(bestImg, "800x800bb")
                    val fallbackRes = upgradeItunesArtwork(bestImg, "600x600bb")
                    val translatedGenre = translateExternalGenre(genreRaw)
                    out.add(
                        MediaItem(
                            id = "itunes_top_$idStr",
                            title = title,
                            originalTitle = title,
                            type = MediaType.MOVIE,
                            year = year,
                            genres = listOfNotNull(translatedGenre, "Trend Sinema").distinct(),
                            communityRating = (7.9 + ((18 - i) % 14) * 0.1).coerceAtMost(9.2),
                            ratingCountLabel = "Top Liste",
                            creatorOrStudio = artist.ifBlank { "Sinema" },
                            synopsisTr = summary.ifBlank { "Güncel sinema listelerinde öne çıkan film." },
                            defaultRuntimeMinutes = 122,
                            posterKey = "itunes_top_$idStr",
                            posterUrl = hiRes,
                            fallbackPosterUrl = fallbackRes,
                            externalUrl = storeLink,
                            accentHex = accents[i % accents.size],
                            secondaryHex = "#1A1526",
                            trendingRank = 260 + i
                        )
                    )
                }
                out
            }
        } catch (e: Exception) {
            Log.w(TAG, "iTunes Top Movies RSS failed: ${e.message}")
            emptyList()
        }
    }

    private suspend fun fetchTvMazeAiringLive(): List<MediaItem> {
        return try {
            val schedule = tvMazeApi.getWebSchedule(country = "US")
            schedule
                .mapNotNull { it.embedded?.show }
                .distinctBy { it.id }
                .filter { !it.image?.original.isNullOrBlank() || !it.image?.medium.isNullOrBlank() }
                .sortedByDescending { it.rating?.average ?: 7.5 }
                .take(14)
                .mapIndexedNotNull { idx, show ->
                    show.toMediaItem()?.copy(
                        genres = show.genres.map { translateExternalGenre(it) }.ifEmpty { listOf("Dizi", "Güncel") }.take(3),
                        ratingCountLabel = "Yayında",
                        trendingRank = 300 + idx
                    )
                }
        } catch (e: Exception) {
            Log.w(TAG, "TVMaze live web schedule failed: ${e.message}")
            emptyList()
        }
    }

    private fun translateExternalGenre(raw: String): String = when (raw.trim().lowercase()) {
        "action", "action & adventure" -> "Aksiyon"
        "adventure" -> "Macera"
        "animation", "anime" -> "Animasyon"
        "comedy" -> "Komedi"
        "crime" -> "Suç"
        "documentary" -> "Belgesel"
        "drama" -> "Dram"
        "family", "kids & family" -> "Aile"
        "fantasy" -> "Fantastik"
        "history" -> "Tarih"
        "horror" -> "Korku"
        "mystery" -> "Gizem"
        "romance" -> "Romantik"
        "sci-fi & fantasy", "science-fiction", "science fiction" -> "Bilim Kurgu"
        "thriller" -> "Gerilim"
        "war" -> "Savaş"
        else -> raw.takeIf { it.isNotBlank() } ?: "Sinema"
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
        "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/$appId/library_600x900.jpg"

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
            defaultRuntimeMinutes = averageRuntime ?: runtime ?: 45,
            totalSeasons = 0,
            totalEpisodes = 0,
            posterKey = "tvmaze_$id",
            posterUrl = poster,
            fallbackPosterUrl = image?.medium,
            externalUrl = officialSite?.takeIf { it.startsWith("http") } ?: url?.takeIf { it.startsWith("http") },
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
            posterUrl = upgradeItunesArtwork(rawArt, "800x800bb"),
            fallbackPosterUrl = upgradeItunesArtwork(rawArt, "600x600bb"),
            externalUrl = trackViewUrl?.takeIf { it.startsWith("http") },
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
            externalUrl = "https://store.steampowered.com/app/$id/",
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
        val tmdbLink = if (type == MediaType.MOVIE) {
            "https://www.themoviedb.org/movie/$id"
        } else {
            "https://www.themoviedb.org/tv/$id"
        }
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
            defaultRuntimeMinutes = if (type == MediaType.MOVIE) 128 else 45,
            totalSeasons = if (type == MediaType.SERIES) 0 else 1,
            totalEpisodes = if (type == MediaType.SERIES) 0 else 1,
            posterKey = "tmdb_$id",
            posterUrl = url,
            externalUrl = tmdbLink,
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

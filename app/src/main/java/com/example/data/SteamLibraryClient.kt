package com.example.data

import android.util.Log
import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder
import java.util.concurrent.TimeUnit
import kotlin.math.roundToLong

data class SteamLinkedAccount(
    val steamId64: String,
    val personaName: String,
    val avatarUrl: String,
    val profileUrl: String,
    val lastSyncedAtMs: Long = 0L,
    val syncedGamesCount: Int = 0
)

data class SteamOwnedGame(
    val appId: Long,
    val name: String,
    val playtimeMinutes: Long,
    val playtime2WeeksMinutes: Long = 0L,
    val lastPlayedEpochSeconds: Long = 0L,
    val posterUrl: String = "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/$appId/library_600x900.jpg",
    val fallbackPosterUrl: String = "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/$appId/header.jpg",
    val storeUrl: String = "https://store.steampowered.com/app/$appId/",
    val isEndlessMultiplayer: Boolean = SteamInputParser.isKnownEndlessApp(appId, name),
    val suggestedStatus: TrackingStatus = SteamInputParser.inferSmartStatus(
        appId = appId,
        name = name,
        playtimeMinutes = playtimeMinutes,
        playtime2WeeksMinutes = playtime2WeeksMinutes,
        lastPlayedEpochSeconds = lastPlayedEpochSeconds
    ).first,
    val suggestionReason: String = SteamInputParser.inferSmartStatus(
        appId = appId,
        name = name,
        playtimeMinutes = playtimeMinutes,
        playtime2WeeksMinutes = playtime2WeeksMinutes,
        lastPlayedEpochSeconds = lastPlayedEpochSeconds
    ).second,
    val matchedCatalogId: String? = null
) {
    val resolvedMediaId: String
        get() = matchedCatalogId ?: "steam_game_$appId"

    /** Safe baseline status for "Kendim Seçeyim" (Manual / From-Scratch) mode — never assumes Completed. */
    val manualDefaultStatus: TrackingStatus
        get() = if (playtimeMinutes > 0L) TrackingStatus.IN_PROGRESS else TrackingStatus.WISHLIST

    val playtimeHoursFormatted: String
        get() {
            val hrs = playtimeMinutes / 60L
            val mins = playtimeMinutes % 60L
            return when {
                hrs >= 10L -> "$hrs sa"
                hrs > 0L && mins > 0L -> "${hrs} sa ${mins} dk"
                hrs > 0L -> "$hrs sa"
                mins > 0L -> "$mins dk"
                else -> "0 sa"
            }
        }

    fun toMediaItem(catalogMatch: MediaItem? = null): MediaItem {
        if (catalogMatch != null) return catalogMatch
        return MediaItem(
            id = "steam_game_$appId",
            title = name.ifBlank { "Steam #$appId" },
            originalTitle = name.ifBlank { "Steam #$appId" },
            type = MediaType.GAME,
            year = 2024,
            genres = listOf("PC", "Steam"),
            communityRating = 0.0,
            ratingCountLabel = "Steam",
            creatorOrStudio = "Steam",
            synopsisTr = "Steam kütüphanenden aktarıldı.",
            defaultRuntimeMinutes = playtimeMinutes.toInt().coerceAtLeast(0),
            posterKey = "steam_$appId",
            posterUrl = posterUrl,
            fallbackPosterUrl = fallbackPosterUrl,
            externalUrl = storeUrl,
            accentHex = "#66C0F4",
            secondaryHex = "#1B2838"
        )
    }
}

sealed interface SteamProfileQuery {
    data class SteamId64(val id64: String) : SteamProfileQuery
    data class FriendCode(val code: Long, val steamId64: String) : SteamProfileQuery
    data class Vanity(val vanityName: String) : SteamProfileQuery
    data class ShareUrl(val url: String) : SteamProfileQuery
    data object Invalid : SteamProfileQuery
}

sealed interface SteamFetchResult {
    data class Success(
        val account: SteamLinkedAccount,
        val games: List<SteamOwnedGame>,
        val viaOfficialApi: Boolean
    ) : SteamFetchResult

    data class PrivateProfile(val account: SteamLinkedAccount?) : SteamFetchResult
    data object NotFound : SteamFetchResult
    data class NetworkError(val message: String) : SteamFetchResult
}

internal data class ParsedSteamProfile(
    val steamId64: String,
    val personaName: String,
    val avatarUrl: String,
    val profileUrl: String,
    val isPublic: Boolean
)

internal sealed interface HtmlGamesParseOutcome {
    data class Games(val list: List<SteamOwnedGame>) : HtmlGamesParseOutcome
    data object ConfirmedEmptyOrPrivate : HtmlGamesParseOutcome
    data object UnrecognizedHtml : HtmlGamesParseOutcome
}

/**
 * Pure, deterministic parser for Steam profile inputs, Steam Community HTML/XML responses,
 * and official Steam Web API JSON payloads. Kept free of Android/network dependencies so
 * every edge case can be thoroughly verified in JVM unit tests.
 */
object SteamInputParser {

    const val STEAM_PRIVACY_SETTINGS_URL = "https://steamcommunity.com/my/edit/settings"
    private const val STEAM_ID64_BASE = 76561197960265728L

    private val STEAM_ID64_REGEX = Regex("^7656119\\d{10}$")
    private val URL_PROFILE_ID_REGEX = Regex(
        """(?:https?://)?(?:www\.)?steamcommunity\.com/profiles/(\d{17})(?=[/?#]|$)""",
        RegexOption.IGNORE_CASE
    )
    private val URL_VANITY_REGEX = Regex(
        """(?:https?://)?(?:www\.)?steamcommunity\.com/id/([A-Za-z0-9_\-.]+)(?=[/?#]|$)""",
        RegexOption.IGNORE_CASE
    )
    private val STEAM_SHARE_LINK_REGEX = Regex(
        """(?:https?://)?s\.team/p/[A-Za-z0-9\-]+(?:/[A-Za-z0-9\-]+)?""",
        RegexOption.IGNORE_CASE
    )
    private val STEAM_ID3_REGEX = Regex("""^\[?U:1:(\d{1,10})]?$""", RegexOption.IGNORE_CASE)
    private val STEAM_ID2_REGEX = Regex("""^STEAM_[0-5]:([01]):(\d{1,10})$""", RegexOption.IGNORE_CASE)
    private val CLEAN_VANITY_REGEX = Regex("^[A-Za-z0-9_\\-.]{2,64}$")

    private val HTML_ENTITY_REGEX = Regex("&(#\\d+|#x[0-9a-fA-F]+|[a-zA-Z]+);")

    fun parseInput(raw: String): SteamProfileQuery {
        val trimmed = raw.trim().removePrefix("@")
        if (trimmed.isBlank()) return SteamProfileQuery.Invalid

        // 1. Steam mobile share link: https://s.team/p/xxxx-yyyy/zzzz
        STEAM_SHARE_LINK_REGEX.find(trimmed)?.value?.let { share ->
            val fullUrl = if (share.startsWith("http", ignoreCase = true)) share else "https://$share"
            return SteamProfileQuery.ShareUrl(fullUrl)
        }

        // 2. Direct community URLs (even with ?l=turkish, /home, /games, or pasted extra text)
        URL_PROFILE_ID_REGEX.find(trimmed)?.groupValues?.getOrNull(1)?.let { id ->
            return SteamProfileQuery.SteamId64(id)
        }
        URL_VANITY_REGEX.find(trimmed)?.groupValues?.getOrNull(1)?.let { vanity ->
            return SteamProfileQuery.Vanity(vanity)
        }

        val cleanToken = trimmed.trimEnd('/')

        // 3. Raw 17-digit SteamID64
        if (STEAM_ID64_REGEX.matches(cleanToken) ||
            (cleanToken.length == 17 && cleanToken.all { it.isDigit() } && cleanToken.startsWith("765611"))
        ) {
            return SteamProfileQuery.SteamId64(cleanToken)
        }

        // 4. SteamID3 format: [U:1:123456789] or U:1:123456789
        STEAM_ID3_REGEX.matchEntire(cleanToken)?.groupValues?.getOrNull(1)?.toLongOrNull()?.let { accountId ->
            if (accountId > 0L) {
                return SteamProfileQuery.SteamId64((STEAM_ID64_BASE + accountId).toString())
            }
        }

        // 5. Legacy SteamID2 format: STEAM_0:1:123456
        STEAM_ID2_REGEX.matchEntire(cleanToken)?.let { match ->
            val y = match.groupValues[1].toLongOrNull() ?: 0L
            val z = match.groupValues[2].toLongOrNull() ?: 0L
            val accountId = z * 2L + y
            if (accountId > 0L) {
                return SteamProfileQuery.SteamId64((STEAM_ID64_BASE + accountId).toString())
            }
        }

        // 6. Steam Friend Code (5-10 digit number shown in Steam Mobile App / Add Friend)
        if (cleanToken.length in 5..10 && cleanToken.all { it.isDigit() }) {
            val code = cleanToken.toLongOrNull()
            if (code != null && code in 10_000L..4_294_967_295L) {
                return SteamProfileQuery.FriendCode(
                    code = code,
                    steamId64 = (STEAM_ID64_BASE + code).toString()
                )
            }
        }

        // 7. Plain custom vanity handle (e.g. gabelogannewell)
        if (CLEAN_VANITY_REGEX.matches(cleanToken)) {
            return SteamProfileQuery.Vanity(cleanToken)
        }
        return SteamProfileQuery.Invalid
    }

    /**
     * Well-known endless, live-service, competitive multiplayer games, or desktop utilities
     * on Steam that should NEVER be auto-suggested as "Completed".
     */
    private val KNOWN_ENDLESS_STEAM_APP_IDS: Set<Long> = setOf(
        730L,     // Counter-Strike 2
        570L,     // Dota 2
        440L,     // Team Fortress 2
        578080L,  // PUBG: BATTLEGROUNDS
        1172470L, // Apex Legends
        252490L,  // Rust
        252950L,  // Rocket League
        359550L,  // Rainbow Six Siege
        230410L,  // Warframe
        381210L,  // Dead by Daylight
        1085660L, // Destiny 2
        2357570L, // Overwatch 2
        1422450L, // Deadlock
        2767030L, // Marvel Rivals
        236390L,  // War Thunder
        431960L,  // Wallpaper Engine
        993090L,  // Lossless Scaling
        1938090L, // Call of Duty HQ
        1203220L, // NARAKA: BLADEPOINT
        1599340L, // Lost Ark
        306130L,  // The Elder Scrolls Online
        39210L,   // Final Fantasy XIV Online
        105600L,  // Terraria (sandbox)
        413150L,  // Stardew Valley (sandbox)
        294100L,  // RimWorld (sandbox)
        427520L,  // Factorio
        526870L,  // Satisfactory
        1623730L, // Palworld
        892970L,  // Valheim
        108600L,  // Project Zomboid
        227300L,  // Euro Truck Simulator 2
        270880L,  // American Truck Simulator
        289070L,  // Civilization VI
        1158310L, // Crusader Kings III
        394360L,  // Hearts of Iron IV
        236850L,  // Europa Universalis IV
        281990L,  // Stellaris
        553850L,  // Helldivers 2
        1966720L, // Lethal Company
        945360L,  // Among Us
        1097150L, // Fall Guys
        2669320L, // EA SPORTS FC 25
        2195250L, // EA SPORTS FC 24
        1811260L, // FIFA 23
        2252570L  // Football Manager 2024
    )

    private val ENDLESS_TITLE_KEYWORDS = listOf(
        "counter-strike", "dota 2", "valorant", "apex legends", "pubg",
        "rocket league", "football manager", "ea sports fc", "fifa ", "nba 2k",
        "war thunder", "world of tanks", "wallpaper engine", "soundpad", "lossless scaling"
    )

    /**
     * Typical main-story completion times (in minutes) for popular Steam single-player games,
     * so long RPGs (e.g. Elden Ring, Witcher 3, RDR2) are not falsely marked Completed at 15h
     * while shorter narrative games (e.g. Portal 2, Stray, Resident Evil) are accurately marked Completed.
     */
    private val KNOWN_STORY_RUNTIME_MINUTES: Map<Long, Int> = mapOf(
        1245620L to 3300, // Elden Ring (~55h)
        292030L to 3000,  // The Witcher 3 (~50h)
        1174180L to 3000, // Red Dead Redemption 2 (~50h)
        1086940L to 4200, // Baldur's Gate 3 (~70h)
        1091500L to 1680, // Cyberpunk 2077 (~28h)
        489830L to 2100,  // Skyrim Special Edition (~35h)
        72850L to 2100,   // Skyrim (~35h)
        377160L to 1680,  // Fallout 4 (~28h)
        271590L to 1920,  // GTA V (~32h)
        1593500L to 1260, // God of War (~21h)
        2322010L to 1560, // God of War Ragnarök (~26h)
        814380L to 1800,  // Sekiro (~30h)
        374320L to 1920,  // Dark Souls III (~32h)
        570940L to 2400,  // Dark Souls Remastered (~40h)
        367520L to 1620,  // Hollow Knight (~27h)
        1145360L to 1320, // Hades (~22h)
        620L to 480,      // Portal 2 (~8h)
        400L to 180,      // Portal (~3h)
        220L to 780,      // Half-Life 2 (~13h)
        70L to 720,       // Half-Life (~12h)
        8870L to 720,     // BioShock Infinite (~12h)
        203160L to 660,   // Tomb Raider (~11h)
        391220L to 840,   // Rise of the Tomb Raider (~14h)
        750920L to 780,   // Shadow of the Tomb Raider (~13h)
        412020L to 960,   // Metro Exodus (~16h)
        1817070L to 1080, // Marvel's Spider-Man Remastered (~18h)
        1817190L to 480,  // Spider-Man: Miles Morales (~8h)
        1888930L to 900,  // The Last of Us Part I (~15h)
        883710L to 540,   // Resident Evil 2 (~9h)
        2050650L to 960,  // Resident Evil 4 (~16h)
        418370L to 540,   // Resident Evil 7 (~9h)
        1196590L to 600,  // Resident Evil Village (~10h)
        632470L to 1440,  // Disco Elysium (~24h)
        1222140L to 720,  // Detroit: Become Human (~12h)
        1332010L to 300,  // Stray (~5h)
        304430L to 240,   // INSIDE (~4h)
        504230L to 480,   // Celeste (~8h)
        268910L to 600,   // Cuphead (~10h)
        391540L to 420,   // Undertale (~7h)
        1151640L to 1380, // Horizon Zero Dawn (~23h)
        2420110L to 1680, // Horizon Forbidden West (~28h)
        2215430L to 1500, // Ghost of Tsushima (~25h)
        239140L to 1080,  // Dying Light (~18h)
        534380L to 1440,  // Dying Light 2 (~24h)
        1259420L to 2160, // Days Gone (~36h)
        1850570L to 2400, // Death Stranding (~40h)
        1172380L to 1020, // Star Wars Jedi: Fallen Order (~17h)
        1774580L to 1200, // Star Wars Jedi: Survivor (~20h)
        1328670L to 3600, // Mass Effect Legendary Edition (~60h)
        1687950L to 6000, // Persona 5 Royal (~100h)
        990080L to 1560,  // Hogwarts Legacy (~26h)
        1627720L to 1800, // Lies of P (~30h)
        2358720L to 1920, // Black Myth: Wukong (~32h)
        1030840L to 660,  // Mafia: Definitive Edition (~11h)
        1659420L to 900,  // UNCHARTED: Legacy of Thieves (~15h)
        870780L to 720,   // Control (~12h)
        108710L to 660,   // Alan Wake (~11h)
        205100L to 720,   // Dishonored (~12h)
        403640L to 780,   // Dishonored 2 (~13h)
        208650L to 1020,  // Batman: Arkham Knight (~17h)
        35140L to 720,    // Batman: Arkham Asylum (~12h)
        200260L to 780,   // Batman: Arkham City (~13h)
        220200L to 1800,  // Kerbal Space Program
        1238810L to 360,  // Battlefield V Campaign (~6h)
        292120L to 2400,  // Final Fantasy XIII (~40h)
        1462040L to 2040, // Final Fantasy VII Remake (~34h)
        1172620L to 1500, // Sea of Thieves
        1551360L to 1500  // Forza Horizon 5
    )

    fun isKnownEndlessApp(appId: Long, name: String): Boolean {
        if (appId in KNOWN_ENDLESS_STEAM_APP_IDS) return true
        val lower = name.lowercase()
        return ENDLESS_TITLE_KEYWORDS.any { lower.contains(it) }
    }

    /**
     * Playtime-based Smart Status suggestion engine (no achievement dependency).
     *
     * Rules:
     *  - 0 min played -> WISHLIST
     *  - Known endless/multiplayer/sandbox app -> never COMPLETED (DROPPED if < 2h & untouched 60+ days, else IN_PROGRESS)
     *  - Played in last 14 days (playtime_2weeks > 0 or rtime_last_played <= 14d ago) -> IN_PROGRESS ("Yakında oynandı")
     *  - Known story runtime (catalog or popular Steam table):
     *      >= 80% of average runtime -> COMPLETED ("Ort. süre aşıldı")
     *      < 25% of runtime & untouched >= 90 days -> DROPPED ("Uzun süredir açılmadı")
     *      else -> IN_PROGRESS ("Devam ediyor")
     *  - Other single-player games:
     *      >= 12h (720 min) -> COMPLETED ("12+ saat oynandı")
     *      < 2h (120 min) & untouched >= 60 days -> DROPPED ("Az oynandı")
     *      else -> IN_PROGRESS
     */
    fun inferSmartStatus(
        appId: Long,
        name: String,
        playtimeMinutes: Long,
        playtime2WeeksMinutes: Long,
        lastPlayedEpochSeconds: Long = 0L,
        catalogRuntimeMinutes: Int? = null,
        nowEpochSeconds: Long = System.currentTimeMillis() / 1000L
    ): Pair<TrackingStatus, String> {
        if (playtimeMinutes <= 0L) {
            return TrackingStatus.WISHLIST to ""
        }

        val daysSinceLastPlayed = if (lastPlayedEpochSeconds > 0L && nowEpochSeconds >= lastPlayedEpochSeconds) {
            (nowEpochSeconds - lastPlayedEpochSeconds) / 86_400L
        } else {
            -1L
        }
        val playedRecently = playtime2WeeksMinutes > 0L || (daysSinceLastPlayed in 0L..14L)

        if (isKnownEndlessApp(appId, name)) {
            if (!playedRecently && playtimeMinutes < 120L && daysSinceLastPlayed >= 60L) {
                return TrackingStatus.DROPPED to "Az oynandı"
            }
            return TrackingStatus.IN_PROGRESS to "Çok oyunculu"
        }

        if (playedRecently) {
            return TrackingStatus.IN_PROGRESS to "Yakında oynandı"
        }

        val knownRuntimeMinutes = catalogRuntimeMinutes?.takeIf { it >= 180 }
            ?: KNOWN_STORY_RUNTIME_MINUTES[appId]

        if (knownRuntimeMinutes != null) {
            val completionThreshold = (knownRuntimeMinutes * 0.80).toLong()
            if (playtimeMinutes >= completionThreshold) {
                return TrackingStatus.COMPLETED to "Ort. süre aşıldı"
            }
            val earlyDropThreshold = (knownRuntimeMinutes * 0.25).toLong().coerceAtLeast(60L)
            if (daysSinceLastPlayed >= 90L && playtimeMinutes < earlyDropThreshold) {
                return TrackingStatus.DROPPED to "Uzun süredir açılmadı"
            }
            return TrackingStatus.IN_PROGRESS to "Devam ediyor"
        }

        if (playtimeMinutes >= 720L) {
            return TrackingStatus.COMPLETED to "12+ saat oynandı"
        }
        if (playtimeMinutes < 120L && daysSinceLastPlayed >= 60L) {
            return TrackingStatus.DROPPED to "Az oynandı"
        }
        return TrackingStatus.IN_PROGRESS to ""
    }

    fun inferStatus(playtimeMinutes: Long, playtime2WeeksMinutes: Long): TrackingStatus =
        inferSmartStatus(
            appId = 0L,
            name = "",
            playtimeMinutes = playtimeMinutes,
            playtime2WeeksMinutes = playtime2WeeksMinutes
        ).first

    /**
     * Single-pass HTML/XML entity decoder.
     * Critically decodes `&amp;quot;` -> `&quot;` (NOT `"`) so embedded JSON string values
     * inside HTML attributes like `data-profile-gameslist="..."` are never corrupted!
     */
    fun decodeHtmlEntitiesSinglePass(text: String): String {
        if (!text.contains('&')) return text
        return HTML_ENTITY_REGEX.replace(text) { match ->
            val token = match.groupValues[1]
            when {
                token.equals("quot", ignoreCase = true) -> "\""
                token.equals("amp", ignoreCase = true) -> "&"
                token.equals("lt", ignoreCase = true) -> "<"
                token.equals("gt", ignoreCase = true) -> ">"
                token.equals("apos", ignoreCase = true) -> "'"
                token.equals("nbsp", ignoreCase = true) -> " "
                token.startsWith("#x", ignoreCase = true) -> {
                    val code = token.substring(2).toIntOrNull(16)
                    if (code != null && code in 1..0x10FFFF) String(Character.toChars(code)) else match.value
                }
                token.startsWith("#") -> {
                    val code = token.substring(1).toIntOrNull(10)
                    if (code != null && code in 1..0x10FFFF) String(Character.toChars(code)) else match.value
                }
                else -> match.value
            }
        }
    }

    /**
     * Parses a regular Steam Community HTML profile page (`https://steamcommunity.com/id/...`
     * or `https://steamcommunity.com/profiles/...`), extracting `g_rgProfileData` + `og:image`.
     * Works reliably even when Valve's legacy `?xml=1` endpoint is throttled or returns 503.
     */
    internal fun parseProfileHtml(html: String): ParsedSteamProfile? {
        if (html.isBlank()) return null
        // Detect Steam's "The specified profile could not be found." error page
        if (html.contains("profile could not be found", ignoreCase = true) ||
            html.contains("id=\"message\"", ignoreCase = true) && !html.contains("g_rgProfileData")
        ) {
            return null
        }

        val profileDataRegex = Regex("""g_rgProfileData\s*=\s*(\{[\s\S]*?\});""")
        val rawJson = profileDataRegex.find(html)?.groupValues?.getOrNull(1) ?: return null
        val obj = parseJsonObject(rawJson) ?: return null

        val id64 = (obj["steamid"] as? String)?.trim().orEmpty()
        if (id64.length < 15 || !id64.all { it.isDigit() }) return null

        val persona = (obj["personaname"] as? String)?.trim()?.takeIf { it.isNotBlank() }
            ?: "Steam Oyuncusu"
        val profileUrl = (obj["url"] as? String)?.trim()?.trimEnd('/')
            ?.takeIf { it.startsWith("http") }
            ?: "https://steamcommunity.com/profiles/$id64"

        val avatar = Regex("""<meta\s+property=["']og:image["']\s+content=["']([^"']+)["']""", RegexOption.IGNORE_CASE)
            .find(html)?.groupValues?.getOrNull(1)
            ?: Regex("""<div\s+class=["'][^"']*playerAvatarAutoSizeInner[^"']*["'][^>]*>[\s\S]*?<img[^>]+src=["']([^"']+)["']""", RegexOption.IGNORE_CASE)
                .find(html)?.groupValues?.getOrNull(1)
            ?: ""

        val isPrivateProfile = html.contains("profile_private_info", ignoreCase = true)

        return ParsedSteamProfile(
            steamId64 = id64,
            personaName = persona,
            avatarUrl = avatar,
            profileUrl = profileUrl,
            isPublic = !isPrivateProfile
        )
    }

    internal fun parseProfileXml(xml: String): ParsedSteamProfile? {
        if (xml.isBlank()) return null
        if (extractXmlTag(xml, "error") != null) return null

        val id64 = extractXmlTag(xml, "steamID64")?.trim().orEmpty()
        if (id64.length < 15 || !id64.all { it.isDigit() }) return null

        val persona = decodeHtmlEntitiesSinglePass(extractXmlTag(xml, "steamID")?.trim().orEmpty())
            .ifBlank { "Steam Oyuncusu" }
        val avatar = extractXmlTag(xml, "avatarFull")?.trim()
            ?: extractXmlTag(xml, "avatarMedium")?.trim()
            ?: ""
        val privacy = extractXmlTag(xml, "privacyState")?.trim()?.lowercase().orEmpty()
        val isPublic = privacy.isBlank() || privacy == "public"
        val customUrl = extractXmlTag(xml, "customURL")?.trim().orEmpty()
        val profileUrl = if (customUrl.isNotBlank()) {
            "https://steamcommunity.com/id/$customUrl"
        } else {
            "https://steamcommunity.com/profiles/$id64"
        }

        return ParsedSteamProfile(
            steamId64 = id64,
            personaName = persona,
            avatarUrl = avatar,
            profileUrl = profileUrl,
            isPublic = isPublic
        )
    }

    /**
     * Parses `https://steamcommunity.com/profiles/{id64}/games?tab=all&xml=1`.
     * Returns `null` if the XML explicitly signals an error/blocked response, or a list of games.
     */
    fun parseGamesXml(xml: String): List<SteamOwnedGame>? {
        if (xml.isBlank()) return null
        val errorTag = extractXmlTag(xml, "error")
        if (errorTag != null) return null

        val gameBlockRegex = Regex("<game>([\\s\\S]*?)</game>")
        val matches = gameBlockRegex.findAll(xml).toList()
        if (matches.isEmpty()) {
            return if (xml.contains("<games>") || xml.contains("<gamesList>")) emptyList() else null
        }

        val out = ArrayList<SteamOwnedGame>(matches.size)
        val seen = HashSet<Long>()
        for (match in matches) {
            val block = match.groupValues[1]
            val appId = extractXmlTag(block, "appID")?.trim()?.toLongOrNull() ?: continue
            if (appId <= 0L || !seen.add(appId)) continue
            val name = decodeHtmlEntitiesSinglePass(extractXmlTag(block, "name")?.trim().orEmpty())
            if (name.isBlank()) continue
            val hoursTotal = parseHoursStringToMinutes(extractXmlTag(block, "hoursOnRecord"))
            val hours2Weeks = parseHoursStringToMinutes(extractXmlTag(block, "hoursLast2Weeks"))
            out += SteamOwnedGame(
                appId = appId,
                name = name,
                playtimeMinutes = hoursTotal,
                playtime2WeeksMinutes = hours2Weeks
            )
        }
        return out
    }

    private val moshiMapAdapter = Moshi.Builder().build().adapter<Map<String, Any?>>(
        Types.newParameterizedType(Map::class.java, String::class.java, Any::class.java)
    ).lenient()

    private val moshiListAdapter = Moshi.Builder().build().adapter<List<Any?>>(
        Types.newParameterizedType(List::class.java, Any::class.java)
    ).lenient()

    internal fun parseJsonObject(raw: String): Map<String, Any?>? {
        val cleaned = raw.replace("\r", " ").replace("\n", " ").trim()
        return runCatching { moshiMapAdapter.fromJson(cleaned) }.getOrNull()
    }

    private fun parseJsonList(raw: String): List<Any?>? {
        val cleaned = raw.replace("\r", " ").replace("\n", " ").trim()
        return runCatching { moshiListAdapter.fromJson(cleaned) }.getOrNull()
    }

    private fun extractSteamGamesFromList(list: List<*>): List<SteamOwnedGame> {
        val out = ArrayList<SteamOwnedGame>(list.size)
        val seen = HashSet<Long>()
        for (elem in list) {
            val obj = elem as? Map<*, *> ?: continue
            val appId = anyToLong(obj["appid"])
            if (appId <= 0L || !seen.add(appId)) continue
            val name = (obj["name"] as? String)?.trim().orEmpty()
            if (name.isBlank()) continue
            val foreverMins = anyToLong(obj["playtime_forever"]).coerceAtLeast(0L)
            val twoWeeksMins = anyToLong(obj["playtime_2weeks"]).coerceAtLeast(0L)
            val lastPlayed = anyToLong(obj["rtime_last_played"]).coerceAtLeast(0L)
            out += SteamOwnedGame(
                appId = appId,
                name = name,
                playtimeMinutes = foreverMins,
                playtime2WeeksMinutes = twoWeeksMins,
                lastPlayedEpochSeconds = lastPlayed
            )
        }
        return out
    }

    private fun anyToLong(value: Any?): Long = when (value) {
        is Number -> value.toLong()
        is String -> value.trim().replace(",", "").toDoubleOrNull()?.roundToLong() ?: 0L
        else -> 0L
    }

    /**
     * Resiliently parses Steam's modern React `/games/?tab=all` HTML (`data-profile-gameslist`)
     * AND legacy `var rgGames = [...]` HTML, with single-pass HTML entity decoding and an
     * object-level regex fallback so a single odd game title can never break parsing.
     */
    internal fun inspectGamesHtml(html: String): HtmlGamesParseOutcome {
        if (html.isBlank()) return HtmlGamesParseOutcome.UnrecognizedHtml

        // 1. Extract data-profile-gameslist="..." OR data-profile-gameslist='...'
        val doubleQuoted = Regex("""data-profile-gameslist="([^"]+)"""").find(html)?.groupValues?.getOrNull(1)
        val singleQuoted = if (doubleQuoted == null) {
            Regex("""data-profile-gameslist='([^']+)'""").find(html)?.groupValues?.getOrNull(1)
        } else null
        val rawAttr = doubleQuoted ?: singleQuoted

        val jsonPayload = if (rawAttr != null) {
            decodeHtmlEntitiesSinglePass(rawAttr)
        } else {
            val legacyRegex = Regex("""var\s+rgGames\s*=\s*(\[[\s\S]*?]);""")
            val legacyArray = legacyRegex.find(html)?.groupValues?.getOrNull(1)
            if (legacyArray != null) """{"rgGames":$legacyArray}""" else null
        }

        if (jsonPayload != null) {
            val parsedList: List<*>? = when {
                jsonPayload.trimStart().startsWith("[") -> parseJsonList(jsonPayload)
                else -> {
                    val root = parseJsonObject(jsonPayload)
                    (root?.get("rgGames") as? List<*>) ?: (root?.get("games") as? List<*>)
                }
            }
            if (parsedList != null) {
                val games = extractSteamGamesFromList(parsedList)
                return if (games.isNotEmpty()) {
                    HtmlGamesParseOutcome.Games(games)
                } else {
                    HtmlGamesParseOutcome.ConfirmedEmptyOrPrivate
                }
            }

            // Object-level regex fallback if full JSON had an unexpected escaped character
            val regexFallback = extractGamesByRegexFallback(jsonPayload)
            if (regexFallback.isNotEmpty()) {
                return HtmlGamesParseOutcome.Games(regexFallback)
            }
            if (jsonPayload.contains("\"rgGames\":[]") || jsonPayload.contains("\"rgGames\": []")) {
                return HtmlGamesParseOutcome.ConfirmedEmptyOrPrivate
            }
        }

        if (html.contains("profile_private_info", ignoreCase = true) ||
            html.contains("This profile is private", ignoreCase = true) ||
            html.contains("gameslist_config", ignoreCase = true)
        ) {
            return HtmlGamesParseOutcome.ConfirmedEmptyOrPrivate
        }
        return HtmlGamesParseOutcome.UnrecognizedHtml
    }

    fun parseGamesFromHtml(html: String): List<SteamOwnedGame>? = when (val res = inspectGamesHtml(html)) {
        is HtmlGamesParseOutcome.Games -> res.list
        HtmlGamesParseOutcome.ConfirmedEmptyOrPrivate -> emptyList()
        HtmlGamesParseOutcome.UnrecognizedHtml -> null
    }

    /**
     * Last-resort fallback: extracts recently played games directly from the public profile
     * HTML page (`<div class="recent_game">`) when Steam temporarily throttles `/games/?tab=all`.
     */
    internal fun parseRecentGamesFromProfileHtml(html: String): List<SteamOwnedGame> {
        if (html.isBlank()) return emptyList()
        val blockRegex = Regex("""<div\s+class=["']recent_game["'][^>]*>([\s\S]*?)</div>\s*</div>\s*</div>""")
        val blocks = blockRegex.findAll(html).toList()
        if (blocks.isEmpty()) return emptyList()

        val out = ArrayList<SteamOwnedGame>(blocks.size)
        val seen = HashSet<Long>()
        val appLinkRegex = Regex("""store\.steampowered\.com/app/(\d+)[^>]*>([^<]+)<""", RegexOption.IGNORE_CASE)
        val hoursRegex = Regex("""([\d,.]+)\s*hrs\s+on\s+record""", RegexOption.IGNORE_CASE)

        for (match in blocks) {
            val block = match.groupValues[1]
            val appMatches = appLinkRegex.findAll(block).toList()
            val titleMatch = appMatches.firstOrNull { it.groupValues[2].trim().isNotBlank() } ?: continue
            val appId = titleMatch.groupValues[1].toLongOrNull() ?: continue
            if (appId <= 0L || !seen.add(appId)) continue
            val title = decodeHtmlEntitiesSinglePass(titleMatch.groupValues[2].trim())
            if (title.isBlank()) continue
            val hoursStr = hoursRegex.find(block)?.groupValues?.getOrNull(1)
            val mins = parseHoursStringToMinutes(hoursStr)
            out += SteamOwnedGame(
                appId = appId,
                name = title,
                playtimeMinutes = mins,
                playtime2WeeksMinutes = if (mins > 0L) 60L else 0L
            )
        }
        return out
    }

    private fun extractGamesByRegexFallback(jsonPayload: String): List<SteamOwnedGame> {
        val entryRegex = Regex(
            """"appid"\s*:\s*(\d+)\s*,\s*"name"\s*:\s*"((?:\\.|[^"\\])*)"[\s\S]{0,600}?"playtime_forever"\s*:\s*(\d+)"""
        )
        val out = ArrayList<SteamOwnedGame>()
        val seen = HashSet<Long>()
        for (m in entryRegex.findAll(jsonPayload)) {
            val appId = m.groupValues[1].toLongOrNull() ?: continue
            if (appId <= 0L || !seen.add(appId)) continue
            val rawName = m.groupValues[2]
                .replace("\\\"", "\"")
                .replace("\\\\", "\\")
                .replace("\\/", "/")
                .trim()
            if (rawName.isBlank()) continue
            val foreverMins = m.groupValues[3].toLongOrNull()?.coerceAtLeast(0L) ?: 0L
            out += SteamOwnedGame(
                appId = appId,
                name = rawName,
                playtimeMinutes = foreverMins,
                playtime2WeeksMinutes = 0L
            )
        }
        return out
    }

    /**
     * Parses official Steam Web API `IPlayerService/GetOwnedGames/v1` JSON response.
     */
    fun parseOwnedGamesWebApiJson(json: String): List<SteamOwnedGame>? {
        if (json.isBlank()) return null
        val root = parseJsonObject(json) ?: return null
        val response = root["response"] as? Map<*, *> ?: return null
        val arr = response["games"] as? List<*> ?: return emptyList()
        return extractSteamGamesFromList(arr)
    }

    internal fun parseHoursStringToMinutes(rawHours: String?): Long {
        if (rawHours.isNullOrBlank()) return 0L
        val normalized = rawHours.trim().replace(",", "")
        val hours = normalized.toDoubleOrNull() ?: return 0L
        if (hours <= 0.0) return 0L
        return (hours * 60.0).roundToLong().coerceIn(0L, 3_000_000L)
    }

    private fun extractXmlTag(xml: String, tagName: String): String? {
        val regex = Regex("<$tagName>([\\s\\S]*?)</$tagName>", RegexOption.IGNORE_CASE)
        val raw = regex.find(xml)?.groupValues?.getOrNull(1) ?: return null
        val trimmed = raw.trim()
        return if (trimmed.startsWith("<![CDATA[") && trimmed.endsWith("]]>")) {
            trimmed.removePrefix("<![CDATA[").removeSuffix("]]>")
        } else {
            trimmed
        }
    }
}

private data class HttpFetchResponse(
    val code: Int,
    val body: String?,
    val finalUrl: String,
    val errorMessage: String? = null
) {
    val isSuccess: Boolean get() = code in 200..299 && body != null
}

/**
 * Real Steam profile & owned game library synchronization client.
 *
 * Works immediately out-of-the-box with ZERO API key for any public Steam profile via
 * Steam Community HTML (`g_rgProfileData` + `#gameslist_config` `data-profile-gameslist`)
 * with XML and recent-games fallbacks, and automatically upgrades to the official Steam Web API
 * (`api.steampowered.com`) if `STEAM_API_KEY` is configured in AI Studio Secrets.
 */
class SteamLibraryClient(
    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(22, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()
) {
    private companion object {
        const val TAG = "SteamLibraryClient"
        const val DESKTOP_USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.0.0 Safari/537.36"
        const val STEAM_COOKIES = "Steam_Language=english; birthtime=0; mature_content=1; wants_mature_content=1"
        val STEAM_APP_URL_REGEX = Regex("""(?:steam/apps|store\.steampowered\.com/app)/(\d+)""")
    }

    private fun validSteamApiKey(): String? {
        val key = runCatching { BuildConfig.STEAM_API_KEY }.getOrDefault("").trim()
        return key.takeIf { it.isNotBlank() && !it.startsWith("YOUR_") && it.length >= 16 }
    }

    private fun buildCatalogAppIdIndex(catalog: List<MediaItem>): Map<Long, MediaItem> {
        val map = HashMap<Long, MediaItem>()
        catalog.filter { it.type == MediaType.GAME }.forEach { item ->
            val candidates = listOfNotNull(
                item.posterUrl,
                item.fallbackPosterUrl,
                item.externalUrl,
                item.posterKey
            )
            var foundId: Long? = Regex("^steam_game_(\\d+)$").find(item.id)?.groupValues?.getOrNull(1)?.toLongOrNull()
                ?: Regex("^steam_(\\d+)$").find(item.posterKey)?.groupValues?.getOrNull(1)?.toLongOrNull()

            if (foundId == null) {
                for (text in candidates) {
                    val match = STEAM_APP_URL_REGEX.find(text)?.groupValues?.getOrNull(1)?.toLongOrNull()
                    if (match != null) {
                        foundId = match
                        break
                    }
                }
            }
            if (foundId == null) {
                val steamLink = MediaLinksResolver.resolveLinks(item, com.example.ui.i18n.AppLanguage.EN)
                    .firstOrNull { it.platform == MediaPlatform.STEAM && it.isDirectPage }
                foundId = steamLink?.url?.let { STEAM_APP_URL_REGEX.find(it)?.groupValues?.getOrNull(1)?.toLongOrNull() }
            }
            if (foundId != null && !map.containsKey(foundId)) {
                map[foundId] = item
            }
        }
        return map
    }

    suspend fun fetchProfileAndGames(
        rawInput: String,
        existingCatalog: List<MediaItem> = CatalogData.allItems
    ): SteamFetchResult = withContext(Dispatchers.IO) {
        var query = SteamInputParser.parseInput(rawInput)
        if (query == SteamProfileQuery.Invalid) {
            return@withContext SteamFetchResult.NotFound
        }

        // Resolve Steam mobile share links (https://s.team/p/...) via redirect first
        if (query is SteamProfileQuery.ShareUrl) {
            val redirectResp = httpGet(query.url, preferHtml = true)
            val resolvedFromUrl = SteamInputParser.parseInput(redirectResp.finalUrl)
            if (resolvedFromUrl is SteamProfileQuery.SteamId64 || resolvedFromUrl is SteamProfileQuery.Vanity) {
                query = resolvedFromUrl
            } else if (redirectResp.isSuccess && redirectResp.body != null) {
                val parsed = SteamInputParser.parseProfileHtml(redirectResp.body)
                if (parsed != null) {
                    query = SteamProfileQuery.SteamId64(parsed.steamId64)
                }
            }
            if (query is SteamProfileQuery.ShareUrl) {
                return@withContext SteamFetchResult.NotFound
            }
        }

        val apiKey = validSteamApiKey()
        val catalogByAppId = buildCatalogAppIdIndex(existingCatalog)

        // Strategy 1: Official Steam Web API when STEAM_API_KEY is configured in Secrets
        if (apiKey != null) {
            val officialResult = fetchViaOfficialWebApi(apiKey, query, catalogByAppId)
            if (officialResult != null) {
                return@withContext officialResult
            }
        }

        // Strategy 2+: Zero-key Steam Community HTML-first + XML fallback pipeline
        val primaryResult = fetchViaSteamCommunity(query, catalogByAppId)
        // If user entered a numeric Friend Code that didn't resolve as SteamID64, retry as Vanity just in case
        if (primaryResult is SteamFetchResult.NotFound && query is SteamProfileQuery.FriendCode) {
            return@withContext fetchViaSteamCommunity(
                SteamProfileQuery.Vanity(query.code.toString()),
                catalogByAppId
            )
        }
        primaryResult
    }

    private suspend fun fetchViaOfficialWebApi(
        apiKey: String,
        query: SteamProfileQuery,
        catalogByAppId: Map<Long, MediaItem>
    ): SteamFetchResult? {
        return try {
            val steamId64 = when (query) {
                is SteamProfileQuery.SteamId64 -> query.id64
                is SteamProfileQuery.FriendCode -> query.steamId64
                is SteamProfileQuery.Vanity -> resolveVanityViaWebApi(apiKey, query.vanityName)
                    ?: return SteamFetchResult.NotFound
                else -> return SteamFetchResult.NotFound
            }

            val summaryUrl =
                "https://api.steampowered.com/ISteamUser/GetPlayerSummaries/v0002/?key=$apiKey&steamids=$steamId64"
            val summaryRespObj = httpGet(summaryUrl, preferHtml = false)
            if (!summaryRespObj.isSuccess) return null
            val summaryResp = SteamInputParser.parseJsonObject(summaryRespObj.body!!)?.get("response") as? Map<*, *>
            val players = summaryResp?.get("players") as? List<*>
            val playerObj = players?.firstOrNull() as? Map<*, *> ?: return SteamFetchResult.NotFound

            val personaName = (playerObj["personaname"] as? String)?.takeIf { it.isNotBlank() }
                ?: "Steam Oyuncusu"
            val avatarUrl = (playerObj["avatarfull"] as? String)
                ?: (playerObj["avatarmedium"] as? String)
                ?: ""
            val profileUrl = (playerObj["profileurl"] as? String)
                ?: "https://steamcommunity.com/profiles/$steamId64"
            val visibilityState = (playerObj["communityvisibilitystate"] as? Number)?.toInt() ?: 1

            val account = SteamLinkedAccount(
                steamId64 = steamId64,
                personaName = personaName,
                avatarUrl = avatarUrl,
                profileUrl = profileUrl,
                lastSyncedAtMs = System.currentTimeMillis()
            )
            if (visibilityState != 3) {
                return SteamFetchResult.PrivateProfile(account)
            }

            val gamesUrl =
                "https://api.steampowered.com/IPlayerService/GetOwnedGames/v0001/?key=$apiKey&steamid=$steamId64&include_appinfo=1&include_played_free_games=1&format=json"
            val gamesRespObj = httpGet(gamesUrl, preferHtml = false)
            if (!gamesRespObj.isSuccess) return null
            val rawGames = SteamInputParser.parseOwnedGamesWebApiJson(gamesRespObj.body!!) ?: return null
            if (rawGames.isEmpty()) {
                return SteamFetchResult.PrivateProfile(account)
            }
            val enriched = enrichAndSort(rawGames, catalogByAppId)
            SteamFetchResult.Success(
                account = account.copy(syncedGamesCount = enriched.size),
                games = enriched,
                viaOfficialApi = true
            )
        } catch (t: Throwable) {
            Log.w(TAG, "Official Steam Web API failed, falling back to Steam Community", t)
            null
        }
    }

    private fun resolveVanityViaWebApi(apiKey: String, vanity: String): String? {
        val encoded = URLEncoder.encode(vanity, "UTF-8")
        val url = "https://api.steampowered.com/ISteamUser/ResolveVanityURL/v0001/?key=$apiKey&vanityurl=$encoded"
        val respObj = httpGet(url, preferHtml = false)
        if (!respObj.isSuccess) return null
        val resp = SteamInputParser.parseJsonObject(respObj.body!!)?.get("response") as? Map<*, *> ?: return null
        return if (((resp["success"] as? Number)?.toInt() ?: 0) == 1) {
            (resp["steamid"] as? String)?.takeIf { it.isNotBlank() }
        } else {
            null
        }
    }

    private fun fetchViaSteamCommunity(
        query: SteamProfileQuery,
        catalogByAppId: Map<Long, MediaItem>
    ): SteamFetchResult {
        val profileHtmlUrl = when (query) {
            is SteamProfileQuery.SteamId64 -> "https://steamcommunity.com/profiles/${query.id64}/"
            is SteamProfileQuery.FriendCode -> "https://steamcommunity.com/profiles/${query.steamId64}/"
            is SteamProfileQuery.Vanity -> {
                val encoded = URLEncoder.encode(query.vanityName, "UTF-8")
                "https://steamcommunity.com/id/$encoded/"
            }
            else -> return SteamFetchResult.NotFound
        }

        // Step 1: Resolve Steam profile via HTML page first (most reliable; Valve throttles ?xml=1)
        val htmlProfileResp = httpGet(profileHtmlUrl, preferHtml = true)
        var parsedProfile: ParsedSteamProfile? = if (htmlProfileResp.isSuccess) {
            SteamInputParser.parseProfileHtml(htmlProfileResp.body!!)
        } else null

        // Step 1b: Backup via ?xml=1 if HTML profile didn't yield g_rgProfileData
        if (parsedProfile == null) {
            val xmlResp = httpGet("${profileHtmlUrl}?xml=1", preferHtml = false)
            if (xmlResp.isSuccess) {
                parsedProfile = SteamInputParser.parseProfileXml(xmlResp.body!!)
            } else if (!htmlProfileResp.isSuccess) {
                val errDetail = htmlProfileResp.errorMessage
                    ?: if (htmlProfileResp.code > 0) "Steam yanıt kodu: HTTP ${htmlProfileResp.code}" else "Steam sunucusuna ulaşılamadı."
                return SteamFetchResult.NetworkError(errDetail)
            }
        }

        if (parsedProfile == null) {
            return SteamFetchResult.NotFound
        }

        val account = SteamLinkedAccount(
            steamId64 = parsedProfile.steamId64,
            personaName = parsedProfile.personaName,
            avatarUrl = parsedProfile.avatarUrl,
            profileUrl = parsedProfile.profileUrl,
            lastSyncedAtMs = System.currentTimeMillis()
        )

        if (!parsedProfile.isPublic) {
            return SteamFetchResult.PrivateProfile(account)
        }

        // Step 2: Primary zero-key library fetch -> Desktop HTML /games/?tab=all
        val baseProfilePath = parsedProfile.profileUrl.trimEnd('/')
        val gamesHtmlCandidates = listOf(
            "https://steamcommunity.com/profiles/${parsedProfile.steamId64}/games/?tab=all",
            "$baseProfilePath/games/?tab=all"
        ).distinct()

        var confirmedEmptyOrPrivate = false
        var lastHttpFailure: String? = null

        for (gamesUrl in gamesHtmlCandidates) {
            val gamesResp = httpGet(gamesUrl, preferHtml = true)
            if (!gamesResp.isSuccess) {
                lastHttpFailure = gamesResp.errorMessage ?: "Steam kütüphane yanıtı: HTTP ${gamesResp.code}"
                continue
            }
            when (val outcome = SteamInputParser.inspectGamesHtml(gamesResp.body!!)) {
                is HtmlGamesParseOutcome.Games -> {
                    val enriched = enrichAndSort(outcome.list, catalogByAppId)
                    return SteamFetchResult.Success(
                        account = account.copy(syncedGamesCount = enriched.size),
                        games = enriched,
                        viaOfficialApi = false
                    )
                }
                HtmlGamesParseOutcome.ConfirmedEmptyOrPrivate -> {
                    confirmedEmptyOrPrivate = true
                }
                HtmlGamesParseOutcome.UnrecognizedHtml -> {
                    Log.w(TAG, "Unrecognized Steam games HTML layout from $gamesUrl")
                }
            }
        }

        // Step 3: Backup -> Steam Community XML games feed (?tab=all&xml=1)
        val gamesXmlUrl = "https://steamcommunity.com/profiles/${parsedProfile.steamId64}/games?tab=all&xml=1"
        val xmlGamesResp = httpGet(gamesXmlUrl, preferHtml = false)
        if (xmlGamesResp.isSuccess) {
            val xmlGames = SteamInputParser.parseGamesXml(xmlGamesResp.body!!)
            if (!xmlGames.isNullOrEmpty()) {
                val enriched = enrichAndSort(xmlGames, catalogByAppId)
                return SteamFetchResult.Success(
                    account = account.copy(syncedGamesCount = enriched.size),
                    games = enriched,
                    viaOfficialApi = false
                )
            }
        }

        // Step 4: Backup -> Recently played games from /games/?tab=recent or profile HTML
        val recentResp = httpGet("https://steamcommunity.com/profiles/${parsedProfile.steamId64}/games/?tab=recent", preferHtml = true)
        if (recentResp.isSuccess) {
            val recentOutcome = SteamInputParser.inspectGamesHtml(recentResp.body!!)
            if (recentOutcome is HtmlGamesParseOutcome.Games) {
                val enriched = enrichAndSort(recentOutcome.list, catalogByAppId)
                return SteamFetchResult.Success(
                    account = account.copy(syncedGamesCount = enriched.size),
                    games = enriched,
                    viaOfficialApi = false
                )
            }
        }

        if (htmlProfileResp.isSuccess && htmlProfileResp.body != null) {
            val profileRecentGames = SteamInputParser.parseRecentGamesFromProfileHtml(htmlProfileResp.body)
            if (profileRecentGames.isNotEmpty()) {
                val enriched = enrichAndSort(profileRecentGames, catalogByAppId)
                return SteamFetchResult.Success(
                    account = account.copy(syncedGamesCount = enriched.size),
                    games = enriched,
                    viaOfficialApi = false
                )
            }
        }

        // Honest error classification: only blame Privacy when Steam genuinely returned an empty/private games list
        if (confirmedEmptyOrPrivate) {
            return SteamFetchResult.PrivateProfile(account)
        }
        return SteamFetchResult.NetworkError(
            lastHttpFailure
                ?: "Steam kütüphane verisi şu an okunamadı. Birkaç saniye sonra tekrar dene veya Steam Web API anahtarı ekle."
        )
    }

    private fun enrichAndSort(
        games: List<SteamOwnedGame>,
        catalogByAppId: Map<Long, MediaItem>
    ): List<SteamOwnedGame> = games
        .map { g ->
            val match = catalogByAppId[g.appId]
            val (status, reason) = SteamInputParser.inferSmartStatus(
                appId = g.appId,
                name = g.name,
                playtimeMinutes = g.playtimeMinutes,
                playtime2WeeksMinutes = g.playtime2WeeksMinutes,
                lastPlayedEpochSeconds = g.lastPlayedEpochSeconds,
                catalogRuntimeMinutes = match?.defaultRuntimeMinutes
            )
            if (match != null) {
                g.copy(
                    matchedCatalogId = match.id,
                    posterUrl = match.posterUrl ?: g.posterUrl,
                    fallbackPosterUrl = match.fallbackPosterUrl ?: g.fallbackPosterUrl,
                    suggestedStatus = status,
                    suggestionReason = reason
                )
            } else {
                g.copy(suggestedStatus = status, suggestionReason = reason)
            }
        }
        .sortedWith(
            compareByDescending<SteamOwnedGame> { it.playtimeMinutes }
                .thenByDescending { it.playtime2WeeksMinutes }
                .thenBy { it.name.lowercase() }
        )

    private fun httpGet(url: String, preferHtml: Boolean): HttpFetchResponse {
        val acceptHeader = if (preferHtml) {
            "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,*/*;q=0.8"
        } else {
            "application/json, application/xml, text/xml;q=0.9, */*;q=0.8"
        }
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", DESKTOP_USER_AGENT)
            .header("Accept", acceptHeader)
            .header("Accept-Language", "en-US,en;q=0.9")
            .header("Cookie", STEAM_COOKIES)
            .build()
        return try {
            httpClient.newCall(request).execute().use { response ->
                val finalUrl = response.request.url.toString()
                if (!response.isSuccessful) {
                    Log.w(TAG, "HTTP ${response.code} for $url")
                    HttpFetchResponse(code = response.code, body = null, finalUrl = finalUrl)
                } else {
                    HttpFetchResponse(code = response.code, body = response.body?.string(), finalUrl = finalUrl)
                }
            }
        } catch (t: Throwable) {
            Log.w(TAG, "Network error for $url", t)
            HttpFetchResponse(
                code = 0,
                body = null,
                finalUrl = url,
                errorMessage = t.localizedMessage ?: "İnternet bağlantısı veya Steam sunucu hatası."
            )
        }
    }
}

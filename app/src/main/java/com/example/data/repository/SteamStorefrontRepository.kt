package com.example.data.repository

import com.example.data.db.GameDao
import com.example.data.model.Game
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

sealed class SteamSyncState {
    object Idle : SteamSyncState()
    data class Syncing(val current: Int, val total: Int, val currentGameName: String) : SteamSyncState()
    data class Success(val gamesUpdatedCount: Int, val message: String) : SteamSyncState()
    data class Error(val errorMessage: String) : SteamSyncState()
}

class SteamStorefrontRepository(private val gameDao: GameDao) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()

    private val _syncState = MutableStateFlow<SteamSyncState>(SteamSyncState.Idle)
    val syncState: StateFlow<SteamSyncState> = _syncState.asStateFlow()

    // Prioritized list of top Steam App IDs (Popular AAA & Competitive games)
    val prioritySteamAppIds = listOf(
        1091500, // Cyberpunk 2077
        1245620, // Elden Ring
        2358720, // Black Myth: Wukong
        1086940, // Baldur's Gate 3
        553850,  // Helldivers 2
        1716740, // Starfield
        1174180, // Red Dead Redemption 2
        292030,  // The Witcher 3: Wild Hunt
        730,     // Counter-Strike 2
        570,     // Dota 2
        271590,  // Grand Theft Auto V
        1172470, // Apex Legends
        578080,  // PUBG: BATTLEGROUNDS
        252490,  // Rust
        582010,  // Monster Hunter: World
        2246340, // Monster Hunter Wilds
        1623730, // Palworld
        990080,  // Hogwarts Legacy
        1938090, // Call of Duty / Warzone
        1599340, // God of War
        1151640, // Horizon Zero Dawn
        1817070, // Marvel's Spider-Man Remastered
        1085660, // Destiny 2
        1551360, // Forza Horizon 5
        105600,  // Terraria
        413150,  // Stardew Valley
        892970,  // Valheim
        2195250, // Warhammer 40,000: Space Marine 2
        550,     // Left 4 Dead 2
        230410,  // Warframe
        1145360, // Hades
        2877010, // Hades II
        221100,  // DayZ
        346110,  // ARK: Survival Evolved
        2370170, // ARK: Survival Ascended
        381210,  // Dead by Daylight
        108600,  // Project Zomboid
        489830,  // The Elder Scrolls V: Skyrim Special Edition
        1172620, // Sea of Thieves
        814380,  // Sekiro: Shadows Die Twice
        359550,  // Tom Clancy's Rainbow Six Siege
        281990,  // Stellaris
        289070,  // Sid Meier's Civilization VI
        1172380  // Star Wars Jedi: Survivor
    )

    companion object {
        private const val WORKER_CATALOG_URL = "https://gamesense-worker.pages.dev/api/steam-catalog.json"
        private const val FALLBACK_WORKER_URL = "https://raw.githubusercontent.com/gamesense-cache/steam-catalog/main/catalog.json"
    }

    suspend fun syncSteamStorefront(customAppIds: List<Int>? = null): Int = withContext(Dispatchers.IO) {
        _syncState.value = SteamSyncState.Syncing(0, 1, "Connecting to Cloud Worker Catalog Cache...")

        // 1. Primary path: Fetch cron-synced cached JSON from Cloud Worker (1 fast HTTP request, 0 rate limit risks)
        if (customAppIds.isNullOrEmpty()) {
            val workerGames = fetchServerWorkerCachedCatalog()
            if (workerGames.isNotEmpty()) {
                gameDao.insertAll(workerGames)
                val msg = "Synchronized ${workerGames.size} games from Cloud Worker catalog cache in <1s (0 Steam rate-limit hits)."
                _syncState.value = SteamSyncState.Success(workerGames.size, msg)
                return@withContext workerGames.size
            }
        }

        // 2. Fallback path for custom App IDs or when Worker endpoint is offline
        val appIdsToFetch = mutableListOf<Int>()
        val featuredIds = fetchFeaturedGameAppIds()
        appIdsToFetch.addAll(featuredIds)
        appIdsToFetch.addAll(customAppIds ?: prioritySteamAppIds)

        val uniqueAppIds = appIdsToFetch.distinct()
        val totalCount = uniqueAppIds.size
        var updatedCount = 0

        _syncState.value = SteamSyncState.Syncing(0, totalCount, "Initializing Direct Sync Fallback...")

        for ((index, appId) in uniqueAppIds.withIndex()) {
            try {
                _syncState.value = SteamSyncState.Syncing(index + 1, totalCount, "Syncing App ID: $appId")
                val updatedGame = fetchAndParseSteamAppDetails(appId)
                if (updatedGame != null) {
                    gameDao.insert(updatedGame)
                    updatedCount++
                    _syncState.value = SteamSyncState.Syncing(index + 1, totalCount, "Updated: ${updatedGame.title}")
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
            delay(350)
        }

        val message = "Successfully synchronized $updatedCount games with live Steam Storefront pricing & requirements."
        _syncState.value = SteamSyncState.Success(updatedCount, message)
        return@withContext updatedCount
    }

    private suspend fun fetchServerWorkerCachedCatalog(): List<Game> = withContext(Dispatchers.IO) {
        val urlsToTry = listOf(WORKER_CATALOG_URL, FALLBACK_WORKER_URL)
        for (url in urlsToTry) {
            try {
                val request = Request.Builder()
                    .url(url)
                    .header("User-Agent", "GameSense/1.0 (Android PC Hardware Estimator)")
                    .build()

                val response = client.newCall(request).execute()
                if (response.isSuccessful) {
                    val jsonStr = response.body?.string() ?: ""
                    if (jsonStr.startsWith("[")) {
                        val parsed = parseWorkerCatalogJson(jsonStr)
                        if (parsed.isNotEmpty()) return@withContext parsed
                    }
                }
            } catch (e: Exception) {
                // Ignore and try fallback URL or local generation
            }
        }
        return@withContext emptyList()
    }

    private suspend fun parseWorkerCatalogJson(jsonStr: String): List<Game> {
        val gamesList = mutableListOf<Game>()
        try {
            val array = org.json.JSONArray(jsonStr)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val appId = obj.optInt("steamAppId", 0)
                val title = obj.optString("title", "")
                if (title.isBlank()) continue

                val existingGame = if (appId > 0) gameDao.getGameBySteamAppId(appId) else gameDao.getGameByTitle(title)
                val gameId = existingGame?.id ?: if (appId > 0) "steam_$appId" else "game_$i"

                gamesList.add(
                    Game(
                        id = gameId,
                        title = title,
                        genre = obj.optString("genre", "Action / RPG"),
                        releaseYear = obj.optInt("releaseYear", 2024),
                        minGpuTier = obj.optInt("minGpuTier", 1),
                        minCpuTier = obj.optInt("minCpuTier", 1),
                        minRamGb = obj.optInt("minRamGb", 8),
                        recGpuTier = obj.optInt("recGpuTier", 2),
                        recCpuTier = obj.optInt("recCpuTier", 2),
                        recRamGb = obj.optInt("recRamGb", 16),
                        storageTypeReq = obj.optString("storageTypeReq", "SSD Recommended"),
                        minGpuName = obj.optString("minGpuName", "GTX 960 / RX 470"),
                        recGpuName = obj.optString("recGpuName", "RTX 2060 / RX 5600 XT"),
                        minCpuName = obj.optString("minCpuName", "Core i5-6600 / Ryzen 3 1200"),
                        recCpuName = obj.optString("recCpuName", "Core i7-8700 / Ryzen 5 3600"),
                        fpsRangeEstimateGreen = obj.optString("fpsRangeEstimateGreen", "60 - 85 FPS @ High"),
                        fpsRangeEstimateYellow = obj.optString("fpsRangeEstimateYellow", "40 - 55 FPS @ Medium"),
                        fpsRangeEstimateRed = obj.optString("fpsRangeEstimateRed", "< 28 FPS @ Low"),
                        tweakTips = obj.optString("tweakTips", "• Enable FSR or DLSS Super Resolution\n• Lower Shadow Quality"),
                        storeUrl = obj.optString("storeUrl", if (appId > 0) "https://store.steampowered.com/app/$appId/" else ""),
                        bannerColorHex = existingGame?.bannerColorHex ?: obj.optString("bannerColorHex", "#1E293B"),
                        steamAppId = if (appId > 0) appId else null,
                        priceFormatted = obj.optString("priceFormatted", "$59.99"),
                        initialPriceFormatted = if (obj.has("initialPriceFormatted") && !obj.isNull("initialPriceFormatted")) obj.optString("initialPriceFormatted") else null,
                        discountPercent = obj.optInt("discountPercent", 0),
                        isFree = obj.optBoolean("isFree", false),
                        headerImage = obj.optString("headerImage", ""),
                        capsuleImage = obj.optString("capsuleImage", ""),
                        minOs = obj.optString("minOs", "Windows 10 64-bit"),
                        recOs = obj.optString("recOs", "Windows 11 64-bit"),
                        minStorage = obj.optString("minStorage", "50 GB"),
                        recStorage = obj.optString("recStorage", "50 GB SSD")
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return gamesList
    }

    private fun fetchFeaturedGameAppIds(): List<Int> {
        val result = mutableListOf<Int>()
        try {
            val request = Request.Builder()
                .url("https://store.steampowered.com/api/featured/")
                .build()

            val response = client.newCall(request).execute()
            if (response.isSuccessful) {
                val respStr = response.body?.string() ?: ""
                val jsonObj = JSONObject(respStr)
                val featuredWin = jsonObj.optJSONArray("featured_win")
                if (featuredWin != null) {
                    for (i in 0 until featuredWin.length()) {
                        val item = featuredWin.getJSONObject(i)
                        val id = item.optInt("id", 0)
                        val type = item.optInt("type", 0)
                        if (id > 0 && type == 0) { // type 0 is game
                            result.add(id)
                        }
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return result
    }

    suspend fun fetchAndParseSteamAppDetails(appId: Int): Game? = withContext(Dispatchers.IO) {
        val url = "https://store.steampowered.com/api/appdetails?appids=$appId&cc=us&l=en"
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "GameSense/1.0 (Android PC Hardware Estimator)")
            .build()

        try {
            val response = client.newCall(request).execute()
            if (!response.isSuccessful) return@withContext null

            val jsonStr = response.body?.string() ?: return@withContext null
            val rootObj = JSONObject(jsonStr)
            val appObj = rootObj.optJSONObject(appId.toString()) ?: return@withContext null

            val success = appObj.optBoolean("success", false)
            if (!success) return@withContext null

            val dataObj = appObj.optJSONObject("data") ?: return@withContext null

            // REQUIREMENT 7: Skip non-games (e.g. software, DLC, soundtracks)
            val type = dataObj.optString("type", "")
            if (type != "game") return@withContext null

            val title = dataObj.optString("name", "")
            if (title.isBlank()) return@withContext null

            // REQUIREMENT 2: Pricing, discount, images
            val isFree = dataObj.optBoolean("is_free", false)
            var priceFormatted = "Free to Play"
            var initialPriceFormatted: String? = null
            var discountPercent = 0

            if (!isFree) {
                val priceObj = dataObj.optJSONObject("price_overview")
                if (priceObj != null) {
                    priceFormatted = priceObj.optString("final_formatted", "$0.00")
                    discountPercent = priceObj.optInt("discount_percent", 0)
                    if (discountPercent > 0) {
                        initialPriceFormatted = priceObj.optString("initial_formatted", null)
                    }
                } else {
                    priceFormatted = "Buy on Steam"
                }
            }

            val headerImage = dataObj.optString("header_image", "")
            val capsuleImage = dataObj.optString("capsule_image", "")

            // REQUIREMENT 2 & 3: pc_requirements parsing
            val pcReqObj = dataObj.optJSONObject("pc_requirements")
            if (pcReqObj == null) {
                // If pc_requirements is completely missing or empty array, skip entry as invalid
                return@withContext null
            }

            val rawMinReqHtml = pcReqObj.optString("minimum", "")
            val rawRecReqHtml = pcReqObj.optString("recommended", "")

            val minParsed = SteamRequirementsParser.parse(rawMinReqHtml, defaultRam = 8)
            val recParsed = SteamRequirementsParser.parse(rawRecReqHtml, defaultRam = 16)

            // Extract Release Year
            val releaseDateObj = dataObj.optJSONObject("release_date")
            val releaseDateStr = releaseDateObj?.optString("date", "") ?: ""
            val yearMatch = Regex("\\b(20\\d{2}|19\\d{2})\\b").find(releaseDateStr)?.value
            val releaseYear = yearMatch?.toIntOrNull() ?: 2024

            // Extract Genre
            val genresArr = dataObj.optJSONArray("genres")
            val genreNames = mutableListOf<String>()
            if (genresArr != null) {
                for (i in 0 until genresArr.length()) {
                    val gName = genresArr.getJSONObject(i).optString("description", "")
                    if (gName.isNotBlank()) genreNames.add(gName)
                }
            }
            val genreStr = if (genreNames.isNotEmpty()) genreNames.joinToString(" / ") else "Action / RPG"

            val storeUrl = "https://store.steampowered.com/app/$appId/"

            // Check if game already exists in database (matching steamAppId or Title)
            val existingGame = gameDao.getGameBySteamAppId(appId) ?: gameDao.getGameByTitle(title)

            val gameId = existingGame?.id ?: "steam_$appId"

            // Estimate FPS strings if missing
            val greenFps = existingGame?.fpsRangeEstimateGreen ?: "${if (recParsed.gpuTier >= 4) "75 - 110" else "60 - 85"} FPS @ High/Ultra (1080p/1440p)"
            val yellowFps = existingGame?.fpsRangeEstimateYellow ?: "40 - 55 FPS @ Medium 1080p (FSR/DLSS)"
            val redFps = existingGame?.fpsRangeEstimateRed ?: "< 28 FPS @ Low Settings"

            val tips = existingGame?.tweakTips ?: "• Enable FSR or DLSS Super Resolution for +20-30% higher FPS\n• Lower Shadow Quality and Volumetric Lighting to Medium\n• Ensure game is installed on an SSD for smooth asset streaming"

            val storageReqString = if (minParsed.isSsdRequired || recParsed.isSsdRequired) "SSD Required" else "SSD Recommended"

            return@withContext Game(
                id = gameId,
                title = title,
                genre = genreStr,
                releaseYear = releaseYear,
                minGpuTier = minParsed.gpuTier,
                minCpuTier = minParsed.cpuTier,
                minRamGb = minParsed.ramGb,
                recGpuTier = recParsed.gpuTier,
                recCpuTier = recParsed.cpuTier,
                recRamGb = recParsed.ramGb,
                storageTypeReq = storageReqString,
                minGpuName = minParsed.gpuName,
                recGpuName = recParsed.gpuName,
                minCpuName = minParsed.cpuName,
                recCpuName = recParsed.cpuName,
                fpsRangeEstimateGreen = greenFps,
                fpsRangeEstimateYellow = yellowFps,
                fpsRangeEstimateRed = redFps,
                tweakTips = tips,
                storeUrl = storeUrl,
                bannerColorHex = existingGame?.bannerColorHex ?: "#1E293B",
                steamAppId = appId,
                priceFormatted = priceFormatted,
                initialPriceFormatted = initialPriceFormatted,
                discountPercent = discountPercent,
                isFree = isFree,
                headerImage = headerImage,
                capsuleImage = capsuleImage,
                minOs = minParsed.os,
                recOs = recParsed.os,
                minStorage = minParsed.storage,
                recStorage = recParsed.storage
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}

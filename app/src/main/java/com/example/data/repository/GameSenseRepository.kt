package com.example.data.repository

import com.example.data.db.GameSenseDatabase
import com.example.data.model.CompatibilityCheck
import com.example.data.model.DefaultGamesCatalog
import com.example.data.model.DefaultKnownErrors
import com.example.data.model.DeviceProfile
import com.example.data.model.Game
import com.example.data.model.HardwareCatalog
import com.example.data.model.hasCompleteSpecs
import com.example.data.model.KnownError
import com.example.data.model.ScanHistoryItem
import com.example.data.model.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

sealed class UsernameUpdateResult {
    object Success : UsernameUpdateResult()
    data class Taken(val suggestions: List<String>) : UsernameUpdateResult()
    data class Error(val message: String) : UsernameUpdateResult()
}

class GameSenseRepository(private val db: GameSenseDatabase) {

    val steamStorefrontRepo = SteamStorefrontRepository(db.gameDao())

    val activeUserFlow: Flow<User?> = db.userDao().getActiveUserFlow()
    val deviceProfileFlow: Flow<DeviceProfile?> = db.deviceProfileDao().getProfileFlow()
    val allGamesFlow: Flow<List<Game>> = db.gameDao().getAllGamesFlow()
    val scanHistoryFlow: Flow<List<ScanHistoryItem>> = db.scanHistoryDao().getAllScans()
    val compatibilityHistoryFlow: Flow<List<CompatibilityCheck>> = db.compatibilityDao().getAllChecksFlow()

    suspend fun syncSteamData(appIds: List<Int>? = null): Int {
        return steamStorefrontRepo.syncSteamStorefront(appIds)
    }

    suspend fun ensureDatabaseInitialized() = withContext(Dispatchers.IO) {
        // Ensure default guest user exists in users table with isLoggedIn = false
        var guestUser = db.userDao().getUserById("user_guest_001")
        if (guestUser == null) {
            guestUser = User(
                id = "user_guest_001",
                googleId = "",
                email = "",
                displayName = "Guest Gamer",
                username = "gamer_001",
                friendId = "#GS-7891",
                avatarUrl = "",
                isLoggedIn = false
            )
            db.userDao().insertUser(guestUser)
        }

        val activeUser = db.userDao().getActiveUser()
        val targetUserId = activeUser?.id ?: guestUser.id

        // Initialize default profile linked to active or guest user if none exists
        if (db.deviceProfileDao().getProfile() == null) {
            db.deviceProfileDao().saveProfile(DeviceProfile(id = 1, userId = targetUserId, isSetupComplete = false))
        }

        // Initialize or sync default games catalog into Room
        db.gameDao().insertAll(DefaultGamesCatalog.catalog)

        // Initialize default known errors if empty
        if (db.knownErrorDao().getCount() == 0) {
            db.knownErrorDao().insertAll(DefaultKnownErrors.catalog)
        }
    }

    suspend fun processGoogleSignIn(
        googleId: String,
        email: String,
        displayName: String,
        avatarUrl: String
    ): User = withContext(Dispatchers.IO) {
        db.userDao().clearActiveSessions()
        val existingUser = db.userDao().getUserByGoogleId(googleId)
            ?: db.userDao().getUserByEmail(email)

        val user = if (existingUser != null) {
            existingUser.copy(
                email = email.ifBlank { existingUser.email },
                displayName = displayName.ifBlank { existingUser.displayName },
                avatarUrl = avatarUrl.ifBlank { existingUser.avatarUrl },
                isLoggedIn = true
            )
        } else {
            val newUserId = "usr_${System.currentTimeMillis()}"
            val friendId = generateUniqueFriendId()
            val username = generateUniqueUsername(displayName.ifBlank { email.substringBefore("@") })
            User(
                id = newUserId,
                googleId = googleId,
                email = email,
                displayName = displayName.ifBlank { "Gamer" },
                username = username,
                friendId = friendId,
                avatarUrl = avatarUrl,
                isLoggedIn = true
            )
        }

        db.userDao().insertUser(user)

        // Restore existing profile for signed in user or link current profile cleanly
        val userProfile = db.deviceProfileDao().getProfileForUser(user.id)
            ?: db.deviceProfileDao().getProfile()
            ?: DeviceProfile()
        val updatedProfile = userProfile.copy(id = 1, userId = user.id)
        db.deviceProfileDao().saveProfile(updatedProfile)

        user
    }

    suspend fun generateUniqueFriendId(): String {
        var friendId = ""
        do {
            val randomNum = (1000..9999).random()
            friendId = "#GS-$randomNum"
        } while (db.userDao().checkFriendIdExists(friendId) > 0)
        return friendId
    }

    suspend fun generateUniqueUsername(baseName: String): String {
        val cleaned = baseName.lowercase()
            .replace(Regex("[^a-z0-9_]"), "_")
            .trim('_')
            .ifBlank { "gamer" }
        var username = cleaned
        var counter = 1
        while (db.userDao().checkUsernameExists(username, "") > 0) {
            username = "${cleaned}_$counter"
            counter++
        }
        return username
    }

    suspend fun updateUsername(userId: String, newUsername: String): UsernameUpdateResult = withContext(Dispatchers.IO) {
        val trimmed = newUsername.trim()
        if (trimmed.length < 3) {
            return@withContext UsernameUpdateResult.Error("Username must be at least 3 characters long")
        }
        val isTaken = db.userDao().checkUsernameExists(trimmed, userId) > 0
        if (isTaken) {
            val suggestions = listOf(
                "${trimmed}_${(10..99).random()}",
                "${trimmed}_rig",
                "${trimmed}_pro"
            )
            return@withContext UsernameUpdateResult.Taken(suggestions)
        }

        val user = db.userDao().getUserById(userId)
            ?: return@withContext UsernameUpdateResult.Error("User not found")

        val updatedUser = user.copy(username = trimmed)
        db.userDao().updateUser(updatedUser)
        UsernameUpdateResult.Success
    }

    suspend fun logout() = withContext(Dispatchers.IO) {
        db.userDao().clearActiveSessions()
        var guestUser = db.userDao().getUserById("user_guest_001")
        if (guestUser == null) {
            guestUser = User(
                id = "user_guest_001",
                googleId = "",
                email = "",
                displayName = "Guest Gamer",
                username = "gamer_001",
                friendId = "#GS-7891",
                avatarUrl = "",
                isLoggedIn = false
            )
            db.userDao().insertUser(guestUser)
        } else {
            db.userDao().setLoggedIn("user_guest_001", false)
        }
        val currentProfile = db.deviceProfileDao().getProfile() ?: DeviceProfile()
        db.deviceProfileDao().saveProfile(currentProfile.copy(userId = guestUser.id))
    }

    suspend fun saveDeviceProfile(profile: DeviceProfile) = withContext(Dispatchers.IO) {
        var activeUser = db.userDao().getActiveUser()
        if (activeUser == null) {
            var guestUser = db.userDao().getUserById("user_guest_001")
            if (guestUser == null) {
                guestUser = User(
                    id = "user_guest_001",
                    googleId = "",
                    email = "",
                    displayName = "Guest Gamer",
                    username = "gamer_001",
                    friendId = "#GS-7891",
                    avatarUrl = "",
                    isLoggedIn = false
                )
                db.userDao().insertUser(guestUser)
            }
            activeUser = guestUser
        }

        val targetUserId = if (db.userDao().getUserById(profile.userId) != null) {
            profile.userId
        } else {
            activeUser.id
        }

        db.deviceProfileDao().saveProfile(profile.copy(userId = targetUserId, isSetupComplete = true))
    }

    suspend fun getDeviceProfile(): DeviceProfile {
        return withContext(Dispatchers.IO) {
            db.deviceProfileDao().getProfile() ?: DeviceProfile()
        }
    }

    suspend fun searchGames(query: String): List<Game> = withContext(Dispatchers.IO) {
        if (query.isBlank()) {
            db.gameDao().getAllGames()
        } else {
            db.gameDao().searchGames(query)
        }
    }

    suspend fun getGameById(id: String): Game? = withContext(Dispatchers.IO) {
        db.gameDao().getGameById(id)
    }

    // --- COMPATIBILITY PREDICTION ENGINE ---
    suspend fun checkCompatibility(
        game: Game,
        autoDetectHardware: Boolean = true,
        highFpsEstimationMode: Boolean = true
    ): CompatibilityCheck = withContext(Dispatchers.IO) {
        val profile = getDeviceProfile()

        // 1. Validation check: confirm user has entered/selected device specs (CPU, GPU, RAM) before calling AI
        if (!profile.hasCompleteSpecs()) {
            val rawJson = org.json.JSONObject().apply {
                put("reasoning", "Insufficient hardware specs provided. Please configure your CPU, GPU, and RAM specs in your profile.")
                put("estimated_fps_range", "insufficient data")
                put("resolution", "1080p")
                put("quality_preset", "N/A")
                put("bottleneck", "Missing Specs")
                put("confidence", "Low")
                put("notes", "Hardware specs incomplete.")
            }.toString(2)

            return@withContext CompatibilityCheck(
                gameId = game.id,
                gameTitle = game.title,
                resultTier = "YELLOW",
                estimatedFpsText = "Insufficient Data (Specs Required)",
                summaryAdvice = "Device specs (CPU, GPU, RAM) are missing or incomplete. Select or add your hardware specs in your Rig profile to calculate FPS.",
                gpuCheckStatus = "FAIL",
                cpuCheckStatus = "FAIL",
                ramCheckStatus = "FAIL",
                reasoning = "Insufficient hardware specs provided. Please configure your CPU, GPU, and RAM specs in your profile.",
                resolution = "1080p",
                qualityPreset = "N/A",
                bottleneck = "Missing Specs",
                confidence = "Low",
                notes = "Hardware specs incomplete.",
                rawAnalysisJson = rawJson
            )
        }

        // 2. Try AI Estimation first if online/key available
        val aiEstimate = GeminiApiService.predictGameCompatibilityWithAi(
            gameTitle = game.title,
            gameGenre = game.genre,
            minGpu = game.minGpuName,
            minCpu = game.minCpuName,
            minRamGb = game.minRamGb,
            recGpu = game.recGpuName,
            recCpu = game.recCpuName,
            recRamGb = game.recRamGb,
            userProfile = profile
        )

        // 2. Fall back to local estimation engine
        val estimate = aiEstimate ?: GameSenseEstimationEngine.estimatePerformance(
            game = game,
            userProfile = profile,
            autoDetectHardware = autoDetectHardware,
            highFpsEstimationMode = highFpsEstimationMode
        )

        // Build structured JSON string as requested
        val rawJson = org.json.JSONObject().apply {
            put("reasoning", estimate.reasoning)
            put("estimated_fps_range", estimate.estimatedFpsRange)
            put("resolution", estimate.resolution)
            put("quality_preset", estimate.qualityPreset)
            put("bottleneck", estimate.bottleneck)
            put("confidence", estimate.confidence)
            put("notes", estimate.notes)
        }.toString(2)

        val userGpuTier = evaluateGpuTier(profile.gpu)
        val userCpuTier = evaluateCpuTier(profile.cpu)
        val userRam = profile.ramGb

        val gpuPass = userGpuTier >= game.recGpuTier
        val gpuWarn = userGpuTier >= game.minGpuTier
        val cpuPass = userCpuTier >= game.recCpuTier
        val cpuWarn = userCpuTier >= game.minCpuTier
        val ramPass = userRam >= game.recRamGb
        val ramWarn = userRam >= game.minRamGb

        val gpuStatus = if (gpuPass) "PASS" else if (gpuWarn) "WARN" else "FAIL"
        val cpuStatus = if (cpuPass) "PASS" else if (cpuWarn) "WARN" else "FAIL"
        val ramStatus = if (ramPass) "PASS" else if (ramWarn) "WARN" else "FAIL"

        val overallTier = when {
            estimate.qualityPreset.contains("Ultra") || estimate.qualityPreset.contains("High") -> "GREEN"
            estimate.qualityPreset.contains("Medium") || estimate.qualityPreset.contains("Low (FSR") -> "YELLOW"
            else -> "RED"
        }

        val formattedFpsText = "${estimate.estimatedFpsRange} FPS @ ${estimate.resolution} (${estimate.qualityPreset})"

        val checkResult = CompatibilityCheck(
            gameId = game.id,
            gameTitle = game.title,
            resultTier = overallTier,
            estimatedFpsText = formattedFpsText,
            summaryAdvice = estimate.reasoning,
            gpuCheckStatus = gpuStatus,
            cpuCheckStatus = cpuStatus,
            ramCheckStatus = ramStatus,
            reasoning = estimate.reasoning,
            resolution = estimate.resolution,
            qualityPreset = estimate.qualityPreset,
            bottleneck = estimate.bottleneck,
            confidence = estimate.confidence,
            notes = estimate.notes,
            rawAnalysisJson = rawJson
        )

        db.compatibilityDao().insertCheck(checkResult)
        checkResult
    }

    // --- OCR & ERROR DIAGNOSIS ENGINE ---
    suspend fun processOcrScan(rawOcrText: String): ScanHistoryItem = withContext(Dispatchers.IO) {
        val userProfile = getDeviceProfile()

        // 1. Check local known error catalog first (<0.1s fast match)
        val knownMatch = findLocalKnownError(rawOcrText)

        if (knownMatch != null) {
            val item = ScanHistoryItem(
                rawOcrText = rawOcrText,
                errorSignature = knownMatch.errorSignature,
                explanation = knownMatch.explanation,
                stepsRaw = knownMatch.fixSteps,
                sourceLinksRaw = knownMatch.sourceLinks,
                isAiGenerated = false
            )
            val id = db.scanHistoryDao().insertScan(item)
            return@withContext item.copy(id = id)
        }

        // 2. Try Gemini AI API if no exact local match
        val aiResult = GeminiApiService.analyzeErrorWithAi(rawOcrText, userProfile)

        val finalSignature: String
        val finalExplanation: String
        val finalSteps: String
        val finalSources: String
        val isAi: Boolean

        if (aiResult != null) {
            finalSignature = aiResult.errorSignature
            finalExplanation = aiResult.explanation
            finalSteps = aiResult.steps.joinToString("\n")
            finalSources = aiResult.sourceLinks.joinToString("||") { "${it.first}|${it.second}" }
            isAi = true
        } else {
            // Fallback generic diagnostic if offline & no exact match
            finalSignature = "Unrecognized Game Crash or Exception"
            finalExplanation = "This error code was not found in the instant local database and AI cloud lookup was unavailable. Common causes include corrupted DirectX shaders, missing C++ runtimes, or driver timeouts."
            finalSteps = "1. Verify integrity of game files via Steam / Epic Games launcher.\n2. Update GPU graphics drivers to the latest version.\n3. Run the game as Administrator.\n4. Install Microsoft Visual C++ All-in-One Redistributable package."
            finalSources = "Steam Support Center|https://help.steampowered.com||Reddit PC Gaming Help|https://www.reddit.com/r/pcgaming"
            isAi = false
        }

        val scanItem = ScanHistoryItem(
            rawOcrText = rawOcrText,
            errorSignature = finalSignature,
            explanation = finalExplanation,
            stepsRaw = finalSteps,
            sourceLinksRaw = finalSources,
            isAiGenerated = isAi
        )

        val newId = db.scanHistoryDao().insertScan(scanItem)
        scanItem.copy(id = newId)
    }

    suspend fun rateScanHelpful(scanId: Long, helpful: Boolean) = withContext(Dispatchers.IO) {
        db.scanHistoryDao().updateRating(scanId, helpful)
    }

    suspend fun deleteScan(scanId: Long) = withContext(Dispatchers.IO) {
        db.scanHistoryDao().deleteScan(scanId)
    }

    suspend fun clearHistory() = withContext(Dispatchers.IO) {
        db.scanHistoryDao().clearAll()
        db.compatibilityDao().clearAll()
    }

    private suspend fun findLocalKnownError(rawText: String): KnownError? {
        val lowerText = rawText.lowercase()
        val allErrors = db.knownErrorDao().getAllKnownErrors()

        return allErrors.firstOrNull { err ->
            val keywords = err.keywords.lowercase().split(" ")
            // If 2 or more key keywords match, return this error
            val matches = keywords.count { kw -> kw.length >= 4 && lowerText.contains(kw) }
            matches >= 2 || lowerText.contains(err.errorSignature.lowercase())
        }
    }

    private fun evaluateGpuTier(gpuName: String): Int {
        val lower = gpuName.lowercase()
        if (HardwareCatalog.isIntegratedGpu(gpuName)) {
            return 1
        }
        return when {
            lower.contains("4090") || lower.contains("4080") || lower.contains("5090") || lower.contains("5080") || lower.contains("7900 xtx") || lower.contains("7900 xt") -> 5
            lower.contains("4070") || lower.contains("3080") || lower.contains("3090") || lower.contains("6800") || lower.contains("7800") || lower.contains("7900 gre") || lower.contains("5070") -> 4
            lower.contains("4060") || lower.contains("3070") || lower.contains("3060") || lower.contains("6700") || lower.contains("6600") || lower.contains("7600") || lower.contains("2070") || lower.contains("2080") || lower.contains("arc b580") || lower.contains("arc a770") -> 3
            lower.contains("3050") || lower.contains("2060") || lower.contains("1660") || lower.contains("1650") || lower.contains("1060") || lower.contains("1070") || lower.contains("580") || lower.contains("570") || lower.contains("custom apu") || lower.contains("steam deck") || lower.contains("z1 extreme") -> 2
            else -> 1
        }
    }

    private fun evaluateCpuTier(cpuName: String): Int {
        val lower = cpuName.lowercase()
        return when {
            lower.contains("9800x3d") || lower.contains("7800x3d") || lower.contains("7950x3d") || lower.contains("14900") || lower.contains("13900") || lower.contains("9950x") || lower.contains("285k") || lower.contains("265k") -> 5
            lower.contains("14700") || lower.contains("13700") || lower.contains("12900") || lower.contains("12700") || lower.contains("9700x") || lower.contains("7900") || lower.contains("7700") || lower.contains("5800x3d") || lower.contains("5700x3d") || lower.contains("8700g") || lower.contains("snapdragon x elite") || lower.contains("m4 pro") || lower.contains("m4") -> 4
            lower.contains("14600") || lower.contains("14500") || lower.contains("14400") || lower.contains("13600") || lower.contains("13500") || lower.contains("13400") || lower.contains("12600") || lower.contains("12400") || lower.contains("11900") || lower.contains("10900") || lower.contains("7600") || lower.contains("5800x") || lower.contains("5700x") || lower.contains("5600") || lower.contains("3900") || lower.contains("3700") -> 3
            lower.contains("14100") || lower.contains("13100") || lower.contains("12100") || lower.contains("11400") || lower.contains("10400") || lower.contains("9400") || lower.contains("8400") || lower.contains("3600") || lower.contains("3300") || lower.contains("2700") || lower.contains("2600") || lower.contains("1600") || lower.contains("4790") || lower.contains("3770") -> 2
            else -> 1
        }
    }
}

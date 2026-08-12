package com.example.data.repository

import com.example.BuildConfig
import com.example.data.model.DeviceProfile
import com.example.data.model.hasCompleteSpecs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class AiFixResult(
    val errorSignature: String,
    val explanation: String,
    val steps: List<String>,
    val sourceLinks: List<Pair<String, String>>
)

data class PerformanceEstimateResult(
    val reasoning: String,
    val estimatedFpsRange: String,
    val resolution: String,
    val qualityPreset: String,
    val bottleneck: String,
    val confidence: String,
    val notes: String
)

object GeminiApiService {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    suspend fun predictGameCompatibilityWithAi(
        gameTitle: String,
        gameGenre: String,
        minGpu: String,
        minCpu: String,
        minRamGb: Int,
        recGpu: String,
        recCpu: String,
        recRamGb: Int,
        userProfile: DeviceProfile
    ): PerformanceEstimateResult? = withContext(Dispatchers.IO) {
        if (!userProfile.hasCompleteSpecs()) {
            return@withContext PerformanceEstimateResult(
                reasoning = "Insufficient hardware specs provided. Please configure your CPU, GPU, and RAM specs in your profile.",
                estimatedFpsRange = "insufficient data",
                resolution = "1080p",
                qualityPreset = "N/A",
                bottleneck = "Missing Specs",
                confidence = "Low",
                notes = "Hardware specs incomplete."
            )
        }

        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext null
        }

        val prompt = """
            You are GameSense AI, a world-class hardware benchmarking & game performance analyst.
            Analyze game compatibility and estimate performance for this setup:

            GAME:
            - Title: $gameTitle ($gameGenre)
            - Min Requirements: GPU=$minGpu, CPU=$minCpu, RAM=${minRamGb}GB
            - Rec Requirements: GPU=$recGpu, CPU=$recCpu, RAM=${recRamGb}GB

            USER HARDWARE:
            - GPU: ${userProfile.gpu}
            - CPU: ${userProfile.cpu}
            - RAM: ${userProfile.ramGb} GB
            - OS: ${userProfile.os}

            ANALYSIS INSTRUCTIONS & CRITICAL MANDATE:
            1. CRITICAL MANDATE: You MUST ONLY provide a numeric FPS estimate (e.g. '60-75') if concrete, valid CPU, GPU, and RAM values are provided under USER HARDWARE.
            2. If ANY of CPU, GPU, or RAM in USER HARDWARE is missing, empty, blank, 'Unknown', 'Unset', 'N/A', 'None', or contains placeholder/zero values, DO NOT guess or estimate a number. You MUST set "estimated_fps_range" to "insufficient data" and "reasoning" to "Insufficient hardware specs provided. Please configure your CPU, GPU, and RAM specs in your profile."
            3. Draw on full knowledge of GPU/CPU hardware — including desktop, laptop/mobile variants (which have lower TDP/power limits), older generations (GTX 900/1000/1600, RX 400/500/5000), budget cards, regional variants, and integrated APUs (Radeon 780M, Iris Xe, Steam Deck, ROG Ally).
            4. If exact hardware isn't directly in standard benchmark databases, reason by comparing it to similar known cards (by specs, architecture, generation, CUDA/Stream Cores, TFLOPS).
            5. Factor in:
               - VRAM capacity vs target resolution requirements (flag if VRAM is a bottleneck).
               - CPU single/multi-core performance for CPU-heavy titles.
               - RAM capacity/speed if below recommended.
               - Game engine architecture quirks (e.g. Ray-Tracing, UE5 Lumen, DX12 Ultimate).
            6. INTERNAL SELF-CHECK STEP (CRITICAL): Before finalizing your response, cross-check and verify that:
               - A stronger GPU/CPU never produces a lower FPS estimate than a weaker one on the same settings.
               - Hardware class caps are strictly respected (e.g. integrated or entry-level GPUs cannot output 60+ FPS at Ultra settings in demanding UE5 or AAA titles).
               - VRAM and CPU constraints are accurately reflected as limiting bottlenecks when applicable.
            7. Provide very concise technical reasoning (maximum 2 short sentences, 25 words or less) focusing strictly on the key bottleneck and performance outcome.
            8. Flag lower confidence honestly ("High", "Medium", or "Low") if exact card model was inferred via comparison.

            Return output strictly as raw valid JSON without markdown code blocks matching this structure:
            {
              "reasoning": "ultra-concise technical reasoning under 25 words or insufficient data message",
              "estimated_fps_range": "X-Y or 'insufficient data'",
              "resolution": "1080p",
              "quality_preset": "Medium/High/Ultra/N/A",
              "bottleneck": "GPU/CPU/VRAM/Balanced/Missing Specs",
              "confidence": "High/Medium/Low",
              "notes": "important caveats or missing hardware specs"
            }
        """.trimIndent()

        try {
            val partsArr = JSONArray().put(JSONObject().put("text", prompt))
            val contentsArr = JSONArray().put(JSONObject().put("parts", partsArr))
            val reqObj = JSONObject().put("contents", contentsArr)

            val requestBody = reqObj.toString().toRequestBody("application/json; charset=utf-8".toMediaType())

            val request = Request.Builder()
                .url("$BASE_URL?key=$apiKey")
                .post(requestBody)
                .build()

            val response = client.newCall(request).execute()
            if (!response.isSuccessful) return@withContext null

            val respString = response.body?.string() ?: return@withContext null
            val respObj = JSONObject(respString)
            val candidates = respObj.optJSONArray("candidates") ?: return@withContext null
            if (candidates.length() == 0) return@withContext null

            val firstCandidate = candidates.getJSONObject(0)
            val contentObj = firstCandidate.optJSONObject("content") ?: return@withContext null
            val parts = contentObj.optJSONArray("parts") ?: return@withContext null
            if (parts.length() == 0) return@withContext null

            val candidateText = parts.getJSONObject(0).optString("text", "")
            if (candidateText.isBlank()) return@withContext null

            val cleanedJson = candidateText.replace("```json", "").replace("```", "").trim()
            val jsonObj = JSONObject(cleanedJson)

            PerformanceEstimateResult(
                reasoning = jsonObj.optString("reasoning", "Hardware specs evaluated against engine workload requirements."),
                estimatedFpsRange = jsonObj.optString("estimated_fps_range", "60-75"),
                resolution = jsonObj.optString("resolution", "1080p"),
                qualityPreset = jsonObj.optString("quality_preset", "Medium"),
                bottleneck = jsonObj.optString("bottleneck", "GPU"),
                confidence = jsonObj.optString("confidence", "Medium"),
                notes = jsonObj.optString("notes", "")
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun analyzeErrorWithAi(
        rawOcrText: String,
        userProfile: DeviceProfile?
    ): AiFixResult? = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext null
        }

        val hwInfo = if (userProfile != null) {
            "User Hardware: GPU=${userProfile.gpu}, CPU=${userProfile.cpu}, RAM=${userProfile.ramGb}GB, OS=${userProfile.os}"
        } else {
            "User Hardware: Unknown"
        }

        val prompt = """
            You are GameSense AI, an expert PC & console gaming troubleshooter.
            Analyze this game crash or error message text extracted from a photo:
            ===
            $rawOcrText
            ===
            $hwInfo

            Provide a concise diagnosis in JSON format matching this exact key structure:
            {
              "errorSignature": "Short clean error title (e.g. VCRUNTIME140.dll Missing or DXGI_ERROR_DEVICE_HUNG)",
              "explanation": "2-3 simple sentences explaining why this error happens in plain language without overly dense jargon.",
              "steps": [
                "Step 1 action",
                "Step 2 action",
                "Step 3 action"
              ],
              "sources": [
                {"title": "Steam Support Guide", "url": "https://help.steampowered.com"},
                {"title": "Reddit Troubleshoot Thread", "url": "https://www.reddit.com/r/pcgaming"}
              ]
            }
            Return ONLY raw valid JSON text without markdown code blocks.
        """.trimIndent()

        try {
            // Build JSON payload with org.json
            val partsArr = JSONArray().put(JSONObject().put("text", prompt))
            val contentsArr = JSONArray().put(JSONObject().put("parts", partsArr))
            val reqObj = JSONObject().put("contents", contentsArr)

            val requestBody = reqObj.toString().toRequestBody("application/json; charset=utf-8".toMediaType())

            val request = Request.Builder()
                .url("$BASE_URL?key=$apiKey")
                .post(requestBody)
                .build()

            val response = client.newCall(request).execute()
            if (!response.isSuccessful) return@withContext null

            val respString = response.body?.string() ?: return@withContext null
            val respObj = JSONObject(respString)
            val candidates = respObj.optJSONArray("candidates") ?: return@withContext null
            if (candidates.length() == 0) return@withContext null

            val firstCandidate = candidates.getJSONObject(0)
            val contentObj = firstCandidate.optJSONObject("content") ?: return@withContext null
            val parts = contentObj.optJSONArray("parts") ?: return@withContext null
            if (parts.length() == 0) return@withContext null

            val candidateText = parts.getJSONObject(0).optString("text", "")
            if (candidateText.isBlank()) return@withContext null

            // Clean markdown blocks if present
            val cleanedJson = candidateText.replace("```json", "").replace("```", "").trim()

            // Parse response
            parseAiJson(cleanedJson)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun parseAiJson(jsonStr: String): AiFixResult? {
        return try {
            val jsonElement = JSONObject(jsonStr)
            val signature = jsonElement.optString("errorSignature", "Detected Error")
            val explanation = jsonElement.optString("explanation", "Potential runtime or hardware compatibility conflict.")
            val stepsArray = jsonElement.optJSONArray("steps")
            val stepsList = mutableListOf<String>()
            if (stepsArray != null) {
                for (i in 0 until stepsArray.length()) {
                    stepsList.add(stepsArray.getString(i))
                }
            }
            if (stepsList.isEmpty()) {
                stepsList.add("1. Restart your PC or game launcher as Administrator.")
                stepsList.add("2. Verify game file integrity in Steam or Epic Games Store.")
                stepsList.add("3. Update graphics driver to the latest WHQL release.")
            }

            val sourcesArray = jsonElement.optJSONArray("sources")
            val sourcesList = mutableListOf<Pair<String, String>>()
            if (sourcesArray != null) {
                for (i in 0 until sourcesArray.length()) {
                    val sObj = sourcesArray.getJSONObject(i)
                    sourcesList.add(Pair(sObj.optString("title", "Game Guide"), sObj.optString("url", "https://google.com")))
                }
            }
            if (sourcesList.isEmpty()) {
                sourcesList.add(Pair("Steam Community Support", "https://help.steampowered.com"))
                sourcesList.add(Pair("Reddit PC Gaming", "https://www.reddit.com/r/pcgaming"))
            }

            AiFixResult(signature, explanation, stepsList, sourcesList)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}

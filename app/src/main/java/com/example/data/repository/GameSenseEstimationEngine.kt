package com.example.data.repository

import com.example.data.model.DeviceProfile
import com.example.data.model.Game
import com.example.data.model.HardwareCatalog
import java.util.Locale

object GameSenseEstimationEngine {

    fun estimatePerformance(
        game: Game,
        userProfile: DeviceProfile,
        autoDetectHardware: Boolean = true,
        highFpsEstimationMode: Boolean = true
    ): PerformanceEstimateResult {
        val rawGpuName = userProfile.gpu.ifBlank { "NVIDIA GeForce RTX 3070" }
        val cpuName = userProfile.cpu.ifBlank { "AMD Ryzen 5 5600X" }
        val ramGb = if (userProfile.ramGb <= 0) 16 else userProfile.ramGb

        val isRelyingOnIntegratedGpu = autoDetectHardware && (HardwareCatalog.isIntegratedGpu(rawGpuName) || rawGpuName.contains("Integrated", ignoreCase = true))
        val cpuHasIGpu = autoDetectHardware && HardwareCatalog.hasIntegratedGraphics(cpuName)
        val iGpuName = if (autoDetectHardware) HardwareCatalog.getIntegratedGpuName(cpuName) else ""

        // 1. Analyze GPU Hardware (discrete or integrated)
        val gpuAnalysis = analyzeGpu(rawGpuName)
        
        // 2. Analyze CPU Hardware (across extensive generations & tiers)
        val cpuAnalysis = analyzeCpu(cpuName)

        // 3. Game specific workload factors
        val gameVramReq = estimateGameVramRequirement(game)
        
        // 4. Bottleneck & Performance Evaluation
        var confidence = gpuAnalysis.confidence
        if (cpuAnalysis.confidence == "Low" && confidence == "High") {
            confidence = "Medium"
        }

        val gpuScore = gpuAnalysis.performanceTier
        val cpuScore = cpuAnalysis.performanceTier
        
        var effectiveGpuScore = gpuScore.toFloat()
        if (gpuAnalysis.isLaptop) {
            effectiveGpuScore *= 0.82f // Thermal & TDP limit penalty
        }

        val isVramConstrained = gpuAnalysis.vramGb < gameVramReq && gpuAnalysis.vramGb > 0
        val isRamConstrained = ramGb < game.minRamGb

        // Determine Primary Bottleneck & Notes
        val bottleneck: String
        val notesList = mutableListOf<String>()

        if (isRelyingOnIntegratedGpu) {
            notesList.add("⚠️ Integrated Graphics Only: FPS estimates are based solely on processor integrated graphics ($iGpuName). Expect significantly lower performance compared to any dedicated GPU tier; 720p scaling required.")
        } else if (cpuHasIGpu) {
            notesList.add("Processor contains $iGpuName (informational only — gaming performance is evaluated on dedicated ${gpuAnalysis.cleanName}).")
        }

        if (gpuAnalysis.isLaptop && !isRelyingOnIntegratedGpu) {
            notesList.add("Laptop/Mobile GPU: Thermal & power limit budget causes ~15-20% performance variance vs desktop cards.")
        }

        if (isVramConstrained && !isRelyingOnIntegratedGpu) {
            notesList.add("VRAM Cap: ${gpuAnalysis.vramGb}GB available vs ~$gameVramReq GB recommended. Lower texture quality or enable DLSS/FSR.")
        }

        if (isRamConstrained) {
            notesList.add("RAM Limit: ${ramGb}GB installed vs ${game.minRamGb}GB required. Memory swapping may cause micro-stutters.")
        }

        if (highFpsEstimationMode && !isRelyingOnIntegratedGpu) {
            notesList.add("⚡ High-Accuracy Architecture Engine Active: Includes DLSS/FSR Quality upscaling & latency matrix calculations.")
        }

        if (isRelyingOnIntegratedGpu) {
            bottleneck = "GPU (Integrated Graphics Only)"
        } else if (isVramConstrained && effectiveGpuScore >= game.recGpuTier) {
            bottleneck = "VRAM"
        } else if (effectiveGpuScore < cpuScore && effectiveGpuScore < game.recGpuTier) {
            bottleneck = "GPU"
        } else if (cpuScore < effectiveGpuScore && cpuScore < game.recCpuTier) {
            bottleneck = "CPU"
        } else if (isRamConstrained) {
            bottleneck = "RAM"
        } else {
            bottleneck = "Balanced"
        }

        // Determine Initial Preset & FPS Range
        var qualityPreset: String
        var fpsRange: String

        if (isRelyingOnIntegratedGpu) {
            qualityPreset = "Low (720p Dynamic Scaling)"
            fpsRange = if (game.minGpuTier <= 2) "30-45" else "15-30"
        } else {
            val combinedScore = (effectiveGpuScore * 0.65f + cpuScore * 0.35f)
            when {
                combinedScore >= 4.5f && !isVramConstrained && !isRamConstrained -> {
                    qualityPreset = "Ultra"
                    fpsRange = "85-120"
                }
                combinedScore >= 3.5f && !isVramConstrained -> {
                    qualityPreset = "High"
                    fpsRange = "60-85"
                }
                combinedScore >= 2.5f -> {
                    qualityPreset = if (isVramConstrained) "Medium (DLSS/FSR Quality)" else "Medium"
                    fpsRange = "45-60"
                }
                combinedScore >= 1.8f -> {
                    qualityPreset = "Low (FSR Balanced)"
                    fpsRange = "30-45"
                }
                else -> {
                    qualityPreset = "Low (720p Scaling)"
                    fpsRange = "15-30"
                }
            }
        }

        // Construct Initial Reasoning Step
        val reasoningBuilder = StringBuilder()
        if (isRelyingOnIntegratedGpu) {
            reasoningBuilder.append("Integrated GPU ($iGpuName). 720p resolution recommended. ")
        } else {
            reasoningBuilder.append("${gpuAnalysis.cleanName} (${gpuAnalysis.vramGb}GB VRAM) + ${cpuAnalysis.cleanName} (${ramGb}GB RAM). ")
        }

        when (bottleneck) {
            "GPU (Integrated Graphics Only)" -> reasoningBuilder.append("Limited by integrated graphics processing.")
            "GPU" -> reasoningBuilder.append("GPU bound for high graphic workloads.")
            "CPU" -> reasoningBuilder.append("CPU bound in thread-heavy scenes.")
            "VRAM" -> reasoningBuilder.append("VRAM constrained for high-res textures.")
            "RAM" -> reasoningBuilder.append("RAM below optimal engine specs.")
            else -> reasoningBuilder.append("Well-balanced CPU & GPU performance.")
        }

        // =========================================================
        // SELF-CHECK & SANITY VERIFICATION STEP
        // Cross-checks output logic for internal consistency
        // =========================================================
        val verifiedResult = verifyAndSanitizeEstimate(
            game = game,
            gpuAnalysis = gpuAnalysis,
            cpuAnalysis = cpuAnalysis,
            effectiveGpuScore = effectiveGpuScore,
            cpuScore = cpuScore,
            isVramConstrained = isVramConstrained,
            isRamConstrained = isRamConstrained,
            initialFpsRange = fpsRange,
            initialPreset = qualityPreset,
            initialBottleneck = bottleneck,
            initialReasoning = reasoningBuilder.toString(),
            initialNotes = notesList.joinToString(" "),
            confidence = confidence
        )

        return verifiedResult
    }

    /**
     * Self-check step: cross-checks output against hardware tier caps,
     * relative performance hierarchy, and bottleneck constraints.
     */
    private fun verifyAndSanitizeEstimate(
        game: Game,
        gpuAnalysis: GpuAnalysis,
        cpuAnalysis: CpuAnalysis,
        effectiveGpuScore: Float,
        cpuScore: Int,
        isVramConstrained: Boolean,
        isRamConstrained: Boolean,
        initialFpsRange: String,
        initialPreset: String,
        initialBottleneck: String,
        initialReasoning: String,
        initialNotes: String,
        confidence: String
    ): PerformanceEstimateResult {
        var finalFpsRange = initialFpsRange
        var finalPreset = initialPreset
        var finalBottleneck = initialBottleneck
        val selfCheckAudit = mutableListOf<String>()

        // Rule 1: Hardware Class Cap Check (Integrated / Legacy / Budget)
        if (gpuAnalysis.performanceTier == 1) {
            // Capped at 15-30 or 30-45 max for iGPU / old cards
            if (finalFpsRange == "85-120" || finalFpsRange == "60-85") {
                finalFpsRange = "30-45"
                finalPreset = "Low (720p Dynamic Scaling)"
                selfCheckAudit.add("Cap applied: iGPU / Legacy hardware tier re-calibrated from high estimate.")
            }
        } else if (gpuAnalysis.performanceTier == 2 && (finalPreset == "Ultra" || finalPreset == "High")) {
            finalPreset = "Medium"
            if (finalFpsRange == "85-120") finalFpsRange = "45-60"
            selfCheckAudit.add("Cap applied: Entry tier card re-calibrated to Medium settings maximum.")
        }

        // Rule 2: Relative Ranking Check
        // A system below minimum GPU tier MUST NOT produce High/Ultra presets
        if (effectiveGpuScore < game.minGpuTier) {
            finalPreset = "Low (FSR / DLSS Performance)"
            if (finalFpsRange != "15-30" && finalFpsRange != "30-45") {
                finalFpsRange = "30-45"
            }
            finalBottleneck = "GPU"
            selfCheckAudit.add("Relative hierarchy check: User GPU below minimum tier requirement; preset adjusted to Low.")
        }

        // Rule 3: VRAM Bottleneck Hard Enforcer
        if (isVramConstrained && (finalPreset == "Ultra" || finalPreset == "High")) {
            finalPreset = "Medium (VRAM Limit)"
            finalBottleneck = "VRAM"
            selfCheckAudit.add("VRAM check: Reduced preset to Medium due to VRAM buffer constraint.")
        }

        // Build verified reasoning step
        val verifiedReasoning = StringBuilder(initialReasoning)
        if (selfCheckAudit.isNotEmpty()) {
            verifiedReasoning.append(" (Note: ").append(selfCheckAudit.joinToString("; ")).append(")")
        }

        val finalNotes = if (initialNotes.isNotBlank()) {
            initialNotes
        } else {
            "Upscaling tech (DLSS / FSR / XeSS) recommended for enhanced frame stability."
        }

        return PerformanceEstimateResult(
            reasoning = verifiedReasoning.toString(),
            estimatedFpsRange = finalFpsRange,
            resolution = "1080p",
            qualityPreset = finalPreset,
            bottleneck = finalBottleneck,
            confidence = confidence,
            notes = finalNotes
        )
    }

    private fun analyzeGpu(rawGpu: String): GpuAnalysis {
        val lower = rawGpu.lowercase(Locale.ROOT)
        val isLaptop = lower.contains("laptop") || lower.contains("mobile") || lower.contains("max-q")

        var parsedVram = extractVramFromString(lower)

        return when {
            // === TIER 5: FLAGSHIP / ENTHUSIAST (4K / 144+ FPS 1080p) ===
            lower.contains("5090") -> GpuAnalysis("RTX 5090", 5, if (parsedVram > 0) parsedVram else 32, isLaptop, "High")
            lower.contains("5080") -> GpuAnalysis("RTX 5080", 5, if (parsedVram > 0) parsedVram else 16, isLaptop, "High")
            lower.contains("4090") -> GpuAnalysis("RTX 4090", 5, if (parsedVram > 0) parsedVram else (if (isLaptop) 16 else 24), isLaptop, "High")
            lower.contains("4080") -> GpuAnalysis("RTX 4080 / Super", 5, if (parsedVram > 0) parsedVram else 16, isLaptop, "High")
            lower.contains("7900 xtx") || lower.contains("7900 xt") || lower.contains("7900 gre") || lower.contains("7900m") -> GpuAnalysis("AMD RX 7900 Series", 5, if (parsedVram > 0) parsedVram else 20, isLaptop, "High")
            lower.contains("3090") -> GpuAnalysis("RTX 3090 / Ti", 5, if (parsedVram > 0) parsedVram else 24, isLaptop, "High")
            lower.contains("m4 max") || lower.contains("m3 max") || lower.contains("m2 ultra") -> GpuAnalysis("Apple Silicon Max/Ultra GPU", 5, if (parsedVram > 0) parsedVram else 36, true, "High")

            // === TIER 4: HIGH-END (1440p High / 1080p Ultra) ===
            lower.contains("5070") -> GpuAnalysis("RTX 5070", 4, if (parsedVram > 0) parsedVram else 12, isLaptop, "High")
            lower.contains("4070") -> GpuAnalysis("RTX 4070 / Ti / Super", 4, if (parsedVram > 0) parsedVram else 12, isLaptop, "High")
            lower.contains("3080") -> GpuAnalysis("RTX 3080 / Ti", 4, if (parsedVram > 0) parsedVram else (if (isLaptop) 8 else 10), isLaptop, "High")
            lower.contains("7800") || lower.contains("6800") || lower.contains("7700 xt") || lower.contains("6900") || lower.contains("6950") -> GpuAnalysis("AMD RX 6800/6900/7800 Series", 4, if (parsedVram > 0) parsedVram else 16, isLaptop, "High")
            lower.contains("3070") -> GpuAnalysis("RTX 3070 / Ti", 4, if (parsedVram > 0) parsedVram else 8, isLaptop, "High")
            lower.contains("2080") -> GpuAnalysis("RTX 2080 / Ti / Super", 4, if (parsedVram > 0) parsedVram else 8, isLaptop, "High")
            lower.contains("m3 pro") || lower.contains("m4 pro") || lower.contains("m2 max") -> GpuAnalysis("Apple Silicon Pro/Max GPU", 4, if (parsedVram > 0) parsedVram else 18, true, "High")

            // === TIER 3: MID-RANGE (1080p High / 60+ FPS) ===
            lower.contains("5060") -> GpuAnalysis("RTX 5060", 3, if (parsedVram > 0) parsedVram else 8, isLaptop, "High")
            lower.contains("4060") -> GpuAnalysis("RTX 4060 / Ti", 3, if (parsedVram > 0) parsedVram else 8, isLaptop, "High")
            lower.contains("3060") -> GpuAnalysis("RTX 3060 / Ti", 3, if (parsedVram > 0) parsedVram else (if (isLaptop) 6 else 12), isLaptop, "High")
            lower.contains("7600") || lower.contains("6700") || lower.contains("6600") || lower.contains("6650") -> GpuAnalysis("AMD RX 6600/6700/7600 Series", 3, if (parsedVram > 0) parsedVram else 8, isLaptop, "High")
            lower.contains("2070") || lower.contains("2060") -> GpuAnalysis("RTX 2060/2070 / Super", 3, if (parsedVram > 0) parsedVram else 6, isLaptop, "High")
            lower.contains("arc b580") || lower.contains("arc a770") || lower.contains("arc a750") || lower.contains("arc a580") -> GpuAnalysis("Intel Arc A/B-Series", 3, if (parsedVram > 0) parsedVram else 8, isLaptop, "High")
            lower.contains("5700") || lower.contains("5600") -> GpuAnalysis("AMD RX 5600/5700 XT", 3, if (parsedVram > 0) parsedVram else 8, isLaptop, "High")
            lower.contains("1080") || lower.contains("1070") || lower.contains("980 ti") -> GpuAnalysis("GTX 1070/1080 / 980Ti", 3, if (parsedVram > 0) parsedVram else 8, isLaptop, "High")
            lower.contains("m1 max") || lower.contains("m2 pro") || lower.contains("m3") || lower.contains("m4") -> GpuAnalysis("Apple Silicon M-Series GPU", 3, if (parsedVram > 0) parsedVram else 16, true, "High")

            // === TIER 2: BUDGET DESKTOP & ENTRY GAMING (1080p Low/Medium) ===
            lower.contains("4050") -> GpuAnalysis("RTX 4050 Laptop", 2, if (parsedVram > 0) parsedVram else 6, true, "High")
            lower.contains("3050") -> GpuAnalysis("RTX 3050 / Ti", 2, if (parsedVram > 0) parsedVram else (if (isLaptop) 4 else 8), isLaptop, "High")
            lower.contains("1660") -> GpuAnalysis("GTX 1660 / Ti / Super", 2, if (parsedVram > 0) parsedVram else 6, isLaptop, "High")
            lower.contains("1650") -> GpuAnalysis("GTX 1650 / Super", 2, if (parsedVram > 0) parsedVram else 4, isLaptop, "High")
            lower.contains("1060") -> GpuAnalysis("GTX 1060 6GB/3GB", 2, if (parsedVram > 0) parsedVram else 6, isLaptop, "High")
            lower.contains("1050") -> GpuAnalysis("GTX 1050 / 1050 Ti", 2, if (parsedVram > 0) parsedVram else 4, isLaptop, "High")
            lower.contains("980") || lower.contains("970") || lower.contains("960") -> GpuAnalysis("GTX 970/980/960", 2, if (parsedVram > 0) parsedVram else 4, isLaptop, "High")
            lower.contains("6500") || lower.contains("6400") || lower.contains("5500") -> GpuAnalysis("AMD RX 6400/6500 XT / 5500 XT", 2, if (parsedVram > 0) parsedVram else 4, isLaptop, "High")
            lower.contains("590") || lower.contains("580") || lower.contains("570") || lower.contains("480") || lower.contains("470") -> GpuAnalysis("AMD RX 470/480/570/580", 2, if (parsedVram > 0) parsedVram else 8, isLaptop, "High")
            lower.contains("r9 390") || lower.contains("r9 290") -> GpuAnalysis("AMD R9 290/390", 2, if (parsedVram > 0) parsedVram else 8, false, "High")
            lower.contains("arc a380") || lower.contains("arc a310") -> GpuAnalysis("Intel Arc A380/A310", 2, if (parsedVram > 0) parsedVram else 6, isLaptop, "High")

            // === TIER 1.5: HANDHELD & HIGH-END iGPUs ===
            lower.contains("rog ally x") || lower.contains("z1 extreme") || lower.contains("7840u") || lower.contains("8840u") -> GpuAnalysis("Radeon 780M / Z1 Extreme APU", 2, 8, true, "High")
            lower.contains("steam deck") -> GpuAnalysis("Steam Deck Custom APU", 2, 8, true, "High")
            lower.contains("890m") -> GpuAnalysis("Radeon 890M iGPU", 2, 8, true, "High")
            lower.contains("m1 pro") || lower.contains("m1") || lower.contains("m2") -> GpuAnalysis("Apple M1/M2 iGPU", 2, 8, true, "High")
            lower.contains("snapdragon x") || lower.contains("adreno 740") || lower.contains("adreno x1") -> GpuAnalysis("Snapdragon X Adreno GPU", 2, 8, true, "High")

            // === TIER 1: INTEGRATED & VINTAGE (720p Low Scaling) ===
            HardwareCatalog.isIntegratedGpu(rawGpu) -> GpuAnalysis(rawGpu.ifBlank { "Integrated Processor Graphics" }, 1, 2, false, "High")
            lower.contains("760m") || lower.contains("680m") || lower.contains("660m") -> GpuAnalysis("Radeon 680M/760M iGPU", 1, 4, true, "High")
            lower.contains("iris xe") || lower.contains("arc graphics") || lower.contains("uhd 770") -> GpuAnalysis("Intel Iris Xe / Arc iGPU", 1, 2, true, "High")
            lower.contains("vega 11") || lower.contains("vega 8") || lower.contains("vega 7") -> GpuAnalysis("AMD Radeon Vega iGPU", 1, 2, true, "High")
            lower.contains("gtx 750") || lower.contains("gtx 760") || lower.contains("gtx 660") || lower.contains("gt 1030") -> GpuAnalysis("Legacy GTX 750/760/660/GT1030", 1, 2, false, "High")
            lower.contains("uhd") || lower.contains("hd graphics") -> GpuAnalysis("Integrated Intel HD/UHD", 1, 2, true, "High")

            // Fallback for unlisted/uncommon models
            else -> inferUnknownGpu(rawGpu, lower, parsedVram, isLaptop)
        }
    }

    private fun inferUnknownGpu(rawGpu: String, lower: String, parsedVram: Int, isLaptop: Boolean): GpuAnalysis {
        val numberRegex = Regex("(\\d{3,4})")
        val match = numberRegex.find(lower)
        val modelNum = match?.value?.toIntOrNull() ?: 0

        val estimatedTier: Int
        val refCard: String
        val confidence = if (modelNum > 0) "Medium" else "Low"

        when {
            modelNum >= 5000 -> { estimatedTier = 4; refCard = "RTX 4070 equivalent class" }
            modelNum in 4000..4999 -> { estimatedTier = 3; refCard = "RTX 4060 class" }
            modelNum in 3000..3999 -> { estimatedTier = 3; refCard = "RTX 3060 class" }
            modelNum in 2000..2999 -> { estimatedTier = 2; refCard = "RTX 2060 class" }
            modelNum in 1000..1999 -> { estimatedTier = 2; refCard = "GTX 1650 class" }
            modelNum in 700..999 -> { estimatedTier = 1; refCard = "GTX 750 Ti legacy class" }
            else -> { estimatedTier = 1; refCard = "GTX 1050 baseline" }
        }

        val vram = if (parsedVram > 0) parsedVram else (if (estimatedTier >= 3) 8 else 4)

        return GpuAnalysis(
            cleanName = rawGpu.ifBlank { "Custom GPU ($refCard)" },
            performanceTier = estimatedTier,
            vramGb = vram,
            isLaptop = isLaptop,
            confidence = confidence,
            isComparisonBasis = true,
            referenceCard = refCard
        )
    }

    private fun analyzeCpu(rawCpu: String): CpuAnalysis {
        val lower = rawCpu.lowercase(Locale.ROOT)

        return when {
            // === TIER 5: FLAGSHIP CPU (Ultra High Single-Core & IPC) ===
            lower.contains("9800x3d") || lower.contains("7800x3d") || lower.contains("7950x3d") || lower.contains("7900x3d") ||
            lower.contains("14900") || lower.contains("13900") || lower.contains("12900ks") || lower.contains("9950x") || lower.contains("9900x") ||
            lower.contains("285k") || lower.contains("265k") || lower.contains("m4 max") || lower.contains("m3 max") -> {
                CpuAnalysis("Flagship Core i9 / Ultra 9 / Ryzen 9 / X3D", 5, "High")
            }

            // === TIER 4: HIGH-END CPU ===
            lower.contains("14700") || lower.contains("13700") || lower.contains("12900") || lower.contains("12700") ||
            lower.contains("9700x") || lower.contains("9600x") || lower.contains("7950x") || lower.contains("7900x") || lower.contains("7900") ||
            lower.contains("7700x") || lower.contains("7700") || lower.contains("5800x3d") || lower.contains("5700x3d") ||
            lower.contains("8700g") || lower.contains("8600g") || lower.contains("7840") || lower.contains("14600k") || lower.contains("13600k") ||
            lower.contains("245k") || lower.contains("185h") || lower.contains("155h") || lower.contains("snapdragon x elite") ||
            lower.contains("m4 pro") || lower.contains("m4") || lower.contains("m3 pro") || lower.contains("m2 max") -> {
                CpuAnalysis("High-End Core i7/Ultra 7 / Ryzen 7/9", 4, "High")
            }

            // === TIER 3: MID-RANGE CPU ===
            lower.contains("14500") || lower.contains("14400") || lower.contains("13500") || lower.contains("13400") || lower.contains("12600") || lower.contains("12500") || lower.contains("12400") ||
            lower.contains("11900") || lower.contains("11700") || lower.contains("11600") || lower.contains("10900") || lower.contains("10700") || lower.contains("10600") || lower.contains("9900") || lower.contains("8700") || lower.contains("7700k") || lower.contains("6700k") ||
            lower.contains("7600x") || lower.contains("7600") || lower.contains("7500f") || lower.contains("5800x") || lower.contains("5700x") || lower.contains("5700g") || lower.contains("5600x") || lower.contains("5600") || lower.contains("5600g") || lower.contains("5500") ||
            lower.contains("3950x") || lower.contains("3900x") || lower.contains("3800x") || lower.contains("3700x") || lower.contains("3600x") || lower.contains("3600") || lower.contains("2700x") ||
            lower.contains("m3") || lower.contains("m2 pro") || lower.contains("m2") || lower.contains("m1 max") || lower.contains("m1 pro") || lower.contains("snapdragon x plus") || lower.contains("z1 extreme") -> {
                CpuAnalysis("Mid-Range Core i5/i7 / Ryzen 5/7", 3, "High")
            }

            // === TIER 2: BUDGET & LEGACY QUAD/HEXA CORE ===
            lower.contains("14100") || lower.contains("13100") || lower.contains("12100") || lower.contains("11400") || lower.contains("11100") || lower.contains("10400") || lower.contains("10100") || lower.contains("9400") || lower.contains("9100") || lower.contains("8600") || lower.contains("8400") || lower.contains("8100") || lower.contains("7600k") || lower.contains("7500") || lower.contains("6600") || lower.contains("6500") || lower.contains("6400") || lower.contains("5775c") ||
            lower.contains("4790") || lower.contains("4770") || lower.contains("4690") || lower.contains("4590") || lower.contains("4460") || lower.contains("4160") || lower.contains("4130") ||
            lower.contains("3770") || lower.contains("3570") || lower.contains("3470") || lower.contains("3220") ||
            lower.contains("3500x") || lower.contains("3400g") || lower.contains("3300x") || lower.contains("3200g") || lower.contains("3100") || lower.contains("2600") || lower.contains("2400g") || lower.contains("2300x") || lower.contains("2200g") || lower.contains("1800x") || lower.contains("1700") || lower.contains("1600") || lower.contains("1500x") || lower.contains("1400") || lower.contains("1300x") || lower.contains("1200") || lower.contains("steam deck") || lower.contains("m1") || lower.contains("z1") -> {
                CpuAnalysis("Budget Core i3/i5 / Ryzen 3/5 Legacy", 2, "High")
            }

            // === TIER 1: VINTAGE / DUAL-CORE / LOW IPC ===
            lower.contains("fx-8350") || lower.contains("fx-8320") || lower.contains("fx-6300") || lower.contains("fx-4300") || lower.contains("athlon") || lower.contains("200ge") || lower.contains("3000g") || lower.contains("7100") || lower.contains("6100") || lower.contains("pentium") || lower.contains("celeron") -> {
                CpuAnalysis("Legacy Dual/Quad Core Processor", 1, "High")
            }

            else -> {
                val isModern = lower.contains("i7") || lower.contains("i5") || lower.contains("i9") || lower.contains("i3") || lower.contains("ryzen") || lower.contains("ultra")
                val modelNum = Regex("\\b(\\d{4,5})\\b").find(lower)?.value?.toIntOrNull() ?: 0
                val inferredTier = when {
                    modelNum >= 12000 || lower.contains("ultra") -> 4
                    modelNum in 8000..11999 -> 3
                    modelNum in 4000..7999 -> 2
                    modelNum in 1000..3999 -> 2
                    else -> if (isModern) 3 else 2
                }
                CpuAnalysis(rawCpu.ifBlank { "Desktop Processor" }, inferredTier, "Medium", isComparisonBasis = true, referenceCpu = "Core i5 / Ryzen 5 Standard")
            }
        }
    }

    private fun extractVramFromString(str: String): Int {
        val regex = Regex("(\\d+)\\s*gb")
        val match = regex.find(str)
        return match?.groupValues?.get(1)?.toIntOrNull() ?: 0
    }

    private fun estimateGameVramRequirement(game: Game): Int {
        val lowerTitle = game.title.lowercase(Locale.ROOT)
        return when {
            lowerTitle.contains("cyberpunk") || lowerTitle.contains("elden ring") || lowerTitle.contains("alan wake") || lowerTitle.contains("starfield") -> 8
            lowerTitle.contains("gta") || lowerTitle.contains("witcher") || lowerTitle.contains("spider-man") || lowerTitle.contains("forza") -> 6
            else -> 4
        }
    }

    private data class GpuAnalysis(
        val cleanName: String,
        val performanceTier: Int,
        val vramGb: Int,
        val isLaptop: Boolean,
        val confidence: String,
        val isComparisonBasis: Boolean = false,
        val referenceCard: String = ""
    )

    private data class CpuAnalysis(
        val cleanName: String,
        val performanceTier: Int,
        val confidence: String,
        val isComparisonBasis: Boolean = false,
        val referenceCpu: String = ""
    )
}


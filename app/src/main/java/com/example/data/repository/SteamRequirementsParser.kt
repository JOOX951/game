package com.example.data.repository

import java.util.Locale
import java.util.regex.Pattern

data class ParsedRequirements(
    val os: String = "Windows 10 64-bit",
    val cpuName: String = "Intel Core i5 / AMD Ryzen 5",
    val ramGb: Int = 8,
    val gpuName: String = "NVIDIA GTX 1060 / AMD RX 580",
    val storage: String = "50 GB",
    val isSsdRequired: Boolean = false,
    val cpuTier: Int = 2,
    val gpuTier: Int = 2
)

object SteamRequirementsParser {

    fun stripHtml(input: String?): String {
        if (input.isNullOrBlank()) return ""
        return input
            .replace(Regex("(?i)<br\\s*/?>"), "\n")
            .replace(Regex("(?i)</li>"), "\n")
            .replace(Regex("(?i)</p>"), "\n")
            .replace(Regex("<[^>]*>"), " ")
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace("&gt;", ">")
            .replace("&lt;", "<")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace(Regex("[ \\t]+"), " ")
            .trim()
    }

    fun parse(htmlText: String?, defaultRam: Int = 8): ParsedRequirements {
        if (htmlText.isNullOrBlank()) {
            return ParsedRequirements(ramGb = defaultRam)
        }

        // 1. Clean HTML structure into line breaks and strip markup
        val text = stripHtml(htmlText)

        val lines = text.split("\n").map { it.trim() }.filter { it.isNotBlank() }

        var os = ""
        var cpu = ""
        var ram = 0
        var gpu = ""
        var storage = ""
        var isSsd = false

        for (line in lines) {
            val lower = line.lowercase(Locale.ROOT)

            if (os.isBlank() && (lower.startsWith("os") || lower.contains("operating system"))) {
                os = extractValueAfterColon(line)
            } else if (cpu.isBlank() && (lower.startsWith("processor") || lower.startsWith("cpu"))) {
                cpu = extractValueAfterColon(line)
            } else if (ram == 0 && (lower.startsWith("memory") || lower.contains("ram"))) {
                val rawRamStr = extractValueAfterColon(line)
                ram = parseRamGb(rawRamStr)
            } else if (gpu.isBlank() && (lower.startsWith("graphics") || lower.startsWith("video card") || lower.startsWith("gpu"))) {
                gpu = extractValueAfterColon(line)
            } else if (storage.isBlank() && (lower.startsWith("storage") || lower.startsWith("hard drive") || lower.contains("available space"))) {
                storage = extractValueAfterColon(line)
                if (lower.contains("ssd")) {
                    isSsd = true
                }
            } else if (lower.contains("ssd required") || lower.contains("ssd recommended")) {
                isSsd = true
            }
        }

        // Fallbacks if field parsing was omitted in non-standard HTML
        if (os.isBlank()) os = "Windows 10 64-bit"
        if (cpu.isBlank()) cpu = "Intel Core i5 / AMD Ryzen 5"
        if (ram <= 0) ram = defaultRam
        if (gpu.isBlank()) gpu = "NVIDIA GTX 1060 / AMD RX 580"
        if (storage.isBlank()) storage = "50 GB"

        val calculatedCpuTier = evaluateCpuTier(cpu)
        val calculatedGpuTier = evaluateGpuTier(gpu)

        return ParsedRequirements(
            os = os,
            cpuName = cpu,
            ramGb = ram,
            gpuName = gpu,
            storage = storage,
            isSsdRequired = isSsd,
            cpuTier = calculatedCpuTier,
            gpuTier = calculatedGpuTier
        )
    }

    private fun extractValueAfterColon(line: String): String {
        val colonIdx = line.indexOf(':')
        if (colonIdx != -1 && colonIdx < line.length - 1) {
            val result = line.substring(colonIdx + 1).trim()
            if (result.isNotBlank()) return result
        }
        val dashIdx = line.indexOf('-')
        if (dashIdx != -1 && dashIdx < line.length - 1) {
            val result = line.substring(dashIdx + 1).trim()
            if (result.isNotBlank()) return result
        }
        return line.trim()
    }

    private fun parseRamGb(text: String): Int {
        val pattern = Pattern.compile("(\\d+)\\s*(gb|mb|gigabytes|megabytes)", Pattern.CASE_INSENSITIVE)
        val matcher = pattern.matcher(text)
        if (matcher.find()) {
            val num = matcher.group(1)?.toIntOrNull() ?: 0
            val unit = matcher.group(2)?.lowercase(Locale.ROOT) ?: ""
            return if (unit.contains("mb")) {
                (num / 1024).coerceAtLeast(1)
            } else {
                num.coerceAtLeast(1)
            }
        }
        // Fallback simple digit extraction
        val digitMatch = Pattern.compile("(\\d+)").matcher(text)
        if (digitMatch.find()) {
            val num = digitMatch.group(1)?.toIntOrNull() ?: 8
            if (num in 1..128) return num
        }
        return 8
    }

    fun evaluateGpuTier(gpuName: String): Int {
        val lower = gpuName.lowercase(Locale.ROOT)
        return when {
            lower.contains("4090") || lower.contains("4080") || lower.contains("5090") || lower.contains("5080") || lower.contains("7900 xtx") || lower.contains("7900 xt") || lower.contains("3090") -> 5
            lower.contains("4070") || lower.contains("3080") || lower.contains("6800") || lower.contains("7800") || lower.contains("7900 gre") || lower.contains("5070") -> 4
            lower.contains("4060") || lower.contains("3070") || lower.contains("3060") || lower.contains("6700") || lower.contains("6600") || lower.contains("7600") || lower.contains("2070") || lower.contains("2080") || lower.contains("arc a770") -> 3
            lower.contains("3050") || lower.contains("2060") || lower.contains("1660") || lower.contains("1650") || lower.contains("1060") || lower.contains("1070") || lower.contains("580") || lower.contains("570") || lower.contains("custom apu") || lower.contains("steam deck") || lower.contains("z1 extreme") -> 2
            else -> 1
        }
    }

    fun evaluateCpuTier(cpuName: String): Int {
        val lower = cpuName.lowercase(Locale.ROOT)
        return when {
            lower.contains("9800x3d") || lower.contains("7800x3d") || lower.contains("7950x3d") || lower.contains("14900") || lower.contains("13900") || lower.contains("9950x") || lower.contains("285k") || lower.contains("265k") -> 5
            lower.contains("14700") || lower.contains("13700") || lower.contains("12900") || lower.contains("12700") || lower.contains("9700x") || lower.contains("7900") || lower.contains("7700") || lower.contains("5800x3d") || lower.contains("5700x3d") || lower.contains("8700g") || lower.contains("snapdragon x elite") || lower.contains("m4 pro") || lower.contains("m4") -> 4
            lower.contains("14600") || lower.contains("14500") || lower.contains("14400") || lower.contains("13600") || lower.contains("13500") || lower.contains("13400") || lower.contains("12600") || lower.contains("12400") || lower.contains("11900") || lower.contains("10900") || lower.contains("7600") || lower.contains("5800x") || lower.contains("5700x") || lower.contains("5600") || lower.contains("3900") || lower.contains("3700") -> 3
            lower.contains("14100") || lower.contains("13100") || lower.contains("12100") || lower.contains("11400") || lower.contains("10400") || lower.contains("9400") || lower.contains("8400") || lower.contains("3600") || lower.contains("3300") || lower.contains("2700") || lower.contains("2600") || lower.contains("1600") || lower.contains("4790") || lower.contains("3770") -> 2
            else -> 1
        }
    }
}

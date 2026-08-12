package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "compatibility_checks")
data class CompatibilityCheck(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val gameId: String,
    val gameTitle: String,
    val resultTier: String, // "GREEN", "YELLOW", "RED"
    val estimatedFpsText: String,
    val summaryAdvice: String,
    val gpuCheckStatus: String, // "PASS", "WARN", "FAIL"
    val cpuCheckStatus: String, // "PASS", "WARN", "FAIL"
    val ramCheckStatus: String, // "PASS", "WARN", "FAIL"
    val reasoning: String = "",
    val resolution: String = "1080p",
    val qualityPreset: String = "Medium",
    val bottleneck: String = "Balanced", // "GPU", "CPU", "VRAM", "Balanced"
    val confidence: String = "High", // "High", "Medium", "Low"
    val notes: String = "",
    val rawAnalysisJson: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

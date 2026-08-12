package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scan_history")
data class ScanHistoryItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val rawOcrText: String,
    val errorSignature: String,
    val explanation: String,
    val stepsRaw: String, // Pipe-separated or newline-separated steps
    val sourceLinksRaw: String, // JSON or formatted pipe string: "Label|URL||Label2|URL2"
    val isAiGenerated: Boolean = false,
    val helpfulRating: Boolean? = null, // true = thumbs up, false = thumbs down
    val timestamp: Long = System.currentTimeMillis()
)

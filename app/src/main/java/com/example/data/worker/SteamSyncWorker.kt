package com.example.data.worker

import android.content.Context
import com.example.data.db.GameSenseDatabase
import com.example.data.repository.SteamStorefrontRepository

/**
 * Background Worker for cron-triggered Steam Catalog synchronization.
 * Serves cached storefront JSON payloads to eliminate cold-start latency and prevent Steam API rate limits.
 */
class SteamSyncWorker(private val context: Context) {

    suspend fun doWork(): Boolean {
        return try {
            val db = GameSenseDatabase.getDatabase(context)
            val repo = SteamStorefrontRepository(db.gameDao())
            val count = repo.syncSteamStorefront()
            count > 0
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}

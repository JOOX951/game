package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.CompatibilityCheck
import com.example.data.model.DeviceProfile
import com.example.data.model.Friendship
import com.example.data.model.Game
import com.example.data.model.KnownError
import com.example.data.model.ScanHistoryItem
import com.example.data.model.User

@Database(
    entities = [
        User::class,
        Friendship::class,
        DeviceProfile::class,
        ScanHistoryItem::class,
        KnownError::class,
        Game::class,
        CompatibilityCheck::class
    ],
    version = 4,
    exportSchema = false
)
abstract class GameSenseDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun friendshipDao(): FriendshipDao
    abstract fun deviceProfileDao(): DeviceProfileDao
    abstract fun scanHistoryDao(): ScanHistoryDao
    abstract fun knownErrorDao(): KnownErrorDao
    abstract fun gameDao(): GameDao
    abstract fun compatibilityDao(): CompatibilityDao

    companion object {
        @Volatile
        private var INSTANCE: GameSenseDatabase? = null

        fun getDatabase(context: Context): GameSenseDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GameSenseDatabase::class.java,
                    "gamesense_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

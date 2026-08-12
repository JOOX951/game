package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.DeviceProfile
import kotlinx.coroutines.flow.Flow

@Dao
interface DeviceProfileDao {
    @Query("SELECT * FROM device_profiles WHERE id = 1")
    fun getProfileFlow(): Flow<DeviceProfile?>

    @Query("SELECT * FROM device_profiles WHERE id = 1")
    suspend fun getProfile(): DeviceProfile?

    @Query("SELECT * FROM device_profiles WHERE user_id = :userId LIMIT 1")
    fun getProfileFlowForUser(userId: String): Flow<DeviceProfile?>

    @Query("SELECT * FROM device_profiles WHERE user_id = :userId LIMIT 1")
    suspend fun getProfileForUser(userId: String): DeviceProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProfile(profile: DeviceProfile)
}

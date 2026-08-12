package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.CompatibilityCheck
import kotlinx.coroutines.flow.Flow

@Dao
interface CompatibilityDao {
    @Query("SELECT * FROM compatibility_checks ORDER BY timestamp DESC")
    fun getAllChecksFlow(): Flow<List<CompatibilityCheck>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCheck(check: CompatibilityCheck): Long

    @Query("DELETE FROM compatibility_checks WHERE id = :id")
    suspend fun deleteCheck(id: Long)

    @Query("DELETE FROM compatibility_checks")
    suspend fun clearAll()
}

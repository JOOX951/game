package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.KnownError

@Dao
interface KnownErrorDao {
    @Query("SELECT * FROM known_errors")
    suspend fun getAllKnownErrors(): List<KnownError>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(errors: List<KnownError>)

    @Query("SELECT COUNT(*) FROM known_errors")
    suspend fun getCount(): Int
}

package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.Friendship
import kotlinx.coroutines.flow.Flow

@Dao
interface FriendshipDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFriendship(friendship: Friendship): Long

    @Query("SELECT * FROM friendships WHERE user_id = :userId OR friend_user_id = :userId")
    fun getFriendshipsForUser(userId: String): Flow<List<Friendship>>

    @Query("SELECT * FROM friendships WHERE (user_id = :userId AND friend_user_id = :friendUserId) OR (user_id = :friendUserId AND friend_user_id = :userId) LIMIT 1")
    suspend fun getFriendship(userId: String, friendUserId: String): Friendship?

    @Query("DELETE FROM friendships WHERE id = :id")
    suspend fun deleteFriendship(id: Long)
}

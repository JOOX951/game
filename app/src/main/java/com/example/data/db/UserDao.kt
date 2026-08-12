package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.User
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE is_logged_in = 1 LIMIT 1")
    fun getActiveUserFlow(): Flow<User?>

    @Query("SELECT * FROM users WHERE is_logged_in = 1 LIMIT 1")
    suspend fun getActiveUser(): User?

    @Query("SELECT * FROM users WHERE id = :id")
    suspend fun getUserById(id: String): User?

    @Query("SELECT * FROM users WHERE google_id = :googleId")
    suspend fun getUserByGoogleId(googleId: String): User?

    @Query("SELECT * FROM users WHERE email = :email")
    suspend fun getUserByEmail(email: String): User?

    @Query("SELECT * FROM users WHERE LOWER(username) = LOWER(:username)")
    suspend fun getUserByUsername(username: String): User?

    @Query("SELECT * FROM users WHERE LOWER(friend_id) = LOWER(:friendId)")
    suspend fun getUserByFriendId(friendId: String): User?

    @Query("SELECT COUNT(*) FROM users WHERE LOWER(username) = LOWER(:username) AND id != :excludeUserId")
    suspend fun checkUsernameExists(username: String, excludeUserId: String): Int

    @Query("SELECT COUNT(*) FROM users WHERE LOWER(friend_id) = LOWER(:friendId)")
    suspend fun checkFriendIdExists(friendId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    @Update
    suspend fun updateUser(user: User)

    @Query("UPDATE users SET is_logged_in = 0")
    suspend fun clearActiveSessions()

    @Query("UPDATE users SET is_logged_in = :isLoggedIn WHERE id = :userId")
    suspend fun setLoggedIn(userId: String, isLoggedIn: Boolean)

    @Query("SELECT * FROM users ORDER BY created_at DESC")
    fun getAllUsers(): Flow<List<User>>
}

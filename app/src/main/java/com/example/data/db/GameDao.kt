package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.Game
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {
    @Query("SELECT * FROM games ORDER BY title ASC")
    fun getAllGamesFlow(): Flow<List<Game>>

    @Query("SELECT * FROM games ORDER BY title ASC")
    suspend fun getAllGames(): List<Game>

    @Query("SELECT * FROM games WHERE id = :id")
    suspend fun getGameById(id: String): Game?

    @Query("SELECT * FROM games WHERE steamAppId = :appId LIMIT 1")
    suspend fun getGameBySteamAppId(appId: Int): Game?

    @Query("SELECT * FROM games WHERE LOWER(title) = LOWER(:title) LIMIT 1")
    suspend fun getGameByTitle(title: String): Game?

    @Query("SELECT * FROM games WHERE title LIKE '%' || :query || '%' OR genre LIKE '%' || :query || '%' ORDER BY title ASC")
    suspend fun searchGames(query: String): List<Game>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(game: Game)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(games: List<Game>)

    @Query("SELECT COUNT(*) FROM games")
    suspend fun getCount(): Int
}

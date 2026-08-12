package com.example.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [
        Index(value = ["username"], unique = true),
        Index(value = ["friend_id"], unique = true),
        Index(value = ["google_id"])
    ]
)
data class User(
    @PrimaryKey @ColumnInfo(name = "id") val id: String,
    @ColumnInfo(name = "google_id") val googleId: String = "",
    @ColumnInfo(name = "email") val email: String = "",
    @ColumnInfo(name = "display_name") val displayName: String = "",
    @ColumnInfo(name = "username") val username: String = "",
    @ColumnInfo(name = "friend_id") val friendId: String = "",
    @ColumnInfo(name = "avatar_url") val avatarUrl: String = "",
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "is_logged_in") val isLoggedIn: Boolean = true
)

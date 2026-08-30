package com.offplay.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String?,
    val thumbnailPath: String?,
    val dateCreated: Long,
    val songOrder: String // JSON array of song IDs
)

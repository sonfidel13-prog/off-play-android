package com.offplay.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "songs")
data class SongEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val artist: String,
    val album: String?,
    val filePath: String,
    val duration: Long, // in milliseconds
    val thumbnailPath: String?,
    val dateAdded: Long,
    val isDownloaded: Boolean = true,
    val youtubeVideoId: String?
)

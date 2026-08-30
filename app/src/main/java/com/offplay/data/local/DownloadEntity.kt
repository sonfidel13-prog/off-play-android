package com.offplay.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "downloads")
data class DownloadEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val youtubeVideoId: String,
    val title: String,
    val artist: String,
    val thumbnailUrl: String?,
    val status: DownloadStatus,
    val progress: Int = 0, // 0-100
    val filePath: String?,
    val errorMessage: String?,
    val dateStarted: Long,
    val dateCompleted: Long?
)

enum class DownloadStatus {
    PENDING,
    DOWNLOADING,
    PROCESSING,
    COMPLETED,
    FAILED,
    CANCELLED
}

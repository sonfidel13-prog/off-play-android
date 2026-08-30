package com.offplay.data.remote

data class YouTubeVideo(
    val videoId: String,
    val title: String,
    val artist: String,
    val thumbnailUrl: String,
    val duration: Long, // in seconds
    val viewCount: Long,
    val uploadDate: String?
)

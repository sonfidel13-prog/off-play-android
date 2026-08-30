package com.offplay.data.remote

import org.schabi.newpipe.extractor.NewPipe
import org.schabi.newpipe.extractor.ServiceList
import org.schabi.newpipe.extractor.stream.StreamInfoItem
import org.schabi.newpipe.extractor.search.SearchInfo
import org.schabi.newpipe.extractor.linkhandler.LinkHandlerFactory
import java.util.Locale

class YouTubeSearchEngine {

    init {
        // Initialize NewPipe with Android context (will be done in App class)
        try {
            NewPipe.init(DownloaderImpl.getInstance())
        } catch (e: Exception) {
            // Already initialized
        }
    }

    suspend fun search(query: String): List<YouTubeVideo> {
        return try {
            val service = ServiceList.YouTube
            val searchExtractor = service.getSearchExtractor(query)
            searchExtractor.fetchPage()
            
            searchExtractor.initialPage.items
                .filterIsInstance<StreamInfoItem>()
                .map { item ->
                    YouTubeVideo(
                        videoId = extractVideoId(item.url),
                        title = item.name ?: "Unknown",
                        artist = item.uploaderName ?: "Unknown Artist",
                        thumbnailUrl = item.thumbnails.firstOrNull()?.url ?: "",
                        duration = item.duration,
                        viewCount = item.viewCount,
                        uploadDate = item.uploadDate?.offsetDateTime()?.toString()
                    )
                }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun getVideoInfo(videoId: String): YouTubeVideo? {
        return try {
            val service = ServiceList.YouTube
            val streamExtractor = service.getStreamExtractor("https://www.youtube.com/watch?v=$videoId")
            streamExtractor.fetchPage()
            
            YouTubeVideo(
                videoId = videoId,
                title = streamExtractor.name ?: "Unknown",
                artist = streamExtractor.uploaderName ?: "Unknown Artist",
                thumbnailUrl = streamExtractor.thumbnails.firstOrNull()?.url ?: "",
                duration = streamExtractor.length,
                viewCount = streamExtractor.viewCount,
                uploadDate = streamExtractor.uploadDate?.offsetDateTime()?.toString()
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun extractVideoId(url: String): String {
        return url.substringAfter("v=").substringBefore("&").substringBefore("?")
    }
}

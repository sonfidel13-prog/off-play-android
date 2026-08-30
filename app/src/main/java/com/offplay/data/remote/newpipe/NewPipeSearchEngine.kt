package com.offplay.data.remote.newpipe

import com.offplay.data.remote.DownloaderImpl
import com.offplay.domain.models.ArtistPreview
import com.offplay.domain.models.PlaylistPreview
import com.offplay.domain.models.SearchFilter
import com.offplay.domain.models.SearchResult
import com.offplay.domain.models.SongPreview
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.schabi.newpipe.extractor.NewPipe
import org.schabi.newpipe.extractor.ServiceList
import org.schabi.newpipe.extractor.search.SearchInfo
import org.schabi.newpipe.extractor.stream.StreamInfoItem
import org.schabi.newpipe.extractor.channel.ChannelInfoItem
import org.schabi.newpipe.extractor.playlist.PlaylistInfoItem

/**
 * Wrapper singleton para NewPipeExtractor que proporciona funciones de búsqueda
 * sin necesidad de API Key de YouTube.
 */
object NewPipeSearchEngine {

    private var isInitialized = false

    /**
     * Inicializa NewPipe con el Downloader personalizado.
     * Debe llamarse una única vez, preferiblemente en Application.onCreate()
     */
    fun initialize() {
        if (!isInitialized) {
            try {
                NewPipe.init(DownloaderImpl.getInstance())
                isInitialized = true
            } catch (e: Exception) {
                // Ya está inicializado o error controlado
                e.printStackTrace()
            }
        }
    }

    /**
     * Realiza una búsqueda en YouTube usando NewPipeExtractor.
     * 
     * @param query El término de búsqueda
     * @param filter El tipo de contenido a buscar (todos, canciones, artistas, playlists)
     * @return Lista de resultados tipados (SongPreview, ArtistPreview, PlaylistPreview)
     */
    suspend fun search(query: String, filter: SearchFilter = SearchFilter.ALL): List<SearchResult> =
        withContext(Dispatchers.IO) {
            if (!isInitialized) {
                initialize()
            }

            if (query.isBlank()) {
                return@withContext emptyList()
            }

            try {
                val service = ServiceList.YouTube
                
                // Mapear nuestro filtro al filtro de NewPipe
                val searchExtractor = when (filter) {
                    SearchFilter.ARTISTS -> service.getSearchExtractor(query, listOf(org.schabi.newpipe.extractor.filter.Filter.CHANNELS))
                    SearchFilter.PLAYLISTS -> service.getSearchExtractor(query, listOf(org.schabi.newpipe.extractor.filter.Filter.PLAYLISTS))
                    SearchFilter.SONGS -> service.getSearchExtractor(query, listOf(org.schabi.newpipe.extractor.filter.Filter.VIDEOS))
                    SearchFilter.ALL -> service.getSearchExtractor(query)
                }
                
                searchExtractor.fetchPage()
                
                val items = searchExtractor.initialPage.items
                val results = mutableListOf<SearchResult>()

                for (item in items) {
                    when (item) {
                        is StreamInfoItem -> {
                            results.add(
                                SongPreview(
                                    id = extractVideoId(item.url),
                                    title = item.name ?: "Unknown",
                                    thumbnailUrl = item.thumbnails.firstOrNull()?.url ?: "",
                                    uploaderName = item.uploaderName ?: "Unknown Artist",
                                    duration = item.duration,
                                    viewCount = item.viewCount
                                )
                            )
                        }
                        is ChannelInfoItem -> {
                            results.add(
                                ArtistPreview(
                                    id = extractChannelId(item.url),
                                    title = item.name ?: "Unknown Artist",
                                    thumbnailUrl = item.thumbnails.firstOrNull()?.url ?: "",
                                    uploaderName = item.name ?: "Unknown Artist",
                                    subscriberCount = item.subscriberCount
                                )
                            )
                        }
                        is PlaylistInfoItem -> {
                            results.add(
                                PlaylistPreview(
                                    id = extractPlaylistId(item.url),
                                    title = item.name ?: "Unknown Playlist",
                                    thumbnailUrl = item.thumbnails.firstOrNull()?.url ?: "",
                                    uploaderName = item.uploaderName ?: "Unknown",
                                    videoCount = item.streamCount
                                )
                            )
                        }
                    }
                }

                results
            } catch (e: Exception) {
                e.printStackTrace()
                emptyList()
            }
        }

    /**
     * Obtiene información detallada de un video específico.
     */
    suspend fun getVideoInfo(videoId: String): SongPreview? = withContext(Dispatchers.IO) {
        try {
            val service = ServiceList.YouTube
            val streamExtractor = service.getStreamExtractor("https://www.youtube.com/watch?v=$videoId")
            streamExtractor.fetchPage()

            SongPreview(
                id = videoId,
                title = streamExtractor.name ?: "Unknown",
                thumbnailUrl = streamExtractor.thumbnails.firstOrNull()?.url ?: "",
                uploaderName = streamExtractor.uploaderName ?: "Unknown Artist",
                duration = streamExtractor.length,
                viewCount = streamExtractor.viewCount
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun extractVideoId(url: String): String {
        return url.substringAfter("v=").substringBefore("&").substringBefore("?")
    }

    private fun extractChannelId(url: String): String {
        return url.substringAfter("/channel/").substringAfter("/c/").substringAfter("/@")
            .substringBefore("/")
    }

    private fun extractPlaylistId(url: String): String {
        return url.substringAfter("list=").substringBefore("&").substringBefore("?")
    }
}

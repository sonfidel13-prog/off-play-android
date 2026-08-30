package com.offplay.domain.models

/**
 * Modelo de dominio para resultados de búsqueda de YouTube
 */
sealed class SearchResult {
    abstract val id: String
    abstract val title: String
    abstract val thumbnailUrl: String
    abstract val uploaderName: String
}

data class SongPreview(
    override val id: String,
    override val title: String,
    override val thumbnailUrl: String,
    override val uploaderName: String,
    val duration: Long, // en segundos
    val viewCount: Long
) : SearchResult()

data class ArtistPreview(
    override val id: String,
    override val title: String,
    override val thumbnailUrl: String,
    override val uploaderName: String,
    val subscriberCount: Long
) : SearchResult()

data class PlaylistPreview(
    override val id: String,
    override val title: String,
    override val thumbnailUrl: String,
    override val uploaderName: String,
    val videoCount: Int
) : SearchResult()

enum class SearchFilter {
    ALL,
    SONGS,
    ARTISTS,
    PLAYLISTS
}

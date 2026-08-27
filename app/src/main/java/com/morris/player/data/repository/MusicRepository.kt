package com.morris.player.data.repository

import com.morris.player.data.local.MediaStoreDataSource
import com.morris.player.domain.Track
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MusicRepository @Inject constructor(
    private val dataSource: MediaStoreDataSource
) {
    suspend fun getTracks(): List<Track> = dataSource.queryTracks()

    suspend fun search(query: String): List<Track> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return emptyList()
        return dataSource.queryTracks().filter { track ->
            track.title.lowercase().contains(q) ||
                track.artist.lowercase().contains(q) ||
                track.album.lowercase().contains(q)
        }
    }
}
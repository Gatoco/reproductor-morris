package com.morris.player.data.repository

import com.morris.player.data.local.dao.PlaylistDao
import com.morris.player.data.local.entities.PlaylistEntity
import com.morris.player.data.local.entities.PlaylistTrackEntity
import com.morris.player.domain.Playlist
import com.morris.player.domain.Track
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlaylistRepository @Inject constructor(
    private val playlistDao: PlaylistDao
) {
    fun observePlaylists(): Flow<List<Playlist>> =
        playlistDao.observePlaylists().map { list ->
            list.map { Playlist(it.id, it.name, it.createdAt) }
        }

    fun observePlaylistTracks(playlistId: Long): Flow<List<Track>> =
        playlistDao.observeTracksInPlaylist(playlistId).map { list ->
            list.map { entity ->
                Track(
                    id = entity.trackId,
                    title = entity.title,
                    artist = entity.artist,
                    album = entity.album,
                    durationMs = entity.durationMs,
                    data = entity.data,
                    mimeType = entity.mimeType,
                    albumArtUri = entity.albumArtUri
                )
            }
        }

    suspend fun createPlaylist(name: String): Long =
        playlistDao.insertPlaylist(PlaylistEntity(name = name, createdAt = System.currentTimeMillis()))

    suspend fun deletePlaylist(playlist: Playlist) =
        playlistDao.deletePlaylist(PlaylistEntity(id = playlist.id, name = playlist.name, createdAt = playlist.createdAt))

    suspend fun addTrackToPlaylist(playlistId: Long, track: Track) {
        playlistDao.insertPlaylistTrack(
            PlaylistTrackEntity(
                playlistId = playlistId,
                trackId = track.id,
                title = track.title,
                artist = track.artist,
                album = track.album,
                durationMs = track.durationMs,
                data = track.data,
                mimeType = track.mimeType,
                albumArtUri = track.albumArtUri,
                sortOrder = 0
            )
        )
    }

    suspend fun removeTrackFromPlaylist(playlistId: Long, trackId: Long) =
        playlistDao.removeTrackFromPlaylist(playlistId, trackId)
}
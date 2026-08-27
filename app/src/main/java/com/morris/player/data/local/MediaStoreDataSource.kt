package com.morris.player.data.local

import android.content.ContentUris
import android.provider.MediaStore
import com.morris.player.domain.Track
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MediaStoreDataSource @Inject constructor(
    private val context: android.content.Context
) {

    fun queryTracks(): List<Track> {
        val tracks = mutableListOf<Track>()
        val collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.DATA,
            MediaStore.Audio.Media.MIME_TYPE
        )
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"
        val sortOrder = "${MediaStore.Audio.Media.TITLE} ASC"

        context.contentResolver.query(collection, projection, selection, null, sortOrder)?.use { c ->
            val idCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val albumCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val durCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val dataCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
            val mimeCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.MIME_TYPE)

            while (c.moveToNext()) {
                val id = c.getLong(idCol)
                val mime = c.getString(mimeCol) ?: continue
                if (mime !in com.morris.player.util.AudioFormats.SUPPORTED_MIME_TYPES) continue
                val uri = ContentUris.withAppendedId(collection, id)
                tracks.add(
                    Track(
                        id = id,
                        title = c.getString(titleCol) ?: "Desconocido",
                        artist = c.getString(artistCol) ?: "Desconocido",
                        album = c.getString(albumCol) ?: "Desconocido",
                        durationMs = c.getLong(durCol),
                        data = c.getString(dataCol) ?: "",
                        mimeType = mime,
                        albumArtUri = uri.toString()
                    )
                )
            }
        }
        return tracks
    }
}
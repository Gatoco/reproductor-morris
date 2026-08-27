package com.morris.player.domain

data class Track(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val data: String,
    val mimeType: String,
    val albumArtUri: String?
)
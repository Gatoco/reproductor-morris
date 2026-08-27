package com.morris.player.util

object AudioFormats {
    val SUPPORTED_MIME_TYPES = arrayOf(
        "audio/mpeg",
        "audio/ogg",
        "audio/flac",
        "audio/aac",
        "audio/x-wav",
        "audio/wav",
        "audio/mp4",
        "audio/x-flac",
        "audio/x-aac"
    )

    val SUPPORTED_EXTENSIONS = setOf(
        "mp3", "ogg", "flac", "aac", "m4a", "wav"
    )
}
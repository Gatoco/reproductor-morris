package com.morris.player.ui.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.morris.player.domain.Track
import com.morris.player.service.PlaybackController
import com.morris.player.service.PlaybackState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val playbackController: PlaybackController
) : ViewModel() {

    val state: StateFlow<PlaybackState> = playbackController.state
        .stateIn(viewModelScope, SharingStarted.Eagerly, PlaybackState())

    fun playQueue(tracks: List<Track>, index: Int) = playbackController.playQueue(tracks, index)
    fun pause() = playbackController.pause()
    fun resume() = playbackController.resume()
    fun next() = playbackController.next()
    fun prev() = playbackController.prev()
    fun seekTo(ms: Long) = playbackController.seekTo(ms)
}
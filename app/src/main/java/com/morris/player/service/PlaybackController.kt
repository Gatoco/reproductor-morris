package com.morris.player.service

import android.content.ComponentName
import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.FutureCallback
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import com.morris.player.domain.Track
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlaybackController @Inject constructor(
    private val context: Context
) {

    private val _state = MutableStateFlow(PlaybackState())
    val state: StateFlow<PlaybackState> = _state.asStateFlow()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var positionJob: Job? = null
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var controller: MediaController? = null

    private val listener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _state.update { it.copy(isPlaying = isPlaying) }
            if (isPlaying) startPositionUpdates() else stopPositionUpdates()
        }

        override fun onPlaybackStateChanged(state: Int) {
            _state.update { current ->
                current.copy(
                    isBuffering = state == Player.STATE_BUFFERING,
                    durationMs = if (state == Player.STATE_READY) controller?.duration ?: 0L else 0L
                )
            }
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            val index = controller?.currentMediaItemIndex ?: -1
            val track = mediaItem?.let { item ->
                _state.value.queue.getOrNull(index)
                    ?: item.mediaId.toLongOrNull()?.let { id ->
                        _state.value.queue.firstOrNull { it.id == id }
                    }
            }
            _state.update { it.copy(currentTrack = track, currentIndex = index) }
        }
    }

    suspend fun connect() {
        if (controller != null) return
        val token = SessionToken(context, ComponentName(context, PlaybackService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        controllerFuture = future
        controller = future.awaitController().also {
            it.addListener(listener)
            _state.update { s ->
                s.copy(
                    isPlaying = it.isPlaying,
                    currentIndex = it.currentMediaItemIndex,
                    durationMs = it.duration.coerceAtLeast(0L)
                )
            }
        }
    }

    fun playQueue(tracks: List<Track>, startIndex: Int = 0) {
        val ctrl = controller ?: return
        val items = tracks.map { track ->
            MediaItem.Builder()
                .setMediaId(track.id.toString())
                .setUri(track.data)
                .build()
        }
        _state.update { it.copy(queue = tracks, currentIndex = startIndex, currentTrack = tracks.getOrNull(startIndex)) }
        ctrl.setMediaItems(items, startIndex, 0L)
        ctrl.prepare()
        ctrl.play()
    }

    fun play(track: Track) = playQueue(listOf(track), 0)

    fun pause() { controller?.pause() }
    fun resume() { controller?.play() }
    fun next() { controller?.seekToNext() }
    fun prev() { controller?.seekToPrevious() }
    fun seekTo(ms: Long) { controller?.seekTo(ms) }
    fun stop() {
        controller?.stop()
        _state.update { it.copy(isPlaying = false, positionMs = 0L) }
    }

    private fun startPositionUpdates() {
        positionJob?.cancel()
        positionJob = scope.launch {
            while (true) {
                val pos = controller?.currentPosition ?: 0L
                _state.update { it.copy(positionMs = pos) }
                delay(200)
            }
        }
    }

    private fun stopPositionUpdates() {
        positionJob?.cancel()
        positionJob = null
    }

    fun release() {
        stopPositionUpdates()
        controller?.removeListener(listener)
        controller?.release()
        controller = null
        controllerFuture?.let { MediaController.releaseFuture(it) }
        controllerFuture = null
    }
}

// ponytail: bridge ListenableFuture→suspend sin dependencias extra (CompletableDeferred + Futures.addCallback, ambos transitivos por Media3)
private suspend fun <T> ListenableFuture<T>.awaitController(): T {
    val deferred = CompletableDeferred<T>()
    Futures.addCallback(this, object : FutureCallback<T> {
        override fun onSuccess(result: T) { deferred.complete(result) }
        override fun onFailure(t: Throwable) { deferred.completeExceptionally(t) }
    }, MoreExecutors.directExecutor())
    return deferred.await()
}
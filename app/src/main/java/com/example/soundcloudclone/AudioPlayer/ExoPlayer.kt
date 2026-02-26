package com.example.soundcloudclone.AudioPlayer

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.core.net.toUri
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import kotlinx.coroutines.guava.await


object AudioPlayer {

    private var controller: MediaController? = null

    private val _progress = MutableStateFlow(0f)
    val progress: StateFlow<Float> = _progress

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying

    private val _currentMediaItem = MutableStateFlow<MediaItem?>(null)
    val currentMediaItem: StateFlow<MediaItem?> = _currentMediaItem

    private var progressJob: Job? = null

    @OptIn(UnstableApi::class)
    suspend fun init(context: Context) {

        if (controller != null) return

        val sessionToken = SessionToken(
            context,
            ComponentName(context, PlaybackService::class.java)
        )

        controller = MediaController.Builder(context, sessionToken)
            .buildAsync()
            .await()

        controller?.addListener(object : Player.Listener {

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                _isPlaying.value = isPlaying

                if (isPlaying) startProgressUpdates()
                else stopProgressUpdates()
            }

            override fun onMediaItemTransition(
                mediaItem: MediaItem?,
                reason: Int
            ) {
                _currentMediaItem.value = mediaItem
            }
        })
    }

    fun play(mediaItem: MediaItem) {
        controller?.apply {
            setMediaItem(mediaItem)
            prepare()
            play()
        }
    }

    fun pause() = controller?.pause()

    fun resume() = controller?.play()

    private fun startProgressUpdates() {
        if (progressJob?.isActive == true) return

        progressJob = CoroutineScope(Dispatchers.Main).launch {
            while (isActive) {
                controller?.let { player ->
                    val duration = player.duration
                    if (duration > 0) {
                        _progress.value =
                            player.currentPosition.toFloat() / duration
                    }
                }
                delay(500)
            }
        }
    }

    private fun stopProgressUpdates() {
        progressJob?.cancel()
        progressJob = null
    }
}

//object AudioPlayer {
//    private var exoPlayer: ExoPlayer? = null
//    private var mediaSession: MediaSession? = null
//    private val coroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
//
//    private val _progress = MutableStateFlow(0f)
//    val progress: StateFlow<Float> = _progress
//
//    private val _isPlayRequested = MutableStateFlow(false) // то, что выбрал пользователь
//    val isPlayRequested: StateFlow<Boolean> = _isPlayRequested
//
//    private val _currentUrl = MutableStateFlow<String?>(null)
//    val currentUrl: StateFlow<String?> = _currentUrl
//
//
//    private val _isActuallyPlaying = MutableStateFlow(false) // фактическое воспроизведение
//    val isActuallyPlaying: StateFlow<Boolean> = _isActuallyPlaying
//
//    private var progressJob: Job? = null
//
//    fun init(context: Context) {
//        if (exoPlayer == null) {
//            exoPlayer = ExoPlayer.Builder(context).build().also { player ->
//
//                mediaSession = MediaSession.Builder(context, player).build()
//
//                player.addListener(object : Player.Listener {
//                    override fun onIsPlayingChanged(isPlayingNow: Boolean) {
//                        _isActuallyPlaying.value = isPlayingNow
//                        if (isPlayingNow) startProgressUpdates()
//                        else stopProgressUpdates()
//                    }
//                })
//            }
//        }
//    }
//
//    fun play(url: String, title: String?, artist: String?, cover: String) {
//        _isPlayRequested.value = true
//        _currentUrl.value = url
//
//        coroutineScope.launch(Dispatchers.Main) {
//            exoPlayer?.apply {
//
//                val metadata = MediaMetadata.Builder()
//                    .setTitle(title)
//                    .setArtist(artist)
//                    .setArtworkUri(cover.toUri())
//                    .build()
//
//                val mediaItem = MediaItem.Builder()
//                    .setUri(url)
//                    .setMediaMetadata(metadata)
//                    .build()
//
//                setMediaItem(mediaItem)
//                prepare()
//                play()
//            }
//        }
//    }
//
//    fun pause() {
//        _isPlayRequested.value = false
//        coroutineScope.launch(Dispatchers.Main) {
//            exoPlayer?.pause()
//        }
//    }
//
//    fun resume() {
//        _isPlayRequested.value = true
//        coroutineScope.launch(Dispatchers.Main) {
//            exoPlayer?.play()
//        }
//    }
//
//    fun release() {
//        _isPlayRequested.value = false
//        coroutineScope.cancel()
//
//        // 2. Освобождаем сессию
//        mediaSession?.release()
//        mediaSession = null
//
//        exoPlayer?.release()
//        exoPlayer = null
//    }
//
//    fun getMediaSession() = mediaSession
//
//    private fun startProgressUpdates() {
//        if (progressJob?.isActive == true) return
//        progressJob = coroutineScope.launch(Dispatchers.Main) {
//            while (isActive) {
//                exoPlayer?.let { player ->
//                    val duration = player.duration.takeIf { it > 0 } ?: return@let
//                    val current = player.currentPosition
//                    _progress.emit(current.toFloat() / duration)
//                }
//                delay(500L)
//            }
//        }
//    }
//
//    private fun stopProgressUpdates() {
//        progressJob?.cancel()
//        progressJob = null
//    }
//}

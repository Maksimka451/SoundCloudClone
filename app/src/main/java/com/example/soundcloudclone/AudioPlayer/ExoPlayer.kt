package com.example.soundcloudclone.AudioPlayer

import android.content.Context
import android.util.Log
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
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

object AudioPlayer {
    private var exoPlayer: ExoPlayer? = null
    private val coroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val _progress = MutableStateFlow(0f)
    val progress: StateFlow<Float> = _progress

    private val _isPlayRequested = MutableStateFlow(false) // то, что выбрал пользователь
    val isPlayRequested: StateFlow<Boolean> = _isPlayRequested

    private val _currentUrl = MutableStateFlow<String?>(null)
    val currentUrl: StateFlow<String?> = _currentUrl


    private val _isActuallyPlaying = MutableStateFlow(false) // фактическое воспроизведение
    val isActuallyPlaying: StateFlow<Boolean> = _isActuallyPlaying

    private var progressJob: Job? = null

    fun init(context: Context) {
        if (exoPlayer == null) {
            exoPlayer = ExoPlayer.Builder(context).build().also { player ->
                player.addListener(object : Player.Listener {
                    override fun onIsPlayingChanged(isPlayingNow: Boolean) {
                        _isActuallyPlaying.value = isPlayingNow
                        if (isPlayingNow) startProgressUpdates()
                        else stopProgressUpdates()
                    }
                })
            }
        }
    }

    fun play(url: String) {
        _isPlayRequested.value = true
        _currentUrl.value = url
        coroutineScope.launch(Dispatchers.Main) {
            exoPlayer?.apply {
                setMediaItem(MediaItem.fromUri(url))
                prepare()
                play()
            }
        }
    }

    fun pause() {
        _isPlayRequested.value = false
        coroutineScope.launch(Dispatchers.Main) {
            exoPlayer?.pause()
        }
    }

    fun resume() {
        _isPlayRequested.value = true
        coroutineScope.launch(Dispatchers.Main) {
            exoPlayer?.play()
        }
    }

    fun release() {
        _isPlayRequested.value = false
        coroutineScope.cancel()
        exoPlayer?.release()
        exoPlayer = null
    }

    private fun startProgressUpdates() {
        if (progressJob?.isActive == true) return
        progressJob = coroutineScope.launch(Dispatchers.Main) {
            while (isActive) {
                exoPlayer?.let { player ->
                    val duration = player.duration.takeIf { it > 0 } ?: return@let
                    val current = player.currentPosition
                    _progress.emit(current.toFloat() / duration)
                }
                delay(500L)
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
//    private val coroutineScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
//
//    private val _progress = MutableStateFlow(0f) // 0.0 .. 1.0
//    val progress: StateFlow<Float> = _progress
//
//    private val _isPlaying = MutableStateFlow(false)
//    val isPlaying: StateFlow<Boolean> = _isPlaying
//
//    private var progressJob: Job? = null
//
//    fun init(context: Context) {
//        if (exoPlayer == null) {
//            exoPlayer = ExoPlayer.Builder(context).build().also { player ->
//                player.addListener(object : Player.Listener {
//                    override fun onIsPlayingChanged(isPlayingNow: Boolean) {
//                        _isPlaying.value = isPlayingNow
//
//                        if (isPlayingNow) {
//                            startProgressUpdates()
//                        } else {
//                            stopProgressUpdates()
//                        }
//                    }
//                })
//            }
//        }
//    }
//
//    fun play(url: String) {
//        val mediaItem = MediaItem.fromUri(url)
//        exoPlayer?.apply {
//            setMediaItem(mediaItem)
//            prepare()
//            play()
//        }
//    }
//
//    fun pause() {
//        exoPlayer?.pause()
//        // _isPlaying будет обновлён через listener
//    }
//
//    fun resume() {
//        exoPlayer?.play()
//        // _isPlaying будет обновлён через listener
//    }
//
//    fun release() {
//        stopProgressUpdates()
//        coroutineScope.cancel()
//        exoPlayer?.release()
//        exoPlayer = null
//    }
//
//    private fun startProgressUpdates() {
//        if (progressJob?.isActive == true) return // Уже идёт
//
//        progressJob = coroutineScope.launch(Dispatchers.Main) {
//            while (isActive) {
//                exoPlayer?.let { player ->
//                    val duration = player.duration.coerceAtLeast(1)
//                    val current = player.currentPosition
//                    val progress = current.toFloat() / duration
//                    _progress.emit(progress)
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

package com.example.soundcloudclone.ui.Models.PlayerViewModel

import android.util.Log
import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import com.example.soundcloudclone.AudioPlayer.AudioPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

class PlayerViewModel : ViewModel() {

    private val _currentTrack = MutableStateFlow<TrackUiModel?>(null)
    val currentTrack: StateFlow<TrackUiModel?> = _currentTrack

    val isPlaying = AudioPlayer.isPlaying
    val progress = AudioPlayer.progress

    fun playTrack(track: TrackUiModel) {
        _currentTrack.value = track

        Log.d("PlayerVM", "title=${track.title}")
        Log.d("PlayerVM", "audioUrl=${track.audioUrl}")
        Log.d("PlayerVM", "coverUrl=${track.coverUrl}")

        val mediaItem = MediaItem.Builder()
            .setUri(track.audioUrl)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(track.title)
                    .setArtist(track.artist)
                    .setArtworkUri(track.coverUrl.toUri())
                    .build()
            )
            .build()

        AudioPlayer.play(mediaItem)
    }

    fun togglePlayPause() {
        if (isPlaying.value) {
            AudioPlayer.pause()
        } else {
            AudioPlayer.resume()
        }
    }

}
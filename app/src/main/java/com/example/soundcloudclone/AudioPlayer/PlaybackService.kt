package com.example.soundcloudclone.AudioPlayer

import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.DefaultMediaNotificationProvider
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService

@UnstableApi
class PlaybackService : MediaSessionService() {

    private lateinit var player: ExoPlayer
    private lateinit var mediaSession: MediaSession

    override fun onCreate() {
        super.onCreate()

        // Создаём ExoPlayer
        player = ExoPlayer.Builder(this).build()

        // Создаём MediaSession
        mediaSession = MediaSession.Builder(this, player)
            .build()

        // Делаем сервис foreground автоматически
        setMediaNotificationProvider(
            DefaultMediaNotificationProvider(this)
        )
    }

    // 4️⃣ Возвращаем сессию системе
    override fun onGetSession(
        controllerInfo: MediaSession.ControllerInfo
    ): MediaSession = mediaSession

    override fun onDestroy() {
        mediaSession.release()
        player.release()
        super.onDestroy()
    }
}
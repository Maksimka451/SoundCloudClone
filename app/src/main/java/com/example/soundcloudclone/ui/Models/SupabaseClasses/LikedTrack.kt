package com.example.soundcloudclone.ui.Models.SupabaseClasses

import kotlinx.serialization.Serializable

@Serializable
class LikedTrack (
    val id: String?,//+
    val user_id: String?,//+
    var track_id: String?,//+
    val tracks: TrackInfo,
)

@Serializable
data class TrackInfo(
    val title: String,//+
    val audio_url: String?,//+
    val cover_url: String?,//+
    val users: UserNickname,//+
)

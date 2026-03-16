package com.example.soundcloudclone.ui.Models.SupabaseClasses

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Immutable
@Serializable
class TrackWithUsername (
    val id: String?, //!!!!!!!!!!!!
    val title: String?,
    var artist_id: String?,
    val album_id: String?,
    val genre: String?,
    val description: String?,
    val audio_url: String?,
    val cover_url: String?,
    val length: String?,
    val listeners: String?,
    val users: UserNickname
)

@Serializable
data class UserNickname(
    val nickname: String
)
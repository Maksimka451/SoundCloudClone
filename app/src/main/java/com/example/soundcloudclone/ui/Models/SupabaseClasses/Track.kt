package com.example.soundcloudclone.ui.Models.SupabaseClasses

import kotlinx.serialization.Serializable

@Serializable
class Track(
    val title: String?,
    var artist_id: String?,
    val album_id: String?,
    val genre: String?,
    val description: String?,
    val audio_url: String?,
    val cover_url: String?,
    val length: String?,
    val listeners: String?,
    )
{
}
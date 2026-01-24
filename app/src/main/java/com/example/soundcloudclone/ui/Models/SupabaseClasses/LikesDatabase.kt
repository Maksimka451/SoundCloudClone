package com.example.soundcloudclone.ui.Models.SupabaseClasses

import kotlinx.serialization.Serializable

@Serializable
class LikesDatabase(
    val user_id: String?,
    val entity_type: String?,
    val entity_id: String?,
    val track_id: String?
)
{
}
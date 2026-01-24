package com.example.soundcloudclone.ui.Models.SupabaseClasses

import kotlinx.datetime.Instant
import kotlinx.serialization.Serializable

@Serializable
class NewUser(
    val id: String?,
    val email: String?,
    val created_at: Instant?,
    val nickname: String?
) {
}
package com.example.soundcloudclone.room.entities

import androidx.compose.runtime.Immutable
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Immutable
@Entity(
    tableName = "likes"
)
data class LikeEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "user_id") val userId: String,
    val entity_type: String,
    val entity_id: String,
    @ColumnInfo(name = "track_id") val trackId: String,
    val title: String,
    val audio_url: String,
    val cover_url: String,
    val artist_nickname: String
)

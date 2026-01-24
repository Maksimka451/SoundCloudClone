package com.example.soundcloudclone.room.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "tracks",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["artist_id"],
            onDelete = ForeignKey.CASCADE
        )
        // Альбом можно добавить аналогично, если есть таблица albums
    ],
    indices = [Index(value = ["artist_id"])]
)
data class TrackEntity(
    @PrimaryKey val id: String,
    val title: String?,
    val audio_url: String?,
    @ColumnInfo(name = "artist_id") val artistId: String,
    val created_at: String,
    val album_id: String?, // пока без связи
    val genre: String?,
    val description: String?,
    val cover_url: String?,
    val lenght: String?,
    val listeners: String?
)

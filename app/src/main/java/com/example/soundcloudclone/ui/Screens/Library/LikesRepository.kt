package com.example.soundcloudclone.ui.Screens.Library

import android.util.Log
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.example.soundcloudclone.room.RoomLikesRepository
import com.example.soundcloudclone.room.entities.LikeEntity
import com.example.soundcloudclone.ui.Models.PlayerViewModel.TrackUiModel
import com.example.soundcloudclone.ui.Models.SupabaseClasses.LikedTrack
import com.example.soundcloudclone.ui.Models.SupabaseClasses.LikesDatabase
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow


class LikesRepository(
    private val supabase: SupabaseClient,
    private val roomRepository: RoomLikesRepository
) {

    private val _likes = MutableStateFlow<List<LikeEntity>>(emptyList())
    val likes: StateFlow<List<LikeEntity>> = _likes

    suspend fun loadLikes(userId: String) {
        val localLikes = roomRepository.getLikesForUser(userId).orEmpty()

        Log.d("LikesRepo", "localLikes = $localLikes")

        if (localLikes.isNotEmpty()) {
            _likes.value = localLikes
        } else {
            Log.d("LikesRepo", "localLikes is empty, syncing from server")
            syncFromServer(userId)
        }
    }

    suspend fun syncFromServer(userId: String) {
        try {
            val response = supabase
                .from("likes")
                .select(
                    Columns.raw(
                        """*, tracks(title, audio_url, cover_url, users(nickname))"""
                    )
                ) {
                    filter {
                        eq("user_id", userId)
                    }
                }

            val serverTracks = response.decodeList<LikedTrack>()

            val entities = serverTracks.mapNotNull { likedTrack ->
                val track = likedTrack.tracks

                if (
                    likedTrack.id != null &&
                    likedTrack.track_id != null &&
                    track.audio_url != null &&
                    track.cover_url != null
                ) {
                    LikeEntity(
                        id = likedTrack.id.toString(),
                        userId = userId,
                        entity_type = "track",
                        entity_id = "1",
                        trackId = likedTrack.track_id.toString(),
                        title = track.title,
                        audio_url = track.audio_url,
                        cover_url = track.cover_url,
                        artist_nickname = track.users.nickname
                    )
                } else {
                    null
                }
            }

            roomRepository.insertLikesForUser(entities)
            _likes.value = entities

        } catch (e: Exception) {
            Log.e("LikesRepo", "sync error ${e.message}")
        }
    }

    suspend fun toggleLike(
        track: TrackUiModel,
        userId: String
    ) {
        val liked = _likes.value.any { it.trackId == track.id }

        if (liked) {
            supabase
                .from("likes")
                .delete {
                    filter {
                        eq("track_id", track.id)
                        eq("user_id", userId)
                    }
                }

            roomRepository.deleteByTrackId(track.id)

            _likes.value = _likes.value.filterNot { it.trackId == track.id }

        } else {
            val like = LikesDatabase(
                user_id = userId,
                entity_type = "track",
                entity_id = "1",
                track_id = track.id
            )

            supabase.from("likes").insert(like)

            val entity = LikeEntity(
                id = track.id,
                userId = userId,
                entity_type = "track",
                entity_id = "1",
                trackId = track.id,
                title = track.title,
                audio_url = track.audioUrl,
                cover_url = track.coverUrl,
                artist_nickname = track.artist
            )

            roomRepository.insertLikesForUser(listOf(entity))

            _likes.value = _likes.value + entity
        }
    }

    fun getLikedTracksPager(userId: String): Flow<PagingData<LikedTrack>> {
        return Pager(
            config = PagingConfig(
                pageSize = LIKES_PAGE_SIZE,
                initialLoadSize = LIKES_PAGE_SIZE,
                prefetchDistance = 5,
                enablePlaceholders = false
            ),
            pagingSourceFactory = {
                LikesPagingSource(
                    supabase = supabase,
                    userId = userId
                )
            }
        ).flow
    }
}


//class LikesRepository(
//
//    private val supabase: SupabaseClient,
//    private val roomRepository: RoomLikesRepository
//
//) {
//
//    private val _likes = MutableStateFlow<List<LikeEntity>>(emptyList())
//    val likes: StateFlow<List<LikeEntity>> = _likes
//
//    suspend fun loadLikes(userId: String) {
//
//        val localLikes = roomRepository.getLikesForUser(userId)
//
//        Log.d("Likes3", localLikes.toString())
//
//        if (localLikes!!.isNotEmpty()) {
//
//            _likes.value = localLikes
//
//        } else {
//
//            Log.d("Likes3", "localLikes is empty")
//            syncFromServer(userId)
//
//        }
//    }
//
//    suspend fun syncFromServer(userId: String) {
//
//        try {
//
//            val response = supabase
//                .from("likes")
//                .select(
//                    Columns.raw(
//                        """*, tracks(title, audio_url, cover_url, users(nickname))"""
//                    )
//                ) {
//                    filter {
//                        eq("user_id", userId)
//                    }
//                }
//
//            val serverTracks = response.decodeList<LikedTrack>()
//
//            val entities = serverTracks.map {
//
//                LikeEntity(
//                    id = it.id.toString(),
//                    userId = userId,
//                    entity_type = "track",
//                    entity_id = "1",
//                    trackId = it.track_id.toString(),
//                    title = it.tracks.title,
//                    audio_url = it.tracks.audio_url!!,
//                    cover_url = it.tracks.cover_url!!,
//                    artist_nickname = it.tracks.users.nickname
//                )
//            }
//
//            roomRepository.insertLikesForUser(entities)
//
//            _likes.value = entities
//
//        } catch (e: Exception) {
//
//            Log.e("LikesRepo", "sync error ${e.message}")
//
//        }
//    }
//
//    suspend fun toggleLike(
//        track: TrackUiModel,
//        userId: String
//    ) {
//
//        val liked = _likes.value.any { it.trackId == track.id }
//
//        if (liked) {
//
//            supabase
//                .from("likes")
//                .delete {
//                    filter {
//                        eq("track_id", track.id)
//                        eq("user_id", userId)
//                    }
//                }
//
//            //roomRepository.deleteLikesForUser(track.id)
//
//            _likes.value =
//                _likes.value.filterNot { it.trackId == track.id }
//
//        } else {
//
//            val like = LikesDatabase(
//                user_id = userId,
//                entity_type = "track",
//                entity_id = "1",
//                track_id = track.id
//            )
//
//            supabase.from("likes").insert(like)
//
//            val entity = LikeEntity(
//                id = track.id,
//                userId = userId,
//                entity_type = "track",
//                entity_id = "1",
//                trackId = track.id,
//                title = track.title,
//                audio_url = track.audioUrl,
//                cover_url = track.coverUrl,
//                artist_nickname = track.artist
//            )
//
//            roomRepository.insertLikesForUser(listOf(entity))
//
//            _likes.value = _likes.value + entity
//        }
//    }
//
//    fun getLikedTracksPager(userId: String): Flow<PagingData<LikedTrack>> {
//
//        return Pager(
//
//            config = PagingConfig(
//                pageSize = 20,
//                prefetchDistance = 5,
//                enablePlaceholders = false
//            ),
//
//            pagingSourceFactory = {
//                LikesPagingSource(supabase, userId)
//            }
//
//        ).flow
//
//    }
//
//    fun isTrackLiked(trackId: String): Flow<Boolean> {
//        return roomRepository.isTrackLiked(trackId)
//    }
//}
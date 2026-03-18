package com.example.soundcloudclone.room

import com.example.soundcloudclone.room.dao.LikeDao
import com.example.soundcloudclone.room.entities.LikeEntity
import kotlinx.coroutines.flow.Flow

class RoomLikesRepository(private val dao: LikeDao) {

    suspend fun insertLikesForUser(likes: List<LikeEntity>) {
        dao.insertLikesForUser(likes)
    }

    suspend fun getLikesForUser(userId: String): List<LikeEntity>? {
        return dao.getLikesForUser(userId)
    }

    suspend fun deleteLikesForUser(like: LikeEntity) {
        dao.deleteLike(like)
    }

    fun isTrackLiked(trackId: String): Flow<Boolean> {
        return dao.isTrackLiked(trackId)
    }

}
package com.example.soundcloudclone.room.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.soundcloudclone.room.entities.LikeEntity

@Dao
interface LikeDao {

    @Query("SELECT * FROM likes")
    suspend fun getAllLikes(): List<LikeEntity>

    @Query("SELECT * FROM likes WHERE user_id = :userId")
    suspend fun getLikesForUser( userId: String): List<LikeEntity>?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLikesForUser(likes: List<LikeEntity>)

    @Delete
    suspend fun deleteLike(like: LikeEntity)
}

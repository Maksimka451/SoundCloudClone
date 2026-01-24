package com.example.soundcloudclone.room

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.soundcloudclone.room.dao.LikeDao
import com.example.soundcloudclone.room.dao.TrackDao
import com.example.soundcloudclone.room.dao.UserDao
import com.example.soundcloudclone.room.entities.LikeEntity
import com.example.soundcloudclone.room.entities.TrackEntity
import com.example.soundcloudclone.room.entities.UserEntity

@Database(
    entities = [TrackEntity::class, UserEntity::class, LikeEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun trackDao(): TrackDao
    abstract fun userDao(): UserDao
    abstract fun likeDao(): LikeDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "soundcloud_clone_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}

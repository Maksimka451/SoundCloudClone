package com.example.soundcloudclone.room

import android.util.Log
import com.example.soundcloudclone.room.dao.UserDao
import com.example.soundcloudclone.room.entities.UserEntity

class CurrentUserRepository(private val dao: UserDao) {

    suspend fun saveOrUpdateIfChanged(newUser: UserEntity) {
        val existingUser = dao.getCurrentUser()

        if (existingUser == null) {
            dao.insert(newUser)
        } else if (
            existingUser.id != newUser.id ||
            existingUser.email != newUser.email ||
            existingUser.created_at != newUser.created_at
        ) {
            dao.updateCurrentUser(newUser)
        }
        // Если пользователь точно такой же — ничего не делаем
    }

    suspend fun getUser(): UserEntity? {
        return dao.getCurrentUser()
        Log.d("ViewModel45", "getUser() = ${dao.getCurrentUser()?.email}")
    }

    suspend fun clearUser(user: UserEntity) {
        dao.clearCurrentUser(user)
    }
}

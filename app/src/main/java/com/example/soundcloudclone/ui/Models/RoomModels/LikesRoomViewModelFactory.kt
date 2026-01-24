package com.example.soundcloudclone.ui.Models.RoomModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.soundcloudclone.room.LikesRepository

class LikesRoomViewModelFactory(
    private val likesRepository: LikesRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LikesRoomViewModel::class.java)) {
            return LikesRoomViewModel(likesRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
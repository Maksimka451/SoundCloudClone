package com.example.soundcloudclone.ui.Models.RoomModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.soundcloudclone.room.CurrentUserRepository

class CurrentUserViewModelFactory(
    private val userRepository: CurrentUserRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CurrentUserViewModel::class.java)) {
            return CurrentUserViewModel(userRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}


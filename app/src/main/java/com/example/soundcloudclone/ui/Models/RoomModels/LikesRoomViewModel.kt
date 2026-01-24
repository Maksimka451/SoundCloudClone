package com.example.soundcloudclone.ui.Models.RoomModels

import android.util.Log
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.soundcloudclone.room.LikesRepository
import com.example.soundcloudclone.room.entities.LikeEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class LikesRoomViewModel(private val repository: LikesRepository): ViewModel() {

    private val _likes = MutableStateFlow<List<LikeEntity?>>(value = emptyList())
    val likes : StateFlow<List<LikeEntity?>> = _likes

    fun insertLikesForUser(userId: String, likes: List<LikeEntity>) {
        viewModelScope.launch {
            if(userId != null && likes.isNotEmpty()) {
                repository.insertLikesForUser(likes)
                _likes.value = likes
                Log.d("LikeRoomVM", likes.first().toString())
                Log.d("LikeRoomVM", likes.last().toString())
            }
        }
    }

    fun loadLikesIfNeeded(userId: String, serverLikes: List<LikeEntity>) {
        viewModelScope.launch {
            val localLikes = repository.getLikesForUser(userId)
            if (localLikes.isNullOrEmpty()) {
                repository.insertLikesForUser(serverLikes)
                _likes.value = serverLikes
            } else {
                _likes.value = localLikes
            }
        }
    }

    fun loadLikesForUser(userId: String) {
        viewModelScope.launch {
            val result = repository.getLikesForUser(userId)
            _likes.value = result ?: emptyList()
        }
    }
}
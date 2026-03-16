package com.example.soundcloudclone.ui.Screens.Library

import android.util.Log
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.soundcloudclone.ui.Models.PlayerViewModel.TrackUiModel
import com.example.soundcloudclone.ui.Models.SupabaseClasses.LikedTrack
import com.example.soundcloudclone.ui.Models.SupabaseClasses.LikesDatabase
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LikesViewModel(

    private val repository: LikesRepository,
    private val userId: String

) : ViewModel() {

    val likedTracks = repository.likes

    val listState = LazyListState()

    init {

        viewModelScope.launch {

            Log.d("Likes2", likedTracks.value.toString())
            Log.d("Likes2", "USERID = $userId")
            repository.loadLikes(userId)
            Log.d("Likes2", likedTracks.value.toString())
        }

    }

    fun toggleLike(track: TrackUiModel) {

        viewModelScope.launch {

            repository.toggleLike(track, userId)

        }

    }

    fun isTrackLiked(trackId: String?): Boolean {

        return likedTracks.value.any {
            it.trackId == trackId
        }

    }
}
package com.example.soundcloudclone.ui.Screens.Library

import android.util.Log
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.example.soundcloudclone.ui.Models.PlayerViewModel.TrackUiModel
import com.example.soundcloudclone.ui.Models.SupabaseClasses.LikedTrack
import com.example.soundcloudclone.ui.Models.SupabaseClasses.LikesDatabase
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.any
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LikesViewModel(

    private val repository: LikesRepository,
    private val userId: String

) : ViewModel() {

    val likedTracks = repository
        .getLikedTracksPager(userId)
        .cachedIn(viewModelScope)

    private val _likedIds = MutableStateFlow<Set<String>>(emptySet())
    val likedIds: StateFlow<Set<String>> = _likedIds

    val listState = LazyListState()

    init {

        viewModelScope.launch {

            //Log.d("Likes2", likedTracks.value.toString())
            Log.d("Likes2", "USERID = $userId")
            repository.loadLikes(userId)
            //Log.d("Likes2", likedTracks.value.toString())

            repository.likes.collect { list ->

                _likedIds.value = list.map { it.trackId }.toSet()

            }
        }

    }

    fun toggleLike(track: TrackUiModel) {

        viewModelScope.launch {

            repository.toggleLike(track, userId)

        }

    }


    fun isTrackLiked(trackId: String): Boolean {
        return _likedIds.value.contains(trackId)
    }
}
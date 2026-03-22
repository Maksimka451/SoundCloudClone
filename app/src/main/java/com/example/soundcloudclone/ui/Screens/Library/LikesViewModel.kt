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
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.any
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch

class LikesViewModel(
    private val repository: LikesRepository,
    private val userId: String
) : ViewModel() {

    private val refreshTrigger = MutableStateFlow(0)

    @OptIn(ExperimentalCoroutinesApi::class)
    val likedTracks = refreshTrigger
        .flatMapLatest {
            repository.getLikedTracksPager(userId)
        }
        .cachedIn(viewModelScope)

    private val _likedIds = MutableStateFlow<Set<String>>(emptySet())
    val likedIds: StateFlow<Set<String>> = _likedIds

    val listState = LazyListState()
    var lastVisibleItemIndex = 0
    var lastVisibleItemOffset = 0

    init {
        viewModelScope.launch {
            Log.d("LikesVM", "USERID = $userId")

            repository.loadLikes(userId)

            repository.likes.collect { list ->
                _likedIds.value = list.map { it.trackId }.toSet()
            }
        }
    }

    fun toggleLike(track: TrackUiModel) {
        viewModelScope.launch {
            val current = _likedIds.value.toMutableSet()
            val isLiked = current.contains(track.id)

            if (isLiked) {
                current.remove(track.id)
            } else {
                current.add(track.id)
            }

            _likedIds.value = current

            repository.toggleLike(track, userId)

            refreshTrigger.value++
        }
    }
}



//class LikesViewModel(
//
//    private val repository: LikesRepository,
//    private val userId: String
//
//) : ViewModel() {
//
//    private val refreshTrigger = MutableStateFlow(0)
//
//    @OptIn(ExperimentalCoroutinesApi::class)
//    val likedTracks = refreshTrigger.flatMapLatest {
//        repository.getLikedTracksPager(userId)}
//            .cachedIn(viewModelScope)
//
//
//
//    private val _likedIds = MutableStateFlow<Set<String>>(emptySet())
//    val likedIds: StateFlow<Set<String>> = _likedIds
//
//    val listState = LazyListState()
//
//    init {
//
//        viewModelScope.launch {
//
//            //Log.d("Likes2", likedTracks.value.toString())
//            Log.d("Likes2", "USERID = $userId")
//            repository.loadLikes(userId)
//            //Log.d("Likes2", likedTracks.value.toString())
//
//            repository.likes.collect { list ->
//
//                _likedIds.value = list.map { it.trackId }.toSet()
//
//            }
//        }
//
//    }
//
//    fun toggleLike(track: TrackUiModel) {
//
//        viewModelScope.launch {
//
//            val current = _likedIds.value.toMutableSet()
//
//            val isLiked = current.contains(track.id)
//
//            // ⚡ МГНОВЕННО обновляем UI
//            if (isLiked) {
//                current.remove(track.id)
//            } else {
//                current.add(track.id)
//            }
//
//            _likedIds.value = current
//
//            repository.toggleLike(track, userId)
//
//            refreshTrigger.value++
//
//        }
//
//    }


//    fun isTrackLiked(trackId: String): Boolean {
//        return _likedIds.value.contains(trackId)
//    }
//}
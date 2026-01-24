package com.example.soundcloudclone.ui.Screens.Library

import android.util.Log
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.soundcloudclone.ui.Models.SupabaseClasses.LikedTrack
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LikesViewModel(private val supabase: SupabaseClient, private val userID: String) : ViewModel() {

    private val _likesTracks = MutableStateFlow<List<LikedTrack>>(emptyList())
    val likesTracks: StateFlow<List<LikedTrack>> = _likesTracks.asStateFlow()

    val listState = LazyListState()

    init {
        viewModelScope.launch {
            val fetched = fetchLikedTracks(supabase, userID)
            _likesTracks.value = fetched
        }
    }

    private suspend fun fetchLikedTracks(supabase: SupabaseClient, userID: String): List<LikedTrack> {
        Log.d("FETCH", "Start fetchLikedTracks for user: $userID")
        return try {
            Log.d("Likes", userID)
            val response = supabase
                .from("likes")
                .select(
                    Columns.raw(
                        """*, tracks(title, audio_url, cover_url, users(nickname))""")
                ){
                    filter {
                        eq("user_id", userID)
                    }
                }
            Log.d("FETCH", "Supabase response: $response")
                response.decodeList<LikedTrack>()
        } catch (e: Exception) {
            Log.e("FETCH", "Exception in fetchLikedTracks: ${e.message}")
            e.printStackTrace()
            emptyList()
        }
    }

}
package com.example.soundcloudclone.ui.Models

import android.util.Log
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import com.example.soundcloudclone.AudioPlayer.AudioPlayer
import com.example.soundcloudclone.ui.Models.PlayerViewModel.TrackUiModel
import com.example.soundcloudclone.ui.Models.SupabaseClasses.LikedTrack
import com.example.soundcloudclone.ui.Screens.Library.LikesViewModel
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import io.github.jan.supabase.SupabaseClient

@Composable
fun SongListNew(
    likesViewModel: LikesViewModel,
    onTrackSelected: (TrackUiModel) -> Unit,
    hazeState: HazeState
) {


    val serverLikedTracks = likesViewModel.likedTracks.collectAsLazyPagingItems()
    val listState = likesViewModel.listState

    val currentMediaItem by AudioPlayer.currentMediaItem.collectAsState()
    val isPlaying by AudioPlayer.isPlaying.collectAsState()

    val cache = remember {
        mutableStateListOf<LikedTrack>()
    }

    LaunchedEffect(serverLikedTracks.itemSnapshotList) {
        cache.clear()
        cache.addAll(serverLikedTracks.itemSnapshotList.items)
    }

    Log.d("Likes1", serverLikedTracks.toString())


    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 8.dp, end = 8.dp, bottom = 60.dp)
            .hazeSource(hazeState, zIndex = 0f)
            .zIndex(0f),
        contentPadding = PaddingValues(bottom = 100.dp),
        state = listState
    ) {
        items(
            cache,
            key = {it.track_id!!},
            contentType = {"track"}
        ) { track ->
            SongBoxNew(
                onTrackSelected = onTrackSelected,
                currentMediaItem,
                isPlaying,
                track
            )

        }

        if (serverLikedTracks.loadState.append is LoadState.Loading) {
            item {
                CircularProgressIndicator(
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
}
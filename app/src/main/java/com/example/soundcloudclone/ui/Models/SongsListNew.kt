package com.example.soundcloudclone.ui.Models

import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
    hazeState: HazeState
) {
    val likedPagingItems = likesViewModel.likedTracks.collectAsLazyPagingItems()
    val listState = likesViewModel.listState

    val currentMediaItem by AudioPlayer.currentMediaItem.collectAsState()
    val isPlaying by AudioPlayer.isPlaying.collectAsState()

    LaunchedEffect(listState) {
        snapshotFlow {
            listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset
        }.collect { (index, offset) ->
            likesViewModel.lastVisibleItemIndex = index
            likesViewModel.lastVisibleItemOffset = offset
        }
    }

    LaunchedEffect(Unit) {
        if (
            likesViewModel.lastVisibleItemIndex > 0 ||
            likesViewModel.lastVisibleItemOffset > 0
        ) {
            listState.scrollToItem(
                likesViewModel.lastVisibleItemIndex,
                likesViewModel.lastVisibleItemOffset
            )
        }
    }

    when (likedPagingItems.loadState.refresh) {
        is LoadState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        is LoadState.Error -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Failed to load liked tracks",
                    color = Color.White
                )
            }
        }

        else -> {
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
                    count = likedPagingItems.itemCount,
                    key = { index -> likedPagingItems[index]?.track_id ?: index },
                    contentType = { "liked_track" }
                ) { index ->
                    val track = likedPagingItems[index] ?: return@items

                    SongBoxNew(
                        currentMediaItem = currentMediaItem,
                        isPlaying = isPlaying,
                        track = track
                    )
                }

                if (likedPagingItems.loadState.append is LoadState.Loading) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }

                if (likedPagingItems.loadState.append is LoadState.Error) {
                    item {
                        Text(
                            text = "Failed to load more liked tracks",
                            color = Color.White,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }
        }
    }
}


//@Composable
//fun SongListNew(
//    likesViewModel: LikesViewModel,
//    onTrackSelected: (TrackUiModel) -> Unit,
//    hazeState: HazeState
//) {
//
//
//    val serverLikedTracks = likesViewModel.likedTracks.collectAsLazyPagingItems()
//    val listState = likesViewModel.listState
//
//    val currentMediaItem by AudioPlayer.currentMediaItem.collectAsState()
//    val isPlaying by AudioPlayer.isPlaying.collectAsState()
//
//    val cache = remember {
//        mutableStateListOf<LikedTrack>()
//    }
//
//    LaunchedEffect(serverLikedTracks.itemSnapshotList) {
//        cache.clear()
//        cache.addAll(serverLikedTracks.itemSnapshotList.items)
//    }
//
//    Log.d("Likes1", serverLikedTracks.toString())
//
//
//    LazyColumn(
//        modifier = Modifier
//            .fillMaxSize()
//            .padding(start = 8.dp, end = 8.dp, bottom = 60.dp)
//            .hazeSource(hazeState, zIndex = 0f)
//            .zIndex(0f),
//        contentPadding = PaddingValues(bottom = 100.dp),
//        state = listState
//    ) {
//        items(
//            cache,
//            key = {it.track_id!!},
//            contentType = {"track"}
//        ) { track ->
//            SongBoxNew(
//                onTrackSelected = onTrackSelected,
//                currentMediaItem,
//                isPlaying,
//                track
//            )
//
//        }
//
//        if (serverLikedTracks.loadState.append is LoadState.Loading) {
//            item {
//                CircularProgressIndicator(
//                    modifier = Modifier.padding(16.dp)
//                )
//            }
//        }
//    }
//}
package com.example.soundcloudclone.ui.Models

import android.util.Log
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.soundcloudclone.room.entities.LikeEntity
import com.example.soundcloudclone.ui.Models.PlayerViewModel.TrackUiModel
import com.example.soundcloudclone.ui.Models.RoomModels.LikesRoomViewModel
import com.example.soundcloudclone.ui.Screens.Library.LikesViewModel
import com.example.soundcloudclone.ui.Screens.Library.LikesViewModelFactory
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import io.github.jan.supabase.SupabaseClient

@Composable
fun SongListNew(
    onTrackSelected: (TrackUiModel) -> Unit,
    supabase: SupabaseClient,
    hazeState: HazeState,
    userID: String?,
    viewModelLikes: LikesRoomViewModel
) {

    val viewModel: LikesViewModel = viewModel(
        factory = LikesViewModelFactory(supabase,userID.toString())
    )

    val serverLikedTracks by viewModel.likesTracks.collectAsState()
    val listState = viewModel.listState

    val serverLikesForRoom: List<LikeEntity> = serverLikedTracks.mapNotNull { likedTrack ->
        val track = likedTrack.tracks

        // проверяем на null-значения, чтобы избежать NPE
        if (
            likedTrack.id != null &&
            likedTrack.user_id != null &&
            likedTrack.track_id != null &&
            track.audio_url != null &&
            track.cover_url != null
        ) {
            LikeEntity(
                id = likedTrack.id.toString(),
                userId = userID.toString(),
                entity_type = "track", // фиксированное значение, если нужно
                entity_id = "track",
                trackId = likedTrack.track_id.toString(),
                title = track.title,
                audio_url = track.audio_url,
                cover_url = track.cover_url,
                artist_nickname = track.users.nickname // предполагается, что nickname – поле
            )
        } else {
            null // пропускаем если что-то важное null
        }
    }


    viewModelLikes.loadLikesIfNeeded(userID.toString(), serverLikesForRoom)

    val likedTracksRoom by viewModelLikes.likes.collectAsState()


    LaunchedEffect(serverLikedTracks) {
        Log.d("Likes1", serverLikedTracks.toString())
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
        items(likedTracksRoom) { track ->
            val isLiked = false
            SongBoxNew(
                songWriter = track?.artist_nickname,
                songLabel = track?.title,
                amountOfTime = "2:36", // временно
                imageUrl = track?.cover_url,
                amountOfListeners = "357K", // временно
                onTrackSelected = onTrackSelected,
                track_url = track?.audio_url,
                track_id = track?.trackId,
                isLiked = isLiked
            )
        }
//        items(likedTracks) { track ->
//            SongBoxNew(
//                songWriter = track.tracks.users.nickname,
//                songLabel = track.tracks.title,
//                amountOfTime = "2:36", // временно
//                imageUrl = track.tracks.cover_url,
//                amountOfListeners = "357K", // временно
//                onTrackSelected = onTrackSelected,
//                track_url = track.tracks.audio_url,
//                track_id = track.track_id
//            )
//        }
    }
}
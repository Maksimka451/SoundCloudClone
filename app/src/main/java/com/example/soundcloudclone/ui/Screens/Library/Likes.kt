package com.example.soundcloudclone.ui.Screens.Library

import android.annotation.SuppressLint
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.soundcloudclone.ui.Models.AppBars.AppBar
import com.example.soundcloudclone.R
import com.example.soundcloudclone.ui.Models.PlayerViewModel.TrackUiModel
import com.example.soundcloudclone.ui.Models.RoomModels.LikesRoomViewModel
import com.example.soundcloudclone.ui.Models.SongListNew
import com.example.soundcloudclone.ui.Models.SongsList
import com.example.soundcloudclone.ui.theme.JetnewsTheme
import dev.chrisbanes.haze.HazeState
import io.github.jan.supabase.SupabaseClient


@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
public fun Likes(
    onTrackSelected: (TrackUiModel) -> Unit,
    onBack: () -> Unit,
    hazeState: HazeState,
    supabase: SupabaseClient,
    userID: String?,
    viewModelLikes: LikesRoomViewModel
){

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        topBar = {
            AppBar(
            label = "Likes",
            image = R.drawable.music,
            scrollBehavior,
            onBack)
        },
        containerColor = Color.Black,
        content = {paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.BottomCenter
            ) {
                SongListNew(
                    onTrackSelected = onTrackSelected,
                    supabase = supabase,
                    hazeState = hazeState,
                    userID,
                    viewModelLikes
                )
            }
        },
    )
}


@Preview(showBackground = true)
@Composable
fun LikesPreview() {
    JetnewsTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(0xFF161716)
        ) {
            //Likes()
        }

    }
}
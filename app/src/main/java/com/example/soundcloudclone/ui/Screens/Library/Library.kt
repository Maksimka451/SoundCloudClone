package com.example.soundcloudclone.ui.Screens.Library

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.soundcloudclone.ui.Models.PlayerViewModel.TrackUiModel
import com.example.soundcloudclone.ui.Models.Swipe.ScreenRegistry
import com.example.soundcloudclone.ui.Models.Swipe.ScreenStackState
import com.example.soundcloudclone.ui.Models.Swipe.SwipeBackStackHost
import com.example.soundcloudclone.ui.theme.JetnewsTheme
import dev.chrisbanes.haze.HazeState


@RequiresApi(Build.VERSION_CODES.VANILLA_ICE_CREAM)
@Composable
fun Library(
    likesViewModel: LikesViewModel?,
    onTrackSelected: (TrackUiModel) -> Unit,
    hazeState: HazeState,
    screenStackState: ScreenStackState,
) {


    ScreenRegistry.register("library") { triggerBack ->
        LibraryMainScreen(
            onNavigate = { route -> screenStackState.push(route) },
            paddingValues = PaddingValues(start = 15.dp, end = 15.dp, bottom = 15.dp, top = 50.dp),
            hazeState = hazeState
        )
    }

    ScreenRegistry.register("likes") { triggerBack ->
        Likes(
            likesViewModel = likesViewModel!!,
            onTrackSelected = onTrackSelected,
            onBack = triggerBack,
            hazeState = hazeState
        )
    }

    JetnewsTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(0xFF161716)
        ) {
            SwipeBackStackHost(
                screenStackState = screenStackState
            )
        }
    }
}

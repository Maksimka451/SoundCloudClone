package com.example.soundcloudclone.ui.Screens.Library

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.SaveableStateHolder
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.soundcloudclone.ui.Models.PlayerViewModel.TrackUiModel
import com.example.soundcloudclone.ui.Models.RoomModels.LikesRoomViewModel
import com.example.soundcloudclone.ui.Models.Swipe.ScreenRegistry
import com.example.soundcloudclone.ui.Models.Swipe.ScreenStackState
import com.example.soundcloudclone.ui.Models.Swipe.SwipeBackStackHost
import com.example.soundcloudclone.ui.Models.Swipe.rememberSaveableScreenStack
import com.example.soundcloudclone.ui.theme.JetnewsTheme
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import io.github.jan.supabase.SupabaseClient


@RequiresApi(Build.VERSION_CODES.VANILLA_ICE_CREAM)
@Composable
fun Library(
    onTrackSelected: (TrackUiModel) -> Unit,
    hazeState: HazeState,
    supabase: SupabaseClient,
    userID: String?,
    screenStackState: ScreenStackState,
    viewModelLikes: LikesRoomViewModel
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
            onTrackSelected = onTrackSelected,
            onBack = triggerBack,
            hazeState = hazeState,
            supabase = supabase,
            userID = userID,
            viewModelLikes = viewModelLikes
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

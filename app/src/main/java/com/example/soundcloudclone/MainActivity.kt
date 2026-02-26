package com.example.soundcloudclone

import android.annotation.SuppressLint
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavHostController
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.compose.rememberNavController
import androidx.navigation.plusAssign
import com.example.soundcloudclone.AudioPlayer.AudioPlayer
import com.example.soundcloudclone.room.CurrentUserRepository
import com.example.soundcloudclone.room.LikesRepository
import com.example.soundcloudclone.room.entities.UserEntity
import com.example.soundcloudclone.ui.Models.PlayBox
import com.example.soundcloudclone.ui.Models.RoomModels.CurrentUserViewModel
import com.example.soundcloudclone.ui.Models.RoomModels.CurrentUserViewModelFactory
import com.example.soundcloudclone.ui.Models.RoomModels.LikesRoomViewModel
import com.example.soundcloudclone.ui.Models.RoomModels.LikesRoomViewModelFactory
import com.example.soundcloudclone.ui.Models.Swipe.rememberSaveableScreenStack
import com.example.soundcloudclone.ui.Screens.HomeScreen
import com.example.soundcloudclone.ui.Screens.Library.Library
import com.example.soundcloudclone.ui.theme.JetnewsTheme
import com.example.soundcloudclone.ui.Screens.Search.SearchScreen
import com.example.soundcloudclone.ui.Screens.UpgradeScreen
import dev.chrisbanes.haze.HazeState
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.ktor.http.ContentType
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var userRepository: CurrentUserRepository
    private lateinit var likesRepository: LikesRepository
    private lateinit var viewModel: CurrentUserViewModel
    private lateinit var viewModelLikes: LikesRoomViewModel

    @RequiresApi(Build.VERSION_CODES.S)
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val database = (application as MyApp).database

        val userDao = database.userDao()

        val likesDao = database.likeDao()

        likesRepository = LikesRepository(likesDao)

        userRepository = CurrentUserRepository(userDao)

        viewModel = ViewModelProvider(
            this,
            CurrentUserViewModelFactory(userRepository)
        )[CurrentUserViewModel::class.java]

        viewModelLikes = ViewModelProvider(
            this,
            LikesRoomViewModelFactory(likesRepository)
        )[LikesRoomViewModel::class.java]

        val supabase = (application as MyApp).supabase

        lifecycleScope.launch {
            AudioPlayer.init(this@MainActivity)
            try {
                val userID = supabase.auth.currentSessionOrNull()?.user?.id
                val userEmail = supabase.auth.currentSessionOrNull()?.user?.email
                val userCreatedAt = supabase.auth.currentSessionOrNull()?.user?.createdAt.toString()
                delay(200)
                if (userID != null && userID != ""){
                    Log.d("RoomUID", "userID = $userID")
                    viewModel.saveUser(
                        UserEntity(
                            id = userID.toString(),
                            email = userEmail.toString(),
                            created_at = userCreatedAt,
                        )
                    )
                }
            } catch (e: Exception) {
                Log.d("RoomEx", e.message.toString())
            }

        }

        setContent {

            JetnewsTheme{
                // A surface container using the 'background' color from the theme
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MyBar(supabase, viewModel, viewModelLikes)
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.S)
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter", "UnusedCrossfadeTargetStateParameter")
@Composable
fun MyBar(
    supabase: SupabaseClient,
    viewModel: CurrentUserViewModel,
    viewModelLikes: LikesRoomViewModel
    ) {


    var selectedItem by remember { mutableStateOf(0) }
    var currentSongLabel by remember { mutableStateOf<String?>(null) }
    var currentSongWriter by remember { mutableStateOf<String?>(null) }
    var currentSongIsLiked by remember { mutableStateOf<Boolean>(false) }
    var currentTrack_Id by remember { mutableStateOf<String?>(null) }
    var currentTrackUrl by remember { mutableStateOf<String?>(null) }
    var currentTrackCover by remember { mutableStateOf<String?>(null) }

    var currentUserId by remember { mutableStateOf<String?>(null) }

    val stateHolder = rememberSaveableStateHolder()

    val tabs = listOf(0, 1, 2, 3, 4)

    val libraryStackState = rememberSaveableScreenStack(initialRoute = "library")


    viewModel.user.value?.id?.let{
        currentUserId = it
        Log.d("RoomCurUID", it)
    }

    val hazeState = remember {
        HazeState()
    }

    val items = listOf(
        BottomNavItem("Home", R.drawable.home),
        BottomNavItem("Feed", R.drawable.stack),
        BottomNavItem("Search", R.drawable.search),
        BottomNavItem("Library", R.drawable.library),
        BottomNavItem("Upgrade", R.drawable.soundcloud)
    )

    val gradientBrush = Brush.horizontalGradient(
        colors = listOf(Color.Black.copy(alpha = 0.85f), Color.Black)
    )

    Scaffold(
        bottomBar = {
            Column(modifier = Modifier.zIndex(1f)) {
                currentSongLabel?.let {
                    PlayBox(
                        songLabel = it,
                        songWriter = currentSongWriter ?: "",
                        hazeState,
                        track_id = currentTrack_Id,
                        supabase = supabase,
                        isLiked = currentSongIsLiked,
                        onToggleLike = { currentSongIsLiked = !currentSongIsLiked },
                        viewModelLikes = viewModelLikes,
                        currentTrackUrl = currentTrackUrl.toString(),
                        currentTrackCover = currentTrackCover.toString()
                    )
                }
                NavigationBar(
                    containerColor = Color.Transparent, // Прозрачный фон для контейнера
                    modifier = Modifier
                        .background(gradientBrush),
                    contentColor = Color.Black
                ) {
                    items.forEachIndexed { index, item ->
                        NavigationBarItem(
                            selected = selectedItem == index,
                            onClick = { selectedItem = index },
                            icon = {
                                Image(
                                    painter = painterResource(id = item.icon),
                                    contentDescription = item.label,
                                    modifier = Modifier.size(width = 25.dp, height = 25.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = item.label,
                                    style = TextStyle(
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.W300
                                    ),
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color.White,
                                unselectedIconColor = Color.Gray,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                unselectedTextColor = Color.White.copy(0.6f)
                            )
                        )
                    }
                }
            }
        }
    )
    {
        //Внутренний контент
        Box(
            modifier = Modifier.zIndex(0f)
        ) {

            tabs.forEach{ tab ->
                val visible = selectedItem == tab
                stateHolder.SaveableStateProvider(key = tab) {
                    AnimatedVisibility(
                        visible = visible,
                        enter = EnterTransition.None,
                        exit = ExitTransition.None
                    ) {
                        when (tab) {
                            0 -> HomeScreenFull(
                                onTrackSelected = { label, writer, ->
                                    currentSongLabel = label
                                    currentSongWriter = writer
                                },
                                hazeState = hazeState,
                                supabase = supabase,
                                viewModel = viewModel
                            )

                            1 -> FeedScreen(
                                onTrackSelected = { label, writer ->
                                    currentSongLabel = label
                                    currentSongWriter = writer
                                }
                            )

                            2 -> SearchScreen(
                                onTrackSelected = { label, writer, id, isLiked, cover, track_url  ->
                                    currentSongLabel = label
                                    currentSongWriter = writer
                                    currentTrack_Id = id
                                    currentSongIsLiked = isLiked
                                    currentTrackUrl = track_url
                                    currentTrackCover = cover
                                },
                                supabase = supabase,
                                hazeState = hazeState,
                                viewModelLikes = viewModelLikes,
                                userID = currentUserId
                            )

                            3 -> Library(
                                onTrackSelected = { label, writer, id, isLiked ->
                                    currentSongLabel = label
                                    currentSongWriter = writer
                                    currentTrack_Id = id
                                    currentSongIsLiked = isLiked
                                },
                                hazeState,
                                supabase = supabase,
                                userID = currentUserId,
                                libraryStackState,
                                viewModelLikes
                            )

                            4 -> UpgradeScreen(hazeState = hazeState)
                        }
                    }
                }
            }

//            AnimatedVisibility(
//                visible = selectedItem == 0,
//                enter = EnterTransition.None,
//                exit = ExitTransition.None
//            ) {
//                HomeScreenFull(
//                    onTrackSelected = { label, writer, ->
//                        currentSongLabel = label
//                        currentSongWriter = writer
//                    },
//                    hazeState = hazeState,
//                    supabase = supabase,
//                    viewModel = viewModel
//                )
//            }
//
//            AnimatedVisibility(
//                visible = selectedItem == 1,
//                enter = EnterTransition.None,
//                exit = ExitTransition.None
//            ) {
//                FeedScreen(
//                    onTrackSelected = { label, writer ->
//                        currentSongLabel = label
//                        currentSongWriter = writer
//                    }
//                )
//            }
//
//            AnimatedVisibility(
//                visible = selectedItem == 2,
//                enter = EnterTransition.None,
//                exit = ExitTransition.None
//            ) {
//                SearchScreen(
//                    onTrackSelected = { label, writer, id ->
//                        currentSongLabel = label
//                        currentSongWriter = writer
//                        currentTrack_Id = id
//                    },
//                    supabase = supabase,
//                    hazeState = hazeState
//                )
//            }
//
//            AnimatedVisibility(
//                visible = selectedItem == 3,
//                enter = EnterTransition.None,
//                exit = ExitTransition.None
//            ) {
//                Library(
//                    onTrackSelected = { label, writer, id ->
//                        currentSongLabel = label
//                        currentSongWriter = writer
//                        currentTrack_Id = id
//                    },
//                    hazeState,
//                    supabase = supabase,
//                    userID = currentUserId,
//                    libraryNavController
//                )
//            }
//
//            AnimatedVisibility(
//                visible = selectedItem == 4,
//                enter = EnterTransition.None,
//                exit = ExitTransition.None
//            ) {
//                UpgradeScreen(hazeState = hazeState)
//            }
//            when (selectedItem) {
//                0 -> HomeScreenFull(
//                        onTrackSelected = { label, writer, ->
//                            currentSongLabel = label
//                            currentSongWriter = writer
//                        },
//                        hazeState = hazeState,
//                        supabase = supabase,
//                        viewModel = viewModel
//                    )
//
//
//                1 -> FeedScreen(
//                        onTrackSelected = { label, writer ->
//                            currentSongLabel = label
//                            currentSongWriter = writer
//                        }
//                    )
//
//
//                2 -> SearchScreen(
//                        onTrackSelected = { label, writer, id ->
//                            currentSongLabel = label
//                            currentSongWriter = writer
//                            currentTrack_Id = id
//                        },
//                        supabase = supabase,
//                        hazeState = hazeState
//                    )
//
//
//                3 -> Library(
//                        onTrackSelected = { label, writer, id ->
//                            currentSongLabel = label
//                            currentSongWriter = writer
//                            currentTrack_Id = id
//                        },
//                        hazeState,
//                        supabase = supabase,
//                        userID = currentUserId,
//                        libraryNavController
//                    )
//
//
//                4 -> UpgradeScreen(hazeState = hazeState)
//
//            }
        }
    }
}

@Composable
fun HomeScreenFull(onTrackSelected:(String?, String?) -> Unit, hazeState: HazeState, supabase: SupabaseClient, viewModel: CurrentUserViewModel) {
    JetnewsTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(0xFF161716)
        ) {
            HomeScreen(hazeState = hazeState, supabase = supabase, viewModel = viewModel)
        }

    }
}

@Composable
fun FeedScreen(onTrackSelected:(String?, String?) -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ){
        Text("FeedScreen", color = Color.White)
    }
}

data class BottomNavItem(val label: String, val icon: Int)

//@Preview(showBackground = true)
//@Composable
//fun GreetingPreview() {
//    JetnewsTheme {
//        Surface(
//            modifier = Modifier.fillMaxSize(),
//            color = MaterialTheme.colorScheme.background
//        ) {
//            MyBar()
//        }
//    }
//}
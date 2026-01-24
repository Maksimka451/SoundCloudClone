package com.example.soundcloudclone.ui.Screens

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.soundcloudclone.R
import com.example.soundcloudclone.ui.Models.AppBars.HomeAppBar
import com.example.soundcloudclone.ui.Models.RoomModels.CurrentUserViewModel
import com.example.soundcloudclone.ui.theme.JetnewsTheme
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
public fun HomeScreen(hazeState: HazeState, supabase: SupabaseClient, viewModel: CurrentUserViewModel) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            HomeAppBar(
            label = "Home",
            scrollBehavior)
        },
        containerColor = Color(0xFF161716),
        content = {paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .hazeSource(hazeState, zIndex = 0f),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    modifier = Modifier.padding(top = 10.dp, start = 10.dp, end = 10.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            DashboardElement(
                                image = R.drawable.shik,
                                songWriter = "Кишлак",
                                songLabel = "сборник хуйни и картинки"
                            )
                            DashboardElement(
                                image = R.drawable.space,
                                songWriter = "Апфс",
                                songLabel = "я летаю во вселенной"
                            )
                        }
                    }
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            DashboardElement(
                                image = R.drawable.opium,
                                songWriter = "апфс",
                                songLabel = "Опианариум"
                            )
                            DashboardElement(
                                image = R.drawable.dogs,
                                songWriter = "Кишлак",
                                songLabel = "автостопом по фазе сна"
                            )
                        }
                    }
                    item {
                        Text(
                            text = "More of what you like",
                            style = TextStyle(
                                fontSize = 24.sp,
                                fontWeight = FontWeight.W500
                            ),
                            //style = MaterialTheme.typography.displayMedium.copy(
                                //fontWeight = FontWeight.W500
                            //),
                            modifier = Modifier.padding(top = 35.dp).clickable {
                                coroutineScope.launch {
                                    try {
                                        supabase.auth.signOut()
                                    } catch (e: Exception) {
                                        Log.e("SupabaseEx", e.message.toString())
                                    }

                                    viewModel.user.value?.let { viewModel.clearUser(it) }
                                }
                            },
                            color = Color.White
                        )
                    }
                }
            }
        }
    )
}

@Composable
fun DashboardElement(image: Int, songWriter: String, songLabel: String) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(color = Color.DarkGray)
            .size(width = 180.dp, height = 80.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = image),
            contentDescription = null,
            modifier = Modifier
                .padding(start = 12.dp)
                .size(width = 55.dp, height = 55.dp)
                .border(width = 0.5.dp, color = Color.Gray)
                ,
        )

        Column(
            modifier = Modifier.padding(horizontal = 12.dp)
        ) {
            Text(
                text = songLabel,
                style = TextStyle(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.W500
                ),
                //style = MaterialTheme.typography.headlineLarge.copy(
                    //fontWeight = FontWeight.W500
                //),
                maxLines = 1, // Ограничение текста одной строкой
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.width(100.dp),
                color = Color.White
            )
            Text(
                text = songWriter,
                //style = MaterialTheme.typography.bodyMedium.copy(
                    //fontWeight = FontWeight.Medium
                //),
                style = TextStyle(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.W300
                ),
                color = Color.LightGray,
                modifier = Modifier
                    .padding(top = 6.dp)
                    .width(100.dp)
            )
        }
    }
}

//@Preview(showBackground = true)
//@Composable
//fun HomePreview() {
//    JetnewsTheme {
//        Surface(
//            modifier = Modifier.fillMaxSize(),
//            color = Color(0xFF161716)
//        ) {
//            HomeScreen()
//        }
//
//    }
//}
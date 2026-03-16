package com.example.soundcloudclone.ui.Screens.Search

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.soundcloudclone.AudioPlayer.AudioPlayer
import com.example.soundcloudclone.R
import com.example.soundcloudclone.ui.Models.PlayerViewModel.TrackUiModel
import com.example.soundcloudclone.ui.Models.SongBoxSearch
import com.example.soundcloudclone.ui.Screens.Library.LikesViewModel
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import io.github.jan.supabase.SupabaseClient


@Composable
fun SearchScreen(
    onTrackSelected: (TrackUiModel) -> Unit,
    supabase: SupabaseClient,
    hazeState: HazeState,
    likesViewModel: LikesViewModel?
) {

    val viewModel: SearchViewModel = viewModel(
        factory = SearchViewModelFactory(supabase)
    )

    val currentMediaItem by AudioPlayer.currentMediaItem.collectAsState()
    val isPlaying by AudioPlayer.isPlaying.collectAsState()


    val tracks = viewModel.tracks
    val searchQuery = viewModel.searchQuery
    val listState = viewModel.listState

    Scaffold(
        containerColor = Color.Black,
        topBar = {
            Column {
                SearchBar(
                    query = searchQuery,
                    onQueryChange = { viewModel.onSearchQueryChange(it) }
                )
                Spacer(modifier = Modifier.fillMaxWidth().height(10.dp))
                HorizontalDivider(thickness = 0.5.dp, color = Color.Gray.copy(alpha = 0.5f))
            }
        },
        content = { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.BottomCenter
            ) {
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
                        tracks,
                        key = {it.id!!},
                        contentType = {"track"}
                    ) { track ->
                        val isLiked = likesViewModel!!.isTrackLiked(track.id)
                        SongBoxSearch(
                            onTrackSelected = onTrackSelected,
                            isLiked = isLiked,
                            currentMediaItem,
                            isPlaying,
                            track
                        )
                    }
                }
            }
        }
    )
}

@Composable
fun SearchBar(query: String, onQueryChange: (String) -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Black)
            .padding(top = 50.dp, start = 8.dp, end = 8.dp)
            .clip(shape = RoundedCornerShape(30.dp))
            .height(50.dp)
    ) {
        TextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.DarkGray, shape = RoundedCornerShape(30.dp)),
            placeholder = { Text("Search", color = Color.Gray) },
            leadingIcon = {
                Icon(
                    painter = painterResource(id = R.drawable.search),
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(20.dp))},
            colors = TextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.DarkGray,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                cursorColor = Color.White,
                focusedContainerColor = Color(0xFF2D2E2D),
                unfocusedContainerColor = Color(0xFF2D2E2D),
                disabledContainerColor = Color(0xFF2D2E2D),
                errorContainerColor = Color(0xFF2D2E2D)
            ),
            singleLine = true
        )
    }
}
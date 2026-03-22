package com.example.soundcloudclone.ui.Models

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import coil3.compose.AsyncImage
import com.example.soundcloudclone.AudioPlayer.AudioPlayer
import com.example.soundcloudclone.ui.Models.AppBars.PlayingEqualizer
import com.example.soundcloudclone.ui.Models.PlayerViewModel.LocalPlayerViewModel
import com.example.soundcloudclone.ui.Models.PlayerViewModel.TrackUiModel
import com.example.soundcloudclone.ui.Models.SupabaseClasses.LikedTrack

@Composable
public fun SongBoxNew(
    currentMediaItem: MediaItem?,
    isPlaying: Boolean,
    track: LikedTrack
) {


    val isLiked = false
    val amountOfTime = "2:36" // временно
    val amountOfListeners = "357K" // временно

    val isCurrentTrack by remember(track.tracks.audio_url, currentMediaItem) {
        mutableStateOf(track.tracks.audio_url == currentMediaItem?.localConfiguration?.uri?.toString())
    }

    val playerViewModel = LocalPlayerViewModel.current

    val trackUiModel = remember(track) {
        TrackUiModel(
            id = track.track_id ?: return@remember null,
            title = track.tracks.title,
            artist = track.tracks.users.nickname,
            audioUrl = track.tracks.audio_url ?: "",
            coverUrl = track.tracks.cover_url ?: "",
            isLiked = isLiked
        )
    }

    if (trackUiModel == null) return


    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 20.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
//                indication = ripple(),
                indication = null,
                onClick = {
                    playerViewModel.playTrack(trackUiModel)

//                    val mediaItem = MediaItem.Builder()
//                        .setUri(track.tracks.audio_url)
//                        .setMediaMetadata(
//                            MediaMetadata.Builder()
//                                .setTitle(track.tracks.title)
//                                .setArtist(track.tracks.users.nickname)
//                                .setArtworkUri(track.tracks.cover_url?.toUri())
//                                .build()
//                        )
//                        .build()
//
//                    AudioPlayer.play(mediaItem)
                    }
            )
    ) {

        Box(
            modifier = Modifier
                .size(width = 75.dp, height = 75.dp)
                .clip(RoundedCornerShape(10.dp))
        ){

            println("THIS IS IMAGE ${track.tracks.cover_url}")
            NetworkImage(url = track.tracks.cover_url!!)


            if (isCurrentTrack) {
                // Наложим палочки сверху
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(Color.Black.copy(alpha = 0.4f))
                        .padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    PlayingEqualizer(isPlaying = isCurrentTrack && isPlaying)
                }
            }
        }



        Column(
            modifier = Modifier.padding(horizontal = 12.dp)
        ) {

            Text(text = track.tracks.title,
                style = MaterialTheme.typography.displaySmall.copy(
                    fontWeight = FontWeight.W500
                ),
                maxLines = 1, // Ограничение текста одной строкой
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.width(250.dp),
                color = Color.White
            )


            Text(
                text = track.tracks.users.nickname,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium
                ),
                color = Color.LightGray,
                modifier = Modifier
                    .padding(top = 6.dp)
                    .width(200.dp)
            )

            Row(
                modifier = Modifier.padding(top = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier
                        .size(width = 20.dp, height = 20.dp),
                    tint = Color.LightGray
                )
                if (amountOfListeners != null) {
                    Text(
                        text = amountOfListeners,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Medium
                        ),
                        color = Color.LightGray,
                        modifier = Modifier.padding(start = 10.dp)
                    )
                }
                if (amountOfTime != null) {
                    Text(
                        text = amountOfTime,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Medium
                        ),
                        color = Color.LightGray,
                        modifier = Modifier.padding(start = 10.dp)
                    )
                }

                Icon(
                    imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = null,
                    tint = if (isLiked) Color(0xFFff0f3c) else Color.Transparent,
                    modifier = Modifier.padding(start = 15.dp).size(width = 15.dp, height = 15.dp)
                )
            }
        }
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.CenterEnd
        ) {
            IconButton(
                onClick = { /*TODO*/ },
                modifier = Modifier
                    .padding(top = 25.dp)
                    .rotate(90f)
            ) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = null,
                    tint = Color.LightGray
                )
            }

        }
    }
}

@Composable
fun NetworkImage(url: String, modifier: Modifier = Modifier) {
    AsyncImage(
        model = url,
        contentDescription = null,
        modifier = modifier
            .size(width = 75.dp, height = 75.dp)
            .clip(RoundedCornerShape(10.dp))
            .border(width = 0.5.dp, color = Color.Gray, shape = RoundedCornerShape(10.dp)),
        contentScale = ContentScale.Crop,
        onSuccess = { println("SUCCESSSSSSSSS!!!!") },
        onError = { println("ERRRRoRRRRRR!!!") },
        onLoading = { println("LOOOOAAAADDDING!!!!!") }
    )
}
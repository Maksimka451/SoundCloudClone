package com.example.soundcloudclone.ui.Models

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.soundcloudclone.AudioPlayer.AudioPlayer
import com.example.soundcloudclone.R
import com.example.soundcloudclone.ui.Models.PlayerViewModel.PlayerViewModel
import com.example.soundcloudclone.ui.Models.PlayerViewModel.TrackUiModel
import com.example.soundcloudclone.ui.Screens.Library.LikesViewModel
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

@RequiresApi(Build.VERSION_CODES.S)
@Composable
fun PlayBox(
    hazeState: HazeState,
    playerViewModel: PlayerViewModel,
    likesViewModel: LikesViewModel?,
    onLikeClicked: (Boolean) -> Unit
) {
    val rawProgress by playerViewModel.progress.collectAsState()
    val animatedProgress by animateFloatAsState(targetValue = rawProgress, label = "progress")
    val track by playerViewModel.currentTrack.collectAsState()

    val likedIds by (likesViewModel?.likedIds?.collectAsState(initial = emptySet())
        ?: remember { mutableStateOf(emptySet()) })

    val isLiked = track?.id?.let { likedIds.contains(it) } ?: false

    if (track == null) return

    Log.d("PlayBox", "UI progress = $animatedProgress")

    Column(
        modifier = Modifier
            //.zIndex(1f)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.Black.copy(alpha = 0.85f)
                    )
                )
            )
    ) {
        Box( // Box позволяет наложить один слой поверх другого
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp)
                .clip(RoundedCornerShape(30.dp))
                .border(width = 0.5.dp, color = Color.Gray, shape = RoundedCornerShape(30.dp))
//                .background(
//                    brush = Brush.horizontalGradient(
//                        colors = listOf(Color(0xFF3A3A3A).copy(alpha = 0.2f), Color(0xFF151515).copy(alpha = 0.2f))
//                    )
//                )
                .hazeEffect(
                    hazeState,
                    style = HazeStyle(
                        backgroundColor = Color(0xFF151515),
                        tint = HazeTint(
                            color = Color.Black.copy(alpha = 0.2f),
                            blendMode = BlendMode.SrcOver
                        ),
                        blurRadius = 30.dp,
                        noiseFactor = 0.03f,
                        fallbackTint = HazeTint(
                            color = Color.Gray.copy(alpha = 0.2f),
                            blendMode = BlendMode.SrcOver
                        )
                    )
                ) {}
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
            ) {}

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .padding(6.dp) // Чтобы дуга не упиралась в края
                ) {
                    val strokeWidth = 3.dp
                    val isPlaying by AudioPlayer.isPlaying.collectAsState()

                    Canvas(modifier = Modifier.matchParentSize()) {
                        // Фоновая дуга (серо-белая, всегда видна)
                        drawArc(
                            color = Color.DarkGray,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
                        )

                        // Прогресс-дуга (цветная, поверх)
                        drawArc(
                            color = Color(0xFFDD0D3C), // Основной акцентный цвет
                            startAngle = -90f,
                            sweepAngle = animatedProgress * 360f,
                            useCenter = false,
                            style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
                        )
                    }

                    IconButton(
                        onClick = {
                            playerViewModel.togglePlayPause()
                        },
                        modifier = Modifier
                            .matchParentSize()
                    ) {
                        if (!isPlaying) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.fillMaxSize(0.75f)
                            )
                        } else {
                            Icon(
                                painter = painterResource(
                                    id = R.drawable.round_pause_24
                                ),
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.fillMaxSize(0.75f)
                            )
                        }
                    }
                }


                Column(
                    modifier = Modifier.padding(horizontal = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        track!!.title,
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontWeight = FontWeight.Light
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = Color.White,
                    )
                    Spacer(modifier = Modifier.size(height = 10.dp, width = 1.dp))
                    Text(
                        text = track!!.artist,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Medium
                        ),
                        color = Color.White,
                    )
                    Spacer(modifier = Modifier.size(height = 5.dp, width = 1.dp))
                }
                IconButton(onClick = {

                    val willBeLiked = !isLiked

                    likesViewModel?.toggleLike(
                        TrackUiModel(
                            id = track!!.id ?: return@IconButton,
                            title = track!!.title,
                            artist = track!!.artist,
                            audioUrl = track!!.audioUrl,
                            coverUrl = track!!.coverUrl,
                            isLiked = track!!.isLiked
                        )
                    )

                    onLikeClicked(willBeLiked)

                }, content = {
                    Icon(
                        imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = null,
                        tint = if (isLiked) Color(0xFFff0f3c) else Color.White,
                        modifier = Modifier.size(width = 25.dp, height = 25.dp)
                    )
                })
            }
        }

        Box(
            modifier = Modifier
                .height(15.dp)
                .fillMaxWidth()
                //.zIndex(1f)
        )
    }
}

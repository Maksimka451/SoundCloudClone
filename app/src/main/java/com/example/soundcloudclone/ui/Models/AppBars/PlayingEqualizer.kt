package com.example.soundcloudclone.ui.Models.AppBars

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun PlayingEqualizer(
    modifier: Modifier = Modifier,
    isPlaying: Boolean
) {
    val barCount = 4

    // Переменные под анимируемые высоты
    val animatedHeights = remember {
        List(barCount) { Animatable(0.1f) }
    }

    val durations = listOf(600, 300, 300, 500)
    val delays = listOf(0, 150, 300, 450)

    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            animatedHeights.forEachIndexed { index, animatable ->
                launch {
                    while (isPlaying) {
                        animatable.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(
                                durationMillis = durations[index],
                                delayMillis = delays[index],
                                easing = LinearEasing
                            )
                        )
                        animatable.animateTo(
                            targetValue = 0.1f,
                            animationSpec = tween(
                                durationMillis = durations[index],
                                easing = LinearEasing
                            )
                        )
                    }
                }
            }
        } else {
            //delay(100) // небольшая пауза перед сжатием
            animatedHeights.forEach { animatable ->
                launch {
                    animatable.animateTo(
                        targetValue = 0.1f,
                        animationSpec = tween(
                            durationMillis = 600, // увеличили длительность
                            easing = FastOutSlowInEasing // более мягкое затухание
                        )
                    )
                }
            }
        }
    }


//    LaunchedEffect(isPlaying) {
//        if (isPlaying) {
//            // Запускаем бесконечную анимацию
//            animatedHeights.forEachIndexed { index, animatable ->
//                launch {
//                    while (isPlaying) {
//                        animatable.animateTo(
//                            targetValue = 1f,
//                            animationSpec = tween(
//                                durationMillis = durations[index],
//                                delayMillis = delays[index],
//                                easing = LinearEasing
//                            )
//                        )
//                        animatable.animateTo(
//                            targetValue = 0.1f,
//                            animationSpec = tween(
//                                durationMillis = durations[index],
//                                easing = LinearEasing
//                            )
//                        )
//                    }
//                }
//            }
//        } else {
//            // Плавно сжимаем до точек
//            animatedHeights.forEach { animatable ->
//                launch {
//                    animatable.animateTo(
//                        targetValue = 0.1f,
//                        animationSpec = tween(
//                            durationMillis = 300
//                        )
//                    )
//                }
//            }
//        }
//    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        animatedHeights.forEach { height ->
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(24.dp * height.value)
                    .background(Color.White.copy(alpha = 0.9f))
                    .graphicsLayer {
                        transformOrigin = TransformOrigin(0.5f, 0.5f)
                    }
            )
        }
    }
}


//@Composable
//fun PlayingEqualizer(modifier: Modifier = Modifier, isPlaying: Boolean) {
//    val infiniteTransition = rememberInfiniteTransition(label = "equalizer")
//
//    val durations = listOf(600, 300, 300, 500)
//    val delays = listOf(0, 150, 300, 450)
//
//    val scales = if (isPlaying) {
//        durations.mapIndexed { index, duration ->
//            infiniteTransition.animateFloat(
//                initialValue = 0.1f,
//                targetValue = 1f,
//                animationSpec = infiniteRepeatable(
//                    animation = tween(
//                        durationMillis = duration,
//                        delayMillis = delays[index],
//                        easing = LinearEasing
//                    ),
//                    repeatMode = RepeatMode.Reverse
//                ),
//                label = "bar$index"
//            )
//        }
//    } else {
//        List(4) { remember { mutableStateOf(0.1f) } }
//    }
//
//    Row(
//        modifier = modifier,
//        verticalAlignment = Alignment.CenterVertically,
//        horizontalArrangement = Arrangement.spacedBy(4.dp)
//    ) {
//        scales.forEach { scale ->
//            Box(
//                modifier = Modifier
//                    .width(3.dp)
//                    .height((24.dp * scale.value).coerceAtLeast(3.dp))
//                    .background(Color.White.copy(alpha = 0.9f))
//            )
//        }
//    }
//}








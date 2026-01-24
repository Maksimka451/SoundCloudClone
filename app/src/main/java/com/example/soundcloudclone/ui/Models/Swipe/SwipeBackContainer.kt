package com.example.soundcloudclone.ui.Models.Swipe

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun SwipeBackContainer(
    screenStackState: ScreenStackState,
    currentScreen: @Composable (triggerBack: () -> Unit) -> Unit,
    previousScreen: @Composable () -> Unit,
    onSwipeBack: () -> Unit,
    isEntering: Boolean = false // Новый параметр
) {
    val scope = rememberCoroutineScope()

    val screenWidth = with(LocalDensity.current) {
        LocalConfiguration.current.screenWidthDp.dp.toPx()
    }

    val dragOffsetX = remember(isEntering) {
        Animatable(if (isEntering) screenWidth else 0f)
    }

    // Запуск анимации входа при инициализации
    LaunchedEffect(isEntering) {
        if (isEntering) {
            dragOffsetX.snapTo(screenWidth)
            dragOffsetX.animateTo(0f, tween(300))
            // сбрасываем флаг после анимации
            screenStackState.lastActionWasPush = false
        }
    }

    val performBackAnimation: () -> Unit = {
        scope.launch {
            dragOffsetX.animateTo(screenWidth, tween(300))
            onSwipeBack()
        }
    }

    val gestureModifier = Modifier.pointerInput(Unit) {
        detectHorizontalDragGestures(
            onHorizontalDrag = { _, dragAmount ->
                val newOffset = (dragOffsetX.value + dragAmount).coerceAtLeast(0f)
                scope.launch { dragOffsetX.snapTo(newOffset) }
            },
            onDragEnd = {
                scope.launch {
                    if (dragOffsetX.value > screenWidth / 3) {
                        performBackAnimation()
                    } else {
                        dragOffsetX.animateTo(0f, tween(300))
                    }
                }
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize().then(gestureModifier)) {
        // Previous screen: немного сдвигается влево при входе
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = (dragOffsetX.value / 10f - 100f).coerceAtMost(0f)
                    //alpha = ((screenWidth - dragOffsetX.value) / screenWidth).coerceIn(0.5f, 1f)
                }
        ) {
            previousScreen()
        }

        // Current screen: появляется справа
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset { IntOffset(dragOffsetX.value.toInt(), 0) }
        ) {
            currentScreen(performBackAnimation)
        }
    }
}







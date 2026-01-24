package com.example.soundcloudclone.ui.Models.Swipe

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.LocalSavedStateRegistryOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.NavGraph
import androidx.navigation.NavGraphBuilder
import androidx.navigation.createGraph
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged

@RequiresApi(Build.VERSION_CODES.VANILLA_ICE_CREAM)
@Composable
fun SwipeBackStackHost(
    screenStackState: ScreenStackState
) {
    // Подписываемся на изменения стека
    val screenStack by rememberUpdatedState(newValue = screenStackState.stack.toList())

    // Логируем для отладки
    LaunchedEffect(screenStack.size) {
        Log.d("SwipeBackHost", "Stack changed: $screenStack")
    }

    // Получаем текущий и предыдущий экран
    val currentRoute = screenStack.lastOrNull() ?: return
    val previousRoute = screenStack.dropLast(1).lastOrNull()

    // Определяем направление анимации (push или pop)
    val isPush = remember(currentRoute, previousRoute) {
        previousRoute != null && currentRoute != previousRoute
    }

    // Используем key() для гарантированной пересборки
    key(currentRoute) {
        val currentScreen: @Composable ((triggerBack: () -> Unit) -> Unit) = { triggerBack ->
            val screenContent = ScreenRegistry.get(currentRoute)
            screenContent?.invoke(triggerBack)
        }

        val previousScreen: (@Composable () -> Unit)? = previousRoute?.let { route ->
            {
                val screenContent = ScreenRegistry.get(route)
                screenContent?.invoke {}
            }
        }

        if (previousScreen != null) {
            SwipeBackContainer(
                screenStackState = screenStackState,
                currentScreen = currentScreen,
                previousScreen = previousScreen,
                onSwipeBack = { screenStackState.pop() },
                isEntering = screenStackState.lastActionWasPush
            )
        } else {
            Box(modifier = Modifier.fillMaxSize()) {
                currentScreen {}
            }
        }
    }
}



    // Пример API push: можешь прокидывать его через CompositionLocal или навешивать на кнопки
    // Example:
    // Button(onClick = { push("likes") }) { Text("Go to Likes") }


/////////////////////////////////////////////////////////////////////////////
//@Composable
//fun SwipeBackNavHost(
//    navController: NavHostController,
//    modifier: Modifier = Modifier,
//    startDestination: String,
//    route: String? = null,
//    builder: NavGraphBuilder.() -> Unit
//) {
//
//    LaunchedEffect(navController) {
//        if (!navController.graphIsSet()) {
//            navController.graph = navController.createGraph(startDestination = startDestination, route = route, builder = builder)
//        }
//    }
//
//
//
//    val currentEntry by navController.currentBackStackEntryAsState()
//    val previousEntry = navController.previousBackStackEntry
//
//    if (currentEntry == null) return
//
//    val isPush = remember(currentEntry, previousEntry) {
//        previousEntry != null &&
//                currentEntry!!.destination.route != previousEntry.destination.route
//    }
//
//    val entry = currentEntry!!
//
//    val currentScreen: @Composable ((triggerBack: () -> Unit) -> Unit) = { triggerBack ->
//        CompositionLocalProvider(
//            LocalLifecycleOwner provides entry,
//            LocalViewModelStoreOwner provides entry,
//            LocalSavedStateRegistryOwner provides entry
//        ) {
//            val route = entry.destination.route
//            val screenContent = ScreenRegistry.get(route)
//            screenContent?.invoke(entry, triggerBack)
//
//        }
//    }
//
//    val previousScreen: (@Composable () -> Unit)? = previousEntry?.let { entry ->
//        {
//            CompositionLocalProvider(
//                LocalLifecycleOwner provides entry,
//                LocalViewModelStoreOwner provides entry,
//                LocalSavedStateRegistryOwner provides entry
//            ) {
//                val route = entry.destination.route
//                val screenContent = ScreenRegistry.get(route)
//                screenContent?.invoke(entry) { }
//            }
//        }
//    }
//
//    if (previousScreen != null) {
//        SwipeBackContainer(
//            currentScreen = currentScreen,
//            previousScreen = previousScreen,
//            onSwipeBack = { navController.popBackStack() },
//            isEntering = isPush
//        )
//    } else {
//        Box(modifier = modifier.fillMaxSize()) {
//            currentScreen {}
//        }
//    }
//}



/////////////////////////////////////////////////////////////////////////////////
//@Composable
//fun SwipeBackNavHost(
//    navController: NavHostController,
//    modifier: Modifier = Modifier,
//    startDestination: String,
//    route: String? = null,
//    builder: NavGraphBuilder.() -> Unit
//) {
//    val graph = remember(navController) {
//        navController.createGraph(startDestination = startDestination, route = route, builder = builder)
//    }
//
//    navController.graph = graph
//
//    val currentEntry by navController.currentBackStackEntryAsState()
//    val previousEntry = navController.previousBackStackEntry
//
//    if (currentEntry == null) return
//
//    val isPush = remember(currentEntry, previousEntry) {
//        // Если предыдущий экран существует и route поменялся — это push
//        previousEntry != null &&
//                currentEntry!!.destination.route != previousEntry.destination.route
//    }
//
//    val entry = currentEntry!!
//
//    val currentScreen: @Composable ((triggerBack: () -> Unit) -> Unit) = { triggerBack ->
//        CompositionLocalProvider(
//            LocalLifecycleOwner provides entry,
//            LocalViewModelStoreOwner provides entry,
//            LocalSavedStateRegistryOwner provides entry
//        ) {
//            val route = entry.destination.route
//            val screenContent = ScreenRegistry.get(route)
//            screenContent?.invoke(entry, triggerBack)
//        }
//    }
//
//    val previousScreen: (@Composable () -> Unit)? = previousEntry?.let { entry ->
//        {
//            CompositionLocalProvider(
//                LocalLifecycleOwner provides entry,
//                LocalViewModelStoreOwner provides entry,
//                LocalSavedStateRegistryOwner provides entry
//            ) {
//                val route = entry.destination.route
//                val screenContent = ScreenRegistry.get(route)
//                screenContent?.invoke(entry) { /* triggerBack не нужен */ }
//            }
//        }
//    }
//
//    if (previousScreen != null) {
//        SwipeBackContainer(
//            currentScreen = currentScreen,
//            previousScreen = previousScreen,
//            onSwipeBack = { navController.popBackStack() },
//            isEntering = isPush // <-- передаём флаг анимации входа
//        )
//    } else {
//        Box(modifier = modifier.fillMaxSize()) {
//            currentScreen {} // пустой triggerBack
//        }
//    }
//}
//
//
//
//typealias ScreenContent = @Composable (NavBackStackEntry, triggerBack: () -> Unit) -> Unit

//object ScreenRegistry {
//    private val screens = mutableMapOf<String, ScreenContent>()
//
//    fun register(route: String, content: ScreenContent) {
//        screens[route] = content
//    }
//
//    fun get(route: String?): ScreenContent? = screens[route]
//}
typealias ScreenContent = @Composable (triggerBack: () -> Unit) -> Unit

object ScreenRegistry {
    private val screens = mutableMapOf<String, ScreenContent>()

    fun register(route: String, content: ScreenContent) {
        if (screens[route] == null) {
            screens[route] = content
        }
    }

    fun get(route: String?): ScreenContent? = screens[route]
}
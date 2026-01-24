package com.example.soundcloudclone.ui.Models.Swipe

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList

//// Создаем Saver для SnapshotStateList
//val snapshotStateListSaver: Saver<SnapshotStateList<String>, List<String>> =
//    Saver(
//        save = { state -> state.toList() },
//        restore = { mutableStateListOf<String>().apply { addAll(it) } }
//    )
//
//// Создаем Saver для ScreenStackState
//val screenStackSaver: Saver<ScreenStackState, List<String>> =
//    Saver(
//        save = { state -> state.stack.toList() },
//        restore = { list ->
//            ScreenStackState(mutableStateListOf<String>().apply { addAll(list) })
//        }
//    )
//
//@Composable
//fun rememberSaveableScreenStack(initialRoute: String): ScreenStackState {
//    return rememberSaveable(
//        saver = screenStackSaver,
//        initialValue = ScreenStackState(mutableStateListOf(initialRoute))
//    )
//}
//
//// Обновляем класс ScreenStackState
//class ScreenStackState(val stack: SnapshotStateList<String>) {
//    fun push(route: String) {
//        stack.add(route)
//        Log.d("ScreenStackState", "push: ${stack.joinToString()}")
//    }
//
//    fun pop(): Boolean {
//        if (stack.size > 1) {
//            stack.removeLast()
//            Log.d("ScreenStackState", "pop: ${stack.joinToString()}")
//            return true
//        }
//        return false
//    }
//
//    fun current(): String = stack.last()
//}







class ScreenStackState(private val _stack: SnapshotStateList<String>) {
    val stack: List<String> get() = _stack

    var lastActionWasPush by mutableStateOf(false)

    fun push(route: String) {
        _stack.add(route)
        lastActionWasPush = true
        Log.d("ScreenStackState", "push: ${_stack.joinToString()}")
    }

    @RequiresApi(Build.VERSION_CODES.VANILLA_ICE_CREAM)
    fun pop(): Boolean {
        if (_stack.size > 1) {
            try {
                (_stack as MutableList<String>).removeAt(_stack.lastIndex)
            } catch (e: Exception) {
                val newList = _stack.dropLast(1).toMutableStateList()
                _stack.clear()
                _stack.addAll(newList)
            }
            lastActionWasPush = false
            Log.d("ScreenStackState", "pop: ${_stack.joinToString()}")
            return true
        }
        return false
    }
    fun current(): String = _stack.last()

//    @RequiresApi(Build.VERSION_CODES.VANILLA_ICE_CREAM)
//    fun pop(): Boolean {
//        if (_stack.size > 1) {
//            _stack.removeLast()
//            lastActionWasPush = false
//            Log.d("ScreenStackState", "pop: ${_stack.joinToString()}")
//            return true
//        }
//        return false
//    }
//
//    fun current(): String = _stack.last()
}



val ScreenStackSaver: Saver<ScreenStackState, List<String>> = Saver(
    save = { it.stack.toList() }, // сохраняем как обычный List
    restore = { ScreenStackState(it.toMutableStateList()) } // восстанавливаем как stateList
)


@Composable
fun rememberSaveableScreenStack(initialRoute: String): ScreenStackState {
    return rememberSaveable(saver = ScreenStackSaver) {
        ScreenStackState(mutableStateListOf(initialRoute))
    }
}





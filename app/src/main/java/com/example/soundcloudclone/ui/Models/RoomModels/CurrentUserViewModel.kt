package com.example.soundcloudclone.ui.Models.RoomModels

import android.util.Log
import androidx.compose.runtime.State
import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.soundcloudclone.room.CurrentUserRepository
import com.example.soundcloudclone.room.entities.UserEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class CurrentUserViewModel(private val repository: CurrentUserRepository) : ViewModel() {

    private val _user = MutableStateFlow<UserEntity?>(null)
    val user: StateFlow<UserEntity?> = _user

    init {
        viewModelScope.launch {
            _user.value = repository.getUser()
        }
    }

    fun saveUser(user: UserEntity) {
        if (user.id != null){
            viewModelScope.launch {
                repository.saveOrUpdateIfChanged(user)
                _user.value = user
            }
        } else {
            Log.e("ViewModel", "❗ Не сохраняю пустого пользователя: $user")
        }
    }

    suspend fun getUser(): UserEntity? {
        return repository.getUser()
    }


    fun clearUser(user: UserEntity) {
        viewModelScope.launch {
            repository.clearUser(user)
            _user.value = null
        }
    }
}

package com.example.soundcloudclone.ui.Screens.Library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import io.github.jan.supabase.SupabaseClient

class LikesViewModelFactory(
    private val supabase: SupabaseClient,
    private val userID: String
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LikesViewModel::class.java)) {
            return LikesViewModel(supabase, userID) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
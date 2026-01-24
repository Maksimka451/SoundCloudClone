package com.example.soundcloudclone.ui.Screens.Search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import io.github.jan.supabase.SupabaseClient

class SearchViewModelFactory(
    private val supabase: SupabaseClient
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SearchViewModel::class.java)) {
            return SearchViewModel(supabase) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

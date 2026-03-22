package com.example.soundcloudclone.ui.Screens.Search

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.cachedIn
import com.example.soundcloudclone.ui.Models.SupabaseClasses.TrackWithUsername
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlin.coroutines.cancellation.CancellationException


class SearchViewModel(private val supabase: SupabaseClient) : ViewModel() {

    var searchQuery by mutableStateOf("")
        private set

    val listState = LazyListState()
    var lastVisibleItemIndex = 0
    var lastVisibleItemOffset = 0

    private val queryFlow = MutableStateFlow("")

    @OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
    val tracks = queryFlow
        .debounce(300)
        .flatMapLatest { query ->

            Pager(
                config = PagingConfig(
                    pageSize = NETWORK_PAGE_SIZE,
                    prefetchDistance = 5,
                    initialLoadSize = NETWORK_PAGE_SIZE,
                    enablePlaceholders = false
                ),
                pagingSourceFactory = {
                    TracksPagingSource(supabase, query)
                }
            ).flow

        }
        .cachedIn(viewModelScope)

    init {
        queryFlow.value = ""
    }

    fun onSearchQueryChange(newQuery: String) {
        searchQuery = newQuery
        queryFlow.value = newQuery
    }
}

//class SearchViewModel(private val supabase: SupabaseClient) : ViewModel() {
//
//    var tracks by mutableStateOf<List<TrackWithUsername>>(emptyList())
//        private set
//
//    var searchQuery by mutableStateOf("")
//        private set
//
//    val listState = LazyListState()
//
//    private var debounceJob: Job? = null // Ограничивает количество запросов при ручном вводе с клавиатуры и снижает нагрузку на сервер уменьшая
//
//    init {
//        viewModelScope.launch {
//            tracks = fetchAllTracks(supabase)
//        }
//    }
//
//    fun onSearchQueryChange(newQuery: String) {
//        searchQuery = newQuery
//        debounceJob?.cancel()
//        debounceJob = viewModelScope.launch {
//            delay(300L)
//            tracks = if (newQuery.isBlank()) {
//                fetchAllTracks(supabase)
//            } else {
//                fetchSearchedTracks(supabase, newQuery)
//            }
//        }
//    }
//
//    private suspend fun fetchAllTracks(supabase: SupabaseClient): List<TrackWithUsername> {
//        return try {
//            supabase
//                .from("tracks")
//                .select(Columns.raw("*, users(nickname)"))
//                .decodeList<TrackWithUsername>()
//        } catch (e: Exception) {
//            e.printStackTrace()
//            emptyList()
//        }
//    }
//
//    private suspend fun fetchSearchedTracks(supabase: SupabaseClient, searchText: String): List<TrackWithUsername> {
//        return try {
//            supabase
//                .postgrest
//                .rpc(
//                    function = "search_tracks",
//                    parameters = buildJsonObject {
//                        put("search_text", searchText)
//                    }
//                )
//                .decodeList<TrackWithUsername>()
//        } catch (e: CancellationException) {
//            throw e
//        } catch (e: Exception) {
//            e.printStackTrace()
//            emptyList()
//        }
//    }
//}

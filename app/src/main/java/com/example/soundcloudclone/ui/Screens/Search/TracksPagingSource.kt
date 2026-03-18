package com.example.soundcloudclone.ui.Screens.Search

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.example.soundcloudclone.ui.Models.SupabaseClasses.TrackWithUsername
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.util.stream.IntStream.range

class TracksPagingSource(
    private val supabase: SupabaseClient,
    private val query: String
) : PagingSource<Int, TrackWithUsername>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, TrackWithUsername> {

        val page = params.key ?: 0
        val pageSize = params.loadSize

        return try {

            val result = if (query.isBlank()) {

                supabase
                    .from("tracks")
                    .select(Columns.raw("*, users(nickname)")) {
                        range(page * pageSize, page * pageSize + pageSize)
                    }

            } else {

                supabase.postgrest.rpc(
                    "search_tracks",
                    buildJsonObject {
                        put("search_text", query)
                        put("limit", pageSize)
                        put("offset", page * pageSize)
                    }
                )

            }

            val tracks = result.decodeList<TrackWithUsername>()

            LoadResult.Page(
                data = tracks,
                prevKey = if (page == 0) null else page - 1,
                nextKey = if (tracks.isEmpty()) null else page + 1
            )

        } catch (e: Exception) {

            LoadResult.Error(e)

        }
    }

    override fun getRefreshKey(state: PagingState<Int, TrackWithUsername>): Int? {
        return state.anchorPosition
    }
}
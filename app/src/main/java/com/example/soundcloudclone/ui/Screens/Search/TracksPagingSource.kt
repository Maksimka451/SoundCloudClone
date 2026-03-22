package com.example.soundcloudclone.ui.Screens.Search

import android.util.Log
import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.example.soundcloudclone.ui.Models.SupabaseClasses.TrackWithUsername
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.util.stream.IntStream.range

const val NETWORK_PAGE_SIZE = 20

class TracksPagingSource(
    private val supabase: SupabaseClient,
    private val query: String
) : PagingSource<Int, TrackWithUsername>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, TrackWithUsername> {

        val page = params.key ?: 0

        val from = page * NETWORK_PAGE_SIZE
        val to = from + NETWORK_PAGE_SIZE

        return try {

            val result = if (query.isBlank()) {

                supabase
                    .from("tracks")
                    .select(Columns.raw("*, users(nickname)")) {
                        order(
                            column = "title",
                            order = Order.ASCENDING
                        )
                        range(from.toLong()..to.toLong())
                    }

            } else {

                supabase.postgrest.rpc(
                    "search_tracks",
                    buildJsonObject {
                        put("search_text", query)
                        put("limit", NETWORK_PAGE_SIZE + 1)
                        put("offset", from)
                    }
                )

            }

            val tracks = result.decodeList<TrackWithUsername>()

            val uniqueTracks = tracks.distinctBy { it.id }

            val hasNextPage = tracks.size > NETWORK_PAGE_SIZE

            val finalList = if (hasNextPage) {
                uniqueTracks.dropLast(1)
            } else {
                uniqueTracks
            }

            Log.d("PagingDebug", "page=$page size=${tracks.size} from=$from to=$to")

            LoadResult.Page(
                data = finalList,
                prevKey = if (page == 0) null else page - 1,
                //nextKey = if (tracks.size < NETWORK_PAGE_SIZE) null else page + 1
                nextKey = if (hasNextPage) page + 1 else null
            )

        } catch (e: Exception) {

            LoadResult.Error(e)

        }
    }

    override fun getRefreshKey(state: PagingState<Int, TrackWithUsername>): Int? {
        return state.anchorPosition?.let { position ->
            position / NETWORK_PAGE_SIZE
        }
    }
}
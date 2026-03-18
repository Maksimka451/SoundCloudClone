package com.example.soundcloudclone.ui.Screens.Library

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.example.soundcloudclone.ui.Models.SupabaseClasses.LikedTrack
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import java.util.stream.IntStream.range

class LikesPagingSource(
    private val supabase: SupabaseClient,
    private val userId: String
) : PagingSource<Int, LikedTrack>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, LikedTrack> {

        val page = params.key ?: 0
        val pageSize = params.loadSize

        return try {

            val response = supabase
                .from("likes")
                .select(
                    Columns.raw(
                        """*, tracks(title, audio_url, cover_url, users(nickname))"""
                    )
                ) {
                    filter {
                        eq("user_id", userId)
                    }

                    range(page * pageSize, page * pageSize + pageSize)
                }

            val tracks = response.decodeList<LikedTrack>()

            LoadResult.Page(
                data = tracks,
                prevKey = if (page == 0) null else page - 1,
                nextKey = if (tracks.isEmpty()) null else page + 1
            )

        } catch (e: Exception) {

            LoadResult.Error(e)

        }
    }

    override fun getRefreshKey(state: PagingState<Int, LikedTrack>): Int? {
        return state.anchorPosition
    }
}
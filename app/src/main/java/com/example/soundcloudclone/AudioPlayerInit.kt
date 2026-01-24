package com.example.soundcloudclone

import android.app.Application
import android.util.Log
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.soundcloudclone.AudioPlayer.AudioPlayer
import com.example.soundcloudclone.room.AppDatabase
import com.example.soundcloudclone.ui.Models.SupabaseClasses.LikedTrack
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.storage.Storage

class MyApp : Application() {

    lateinit var supabase: SupabaseClient
        private set

    lateinit var database: AppDatabase
        private set


    override fun onCreate() {
        super.onCreate()
        // Инициализация аудиоплеера
        AudioPlayer.init(this)
        //Инициализация баз данных Room
        database = AppDatabase.getInstance(this)

        supabase = createSupabaseClient(
            supabaseUrl = "https://neyktnookxxwwbucrbnw.supabase.co",
            supabaseKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Im5leWt0bm9va3h4d3didWNyYm53Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3NDIwMzYzNDcsImV4cCI6MjA1NzYxMjM0N30.1r6f1BxqwD_BfCj8Pdjdn_S19-JDtfRrAi_pfmvJmJY"
        ) {
            install(Auth)
            install(Postgrest)
            install(Storage)
        }

    }
}


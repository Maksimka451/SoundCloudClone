package com.example.soundcloudclone

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.soundcloudclone.ui.Models.AppBars.NonScrollAppBar
import com.example.soundcloudclone.ui.Screens.SignUpScreen
import com.example.soundcloudclone.ui.theme.JetnewsTheme

class SignUpPageActivity : ComponentActivity() {

    private var showAllContent by mutableStateOf(true)
    private var successSignUp by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val supabase = (application as MyApp).supabase

        setContent {
            JetnewsTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        NonScrollAppBar("SoundCloud", R.drawable.soundcloud)
                        SignUpScreen(
                            showAllContent = showAllContent,
                            successSignUp = successSignUp,
                            onButtonClick = {
                                showAllContent = false
                                successSignUp = true
                            },
                            supabase
                        )
                    }
                }

            }
        }
    }
}
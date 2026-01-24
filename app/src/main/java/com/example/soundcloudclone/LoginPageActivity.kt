package com.example.soundcloudclone

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.soundcloudclone.room.CurrentUserRepository
import com.example.soundcloudclone.room.entities.UserEntity
import com.example.soundcloudclone.ui.Models.AppBars.NonScrollAppBar
import com.example.soundcloudclone.ui.Models.RoomModels.CurrentUserViewModel
import com.example.soundcloudclone.ui.Models.RoomModels.CurrentUserViewModelFactory
import com.example.soundcloudclone.ui.Screens.LoginScreen
import com.example.soundcloudclone.ui.theme.JetnewsTheme
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.filterNot
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LoginPageActivity : ComponentActivity() {

    private var isReady = false
    private lateinit var userRepository: CurrentUserRepository
    private lateinit var viewModel: CurrentUserViewModel

    override fun onCreate(savedInstanceState: Bundle?) {

        val splashScreen = installSplashScreen()
        splashScreen.setKeepOnScreenCondition { !isReady }

        super.onCreate(savedInstanceState)

        val supabase = (application as MyApp).supabase

        val database = (application as MyApp).database

        val userDao = database.userDao()

        userRepository = CurrentUserRepository(userDao)

        viewModel = ViewModelProvider(
            this,
            CurrentUserViewModelFactory(userRepository)
        )[CurrentUserViewModel::class.java]

        lifecycleScope.launch {

            supabase.auth.sessionStatus
                .filterNot { it is SessionStatus.Initializing }
                .first()

            val localUser = viewModel.getUser()
            Log.d("RoomLogin", "LocalUser = $localUser")

            val session = supabase.auth.currentSessionOrNull()
            val hasInternet = isInternetAvailable(applicationContext)

            val isTokenValid = if (hasInternet && session != null) {
                try {
                    supabase.auth.retrieveUserForCurrentSession()
                    true
                } catch (e: Exception) {
                    false
                }
            } else {
                false
            }
//
//            when {
//                session != null && isTokenValid -> {
//                    Log.d("ViewModel0", session.user?.email.toString())
//                    Log.d("ViewModel0", isTokenValid.toString())
//                    Log.d("ViewModel0", hasInternet.toString())
//                    startActivity(Intent(this@LoginPageActivity, MainActivity::class.java))
//                    finish()
//                }
//
//                localUser != null -> {
//                    Log.d("ViewModel4", localUser.toString())
//                    Log.d("ViewModel45", "localUser: $localUser (is null? ${localUser == null})")
//                    startActivity(Intent(this@LoginPageActivity, MainActivity::class.java))
//                    finish()
//                }
//
//                else -> {
//                    isReady = true
//                    setContent {
//                        JetnewsTheme {
//                            Surface(
//                                modifier = Modifier.fillMaxSize(),
//                                color = MaterialTheme.colorScheme.background
//                            ) {
//                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
//                                    NonScrollAppBar("SoundCloud", R.drawable.soundcloud)
//                                    LoginScreen(supabase)
//                                }
//                            }
//                        }
//                    }
//                }
//            }

            if (session != null && isTokenValid) {
                // Онлайн и сессия валидна — пускаем
                startActivity(Intent(this@LoginPageActivity, MainActivity::class.java))
                finish()
                Log.d("RoomSessionValid", session.user?.email.toString())
                Log.d("RoomSessionValid", isTokenValid.toString())
                Log.d("RoomSessionValid", hasInternet.toString())
            } else if (localUser != null) {
                Log.d("RoomSession", localUser.toString())
                // Оффлайн, но есть локальный пользователь — пускаем
                startActivity(Intent(this@LoginPageActivity, MainActivity::class.java))
                finish()
            } else {
                // Ни сессии, ни локального пользователя — открываем Login
                isReady = true
                setContent {
                    JetnewsTheme {
                        Surface(
                            modifier = Modifier.fillMaxSize(),
                            color = MaterialTheme.colorScheme.background
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                NonScrollAppBar("SoundCloud", R.drawable.soundcloud)
                                LoginScreen(supabase)
                            }
                        }
                    }
                }
            }
            //////////////////////////////////////////////////////////////

//            supabase.auth.sessionStatus
//                .filterNot { it is SessionStatus.Initializing } // Ждём окончания загрузки
//                .first { true } // Берём первый статус после загрузки
//
//            when (val status = supabase.auth.sessionStatus.value) {
//                is SessionStatus.Authenticated -> {
//                    // Если пользователь авторизован — сразу в Main
//                    startActivity(Intent(this@LoginPageActivity, MainActivity::class.java))
//                    finish()
//                }
//
//                is SessionStatus.NotAuthenticated -> {
//                    // Пользователь не авторизован — показываем Login
//                    isReady = true
//                    setContent {
//                        JetnewsTheme {
//                            Surface(
//                                modifier = Modifier.fillMaxSize(),
//                                color = MaterialTheme.colorScheme.background
//                            ) {
//                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
//                                    NonScrollAppBar("SoundCloud", R.drawable.soundcloud)
//                                    LoginScreen(supabase)
//                                }
//                            }
//                        }
//                    }
//                }
//
//                else -> {
//                    // На всякий случай
//                    isReady = true
//                    setContent {
//                        JetnewsTheme {
//                            Surface(
//                                modifier = Modifier.fillMaxSize(),
//                                color = MaterialTheme.colorScheme.background
//                            ) {
//                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
//                                    NonScrollAppBar("SoundCloud", R.drawable.soundcloud)
//                                    LoginScreen(supabase)
//                                }
//                            }
//                        }
//                    }
//                }
//            }

        }
    }
}

fun isInternetAvailable(context: Context): Boolean {
    val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val activeNetwork = connectivityManager.activeNetworkInfo
    return activeNetwork != null && activeNetwork.isConnected
}

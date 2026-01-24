package com.example.soundcloudclone.ui.Screens

import android.content.Intent
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.soundcloudclone.MainActivity
import com.example.soundcloudclone.R
import com.example.soundcloudclone.SignUpPageActivity
import com.example.soundcloudclone.ui.Models.AppBars.NonScrollAppBar
import com.example.soundcloudclone.ui.theme.JetnewsTheme
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.exception.AuthRestException
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionSource
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import kotlinx.coroutines.launch

@Composable
public fun LoginScreen(supabase: SupabaseClient){
    var emailText by rememberSaveable { mutableStateOf("") }
    var passwordText by rememberSaveable { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()


    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Icon(
            painter = painterResource(id = R.drawable.soundcloud),
            contentDescription = null,
            modifier = Modifier.size(width = 300.dp, height = 200.dp)
            )

        Text(text = "Login", style = MaterialTheme.typography.headlineLarge.copy(
            fontSize = 20.sp
        ))

        //EMAIL TEXTFIELD
        OutlinedTextField(
            value = emailText,
            onValueChange = {newText -> emailText = newText},
            label = { Text(text = "Email",
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 18.sp, color = Color.Gray
                ))
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.primary,
                disabledBorderColor = MaterialTheme.colorScheme.primary,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 20.dp),
            shape = MaterialTheme.shapes.small
        )
        // PASSWORD TEXTFIELD
        OutlinedTextField(
            value = passwordText,
            onValueChange = {newText -> passwordText = newText},
            label = { Text(text = "Password",
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 18.sp, color = Color.Gray
                ))
            },
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                val image = if (passwordVisible) painterResource(id = R.drawable.visibility) else painterResource(
                    id = R.drawable.visibility_off
                )
                val description = if (passwordVisible) "Скрыть пароль" else "Показать пароль"

                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Image(painter = image, contentDescription = description, colorFilter = ColorFilter.tint(Color.Red.copy(alpha = 0.5f)))
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.primary,
                disabledBorderColor = MaterialTheme.colorScheme.primary,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 20.dp),
            shape = MaterialTheme.shapes.small
        )

        Button(
            onClick = {
                coroutineScope.launch {
                    try {
                        // Пытаемся войти в аккаунт
                        supabase.auth.signInWith(Email) {
                            email = emailText
                            password = passwordText
                        }

                        // Отслеживаем статус сессии
                        supabase.auth.sessionStatus.collect { session ->
                            when (session) {
                                is SessionStatus.Authenticated -> {
                                    println("Received new authenticated session.")
                                    when (session.source) {
                                        is SessionSource.SignIn -> {
                                            println("User signed in! 🎉")
                                            Log.d("ViewModel3", session.session.user?.email.toString())
                                            // Успешный вход, переходим к новому Activity
                                            val intent = Intent(context, MainActivity::class.java)
                                            context.startActivity(intent)
                                        }
                                        else -> Unit
                                    }
                                }

                                SessionStatus.Initializing -> println("Initializing")

                                //is SessionStatus.NotAuthenticated -> {
                                //    Toast.makeText(context, "Ошибка: Неверные учетные данные!", Toast.LENGTH_SHORT).show()
                                //}

                                is SessionStatus.RefreshFailure -> {
                                    val errorMessage = session.cause
                                    Toast.makeText(context, "Ошибка сети: $errorMessage", Toast.LENGTH_SHORT).show()
                                }

                                else -> Unit
                            }
                        }
                    } catch (e: AuthRestException) {
                        val errorMessage = e.errorDescription
                        Toast.makeText(context, "Ошибка: $errorMessage", Toast.LENGTH_SHORT).show()
                        println("Ошибка входа: $errorMessage") // Для отладки
                    } catch (e: Exception) {
                        val errorMessage = e.localizedMessage
                        Toast.makeText(context, "Ошибка: $errorMessage", Toast.LENGTH_SHORT).show()
                        println("Ошибка входа: $errorMessage") // Для отладки
                    }
                }
            },
            modifier = Modifier.padding(top = 60.dp)
        ) {
            Text("Login", style = MaterialTheme.typography.titleLarge.copy(fontSize = 15.sp))
        }




        Text(
            text = "Don`t have an account? Sign up now",
            color = Color.Red.copy(alpha = 0.5f),
            modifier = Modifier.padding(top = 10.dp)
                .clickable {
                    val intent = Intent(context, SignUpPageActivity::class.java)
                    context.startActivity(intent)
                })

        Row(
            modifier = Modifier
                .padding(top = 60.dp, start = 20.dp, end = 20.dp)
                .fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceBetween
        ){
            IconButton(
                onClick = {
                    coroutineScope.launch {
                        try {
                            // Пытаемся войти в аккаунт
                            supabase.auth.signInWith(Google)

                            // Отслеживаем статус сессии
                            supabase.auth.sessionStatus.collect { session ->
                                when (session) {
                                    is SessionStatus.Authenticated -> {
                                        println("Received new authenticated session.")
                                        when (session.source) {
                                            is SessionSource.SignIn -> {
                                                println("User signed in! 🎉")
                                                // Успешный вход, переходим к новому Activity
                                                val intent = Intent(context, MainActivity::class.java)
                                                context.startActivity(intent)
                                            }
                                            else -> Unit
                                        }
                                    }

                                    SessionStatus.Initializing -> println("Initializing")

                                    //is SessionStatus.NotAuthenticated -> {
                                    //    Toast.makeText(context, "Ошибка: Неверные учетные данные!", Toast.LENGTH_SHORT).show()
                                    //}

                                    is SessionStatus.RefreshFailure -> {
                                        val errorMessage = session.cause
                                        Toast.makeText(context, "Ошибка сети: $errorMessage", Toast.LENGTH_SHORT).show()
                                    }

                                    else -> Unit
                                }
                            }
                        } catch (e: AuthRestException) {
                            val errorMessage = e.errorDescription
                            Toast.makeText(context, "Ошибка: $errorMessage", Toast.LENGTH_SHORT).show()
                            println("Ошибка входа: $errorMessage") // Для отладки
                        } catch (e: Exception) {
                            val errorMessage = e.localizedMessage
                            Toast.makeText(context, "Ошибка: $errorMessage", Toast.LENGTH_SHORT).show()
                            println("Ошибка входа: $errorMessage") // Для отладки
                        }
                    }
                },
                modifier = Modifier
                    .clip(RoundedCornerShape(30.dp))
                    .size(55.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.google),
                    contentDescription = null,
                    modifier = Modifier
                        .size(width = 55.dp, height = 55.dp)
                )
            }
            IconButton(
                onClick = {},
                modifier = Modifier
                    .clip(RoundedCornerShape(30.dp))
                    .size(55.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.facebook),
                    contentDescription = null,
                    modifier = Modifier
                        .size(width = 55.dp, height = 55.dp)
                )
            }
            IconButton(
                onClick = {},
                modifier = Modifier
                    .clip(RoundedCornerShape(30.dp))
                    .size(55.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.vk),
                    contentDescription = null,
                    modifier = Modifier
                        .size(width = 55.dp, height = 55.dp)
                )
            }
            IconButton(
                onClick = {},
                modifier = Modifier
                    .clip(RoundedCornerShape(30.dp))
                    .size(55.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.apple),
                    contentDescription = null,
                    modifier = Modifier
                        .size(width = 55.dp, height = 55.dp)
                )
            }
            IconButton(
                onClick = {},
                modifier = Modifier
                    .clip(RoundedCornerShape(30.dp))
                    .size(55.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.social),
                    contentDescription = null,
                    modifier = Modifier
                        .size(width = 55.dp, height = 55.dp)
                )
            }
        }
    }
}



//@Preview(showBackground = true)
//@Composable
//fun LoginPreview() {
//    JetnewsTheme {
//        Surface(
//            modifier = Modifier.fillMaxSize(),
//            color = MaterialTheme.colorScheme.background
//        ) {
//            Column(
//                horizontalAlignment = Alignment.CenterHorizontally
//            ) {
//                NonScrollAppBar("SoundCloud", R.drawable.soundcloud)
//                LoginScreen()
//            }
//        }
//
//    }
//}
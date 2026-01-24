package com.example.soundcloudclone.ui.Screens

import android.content.Intent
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.soundcloudclone.LoginPageActivity
import com.example.soundcloudclone.R
import com.example.soundcloudclone.ui.Models.SupabaseClasses.User
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionSource
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
public fun SignUpScreen(
    showAllContent: Boolean,
    successSignUp: Boolean,
    onButtonClick: () -> Unit,
    supabase: SupabaseClient
){
    var emailText by rememberSaveable { mutableStateOf("") }
    var usernameText by rememberSaveable { mutableStateOf("") }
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

        if (successSignUp){
            Text(
                text = "You successfully created a new account!",
                style = MaterialTheme.typography.headlineLarge.copy(
                fontSize = 24.sp),
                maxLines = 2,
                modifier = Modifier.padding(start = 5.dp, end = 5.dp),
                textAlign = TextAlign.Center
            )
        }

        if (!successSignUp) {
            Text(text = "Sign Up", style = MaterialTheme.typography.headlineLarge.copy(
                fontSize = 20.sp
            ))
        }

        if(showAllContent){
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
                        Image(painter = image, contentDescription = description, colorFilter = ColorFilter.tint(
                            Color.Red.copy(alpha = 0.5f)))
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

            OutlinedTextField(
                value = usernameText,
                onValueChange = {newText -> usernameText = newText},
                label = { Text(text = "Nickname",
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

            Button(
                onClick = {
                    // Auth
                    coroutineScope.launch {
                        supabase.auth.signUpWith(Email) {
                            email = emailText
                            password = passwordText
                        }

                        supabase.auth.sessionStatus.collect {
                            when(it) {
                                is SessionStatus.Authenticated -> {
                                    println("Received new authenticated session.")
                                    when(it.source) { //Check the source of the session
                                        SessionSource.External -> TODO()
                                        is SessionSource.Refresh -> TODO()
                                        is SessionSource.SignIn -> {println("user signIn hihihhhihihihihihihhihih")}
                                        is SessionSource.SignUp -> {
                                            println("user signUp hihihhhihihihihihihhihih")
                                            val userID = supabase.auth.retrieveUserForCurrentSession().id
                                            val userEmail = supabase.auth.retrieveUserForCurrentSession().email
                                            val userCreatedAt = supabase.auth.retrieveUserForCurrentSession().createdAt
                                            val user = User(userID, userEmail, userCreatedAt, usernameText)
                                            supabase.from("users").insert(user)
                                            // Почему-то вылетает Activity
                                            onButtonClick()
                                        }
                                        SessionSource.Storage -> TODO()
                                        SessionSource.Unknown -> TODO()
                                        is SessionSource.UserChanged -> TODO()
                                        is SessionSource.UserIdentitiesChanged -> TODO()
                                        SessionSource.AnonymousSignIn -> TODO()
                                    }
                                }
                                SessionStatus.Initializing -> println("Initializing")
                                is SessionStatus.RefreshFailure -> println("Refresh failure ${it.cause}") //Either a network error or a internal server error
                                is SessionStatus.NotAuthenticated -> {
                                    if(it.isSignOut) {
                                        println("User signed out")
                                    } else {
                                        println("User not signed in")
                                    }
                                }

                                is SessionStatus.Authenticated -> {println("user authenticated hihihihihihihihih")}
                                SessionStatus.Initializing -> TODO()
                                is SessionStatus.NotAuthenticated -> TODO()
                                is SessionStatus.RefreshFailure -> TODO()
                            }
                        }


                    }
                },
                modifier = Modifier.padding(top = 20.dp)
            ) {
                Text("Sign Up", style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 15.sp
                ))
            }
        }


        Text(
            text = "Already have an account? Login",
            color = Color.Red.copy(alpha = 0.5f),
            modifier = Modifier
                .padding(top = 10.dp)
                .clickable {
                    val intent = Intent(context, LoginPageActivity::class.java)
                    context.startActivity(intent)
                })

        Row(
            modifier = Modifier
                .padding(top = 60.dp, start = 20.dp, end = 20.dp)
                .fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceBetween
        ){
            IconButton(
                onClick = {},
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
//fun SignUpPreview() {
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
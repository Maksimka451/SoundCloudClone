package com.example.soundcloudclone.ui.Models.AppBars

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.soundcloudclone.R
import com.example.soundcloudclone.ui.Models.SupabaseClasses.Track
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.storage.Storage
import io.github.jan.supabase.storage.UploadStatus
import io.github.jan.supabase.storage.storage
import io.github.jan.supabase.storage.uploadAsFlow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
public fun HomeAppBar(label: String, scrollBehavior: TopAppBarScrollBehavior) {

    val context = LocalContext.current


    TopAppBar(
        navigationIcon = {
            Box(
                modifier = Modifier
                    .size(width = 120.dp, height = 30.dp)
                    .padding(start = 5.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFFbf1f82), Color(0xFFed461c)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ){
                Text(
                    text = "Get Next Pro",
                    color = Color.White,
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.W500
                    ),
                )
            }
        },
        title = {
            Row(
                modifier = Modifier.padding(start = 40.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    color = Color.White,
                    style = TextStyle(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.W500
                    ),
                    //style = MaterialTheme.typography.displaySmall.copy(
                        //fontWeight = FontWeight.Medium
                    //)
                )



                UploadTrackIconTrigger(context = context) {}

                Icon(
                    painter = painterResource(id = R.drawable.message),
                    contentDescription = null,
                    tint = Color.LightGray,
                    modifier = Modifier
                        .padding(start = 20.dp)
                        .size(width = 22.dp, height = 22.dp)
                        .clickable {
                        }
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(Color(0xFF161716)),
        scrollBehavior = scrollBehavior
    )
}

@Composable
fun UploadTrackIconTrigger(context: Context, onUploadSuccess: () -> Unit) {
    var triggerDialog by remember { mutableStateOf(false) }

    Icon(
        painter = painterResource(id = R.drawable.arrow_up_circle),
        contentDescription = null,
        tint = Color.LightGray,
        modifier = Modifier
            .padding(start = 70.dp)
            .size(width = 20.dp, height = 20.dp)
            .clickable {
                triggerDialog = true
            }
    )

    if (triggerDialog) {
        UploadTrackDialog(
            context = context,
            onUploadSuccess = {
                triggerDialog = false
                onUploadSuccess()
            }
        )
    }
}

@Composable
fun UploadTrackDialog(
    context: Context,
    onUploadSuccess: () -> Unit
) {

    val supabase = createSupabaseClient(
        supabaseUrl = "https://neyktnookxxwwbucrbnw.supabase.co",
        supabaseKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Im5leWt0bm9va3h4d3didWNyYm53Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3NDIwMzYzNDcsImV4cCI6MjA1NzYxMjM0N30.1r6f1BxqwD_BfCj8Pdjdn_S19-JDtfRrAi_pfmvJmJY"
    ) {
        install(Auth)
        install(Storage)
        install(Postgrest)
    }


    var selectedTrackUri by remember { mutableStateOf<Uri?>(null) }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var uploadProgress by remember { mutableStateOf(0f) }
    var showMetadataDialog by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            selectedTrackUri = uri
            showMetadataDialog = true
        }
    }

    var title by remember { mutableStateOf("") }
    var genre by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    if (!showMetadataDialog) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text("Выберите трек для загрузки") },
            text = {
                Button(onClick = { launcher.launch("audio/*") }) {
                    Text("Выбрать файл")
                }
            },
            confirmButton = {},
            dismissButton = {}
        )
    } else {
        AlertDialog(
            onDismissRequest = {},
            title = { Text("Загрузка трека") },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    LinearProgressIndicator(progress = uploadProgress / 100f)
                    Text("Прогресс: ${uploadProgress.toInt()}%")

                    Spacer(modifier = Modifier.height(16.dp))

                    val imageLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) {
                        selectedImageUri = it
                    }

                    Button(onClick = {
                        imageLauncher.launch("image/*")
                    }) {
                        Text("Выбрать обложку")
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Название трека") })
                    OutlinedTextField(value = genre, onValueChange = { genre = it }, label = { Text("Жанр") })
                    OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Описание") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    val trackUri = selectedTrackUri ?: return@Button
                    val imageUri = selectedImageUri ?: return@Button

                    CoroutineScope(Dispatchers.IO).launch {
                        val trackBytes = context.contentResolver.openInputStream(trackUri)?.readBytes() ?: return@launch
                        val imageBytes = context.contentResolver.openInputStream(imageUri)?.readBytes() ?: return@launch

                        val trackName = "track_${System.currentTimeMillis()}.mp3"
                        val imageName = "cover_${System.currentTimeMillis()}.jpg"

                        val flow = supabase.storage.from("tracks").uploadAsFlow(trackName, trackBytes) {
                            upsert = true
                        }

                        flow.collect { status ->
                            when (status) {
                                is UploadStatus.Progress -> {
                                    uploadProgress = status.totalBytesSend.toFloat() / status.contentLength * 100f
                                }
                                is UploadStatus.Success -> {
                                    supabase.storage.from("covers").upload(imageName, imageBytes) {
                                        upsert = true
                                    }

                                    val audioUrl = supabase.storage.from("public-bucket").publicUrl("tracks/$trackName")
                                    // Получение полного пути к треку в хранилище
                                    val coverUrl = supabase.storage.from("public-bucket").publicUrl("covers/$imageName")

                                    val convertCoverUrl = convertCoverUrl(coverUrl)
                                    val convertAudioUrl = convertAudioUrl(audioUrl)
                                    // Получение полного пути к обложке в хранилище
                                    val userID = supabase.auth.retrieveUserForCurrentSession().id
                                    val track = Track(
                                        title = title,
                                        artist_id = userID,
                                        album_id = null,
                                        genre = genre,
                                        description = description,
                                        audio_url = convertAudioUrl,
                                        cover_url = convertCoverUrl,
                                        length = "2:36",
                                        listeners = "357K"
                                        )
                                    supabase.from("tracks").insert(track)// загрузка данных о треке
                                    withContext(Dispatchers.Main) {
                                        onUploadSuccess()
                                    }
                                }
                            }
                        }
                    }
                }) {
                    Text("Загрузить")
                }
            },
            dismissButton = {
                Button(onClick = { showMetadataDialog = false }) {
                    Text("Отмена")
                }
            }
        )
    }
}

fun convertCoverUrl(url: String): String {
    // Сначала удаляем "public-bucket/"
    var modifiedUrl = url.replace("public-bucket/", "")
    // Затем добавляем "/" после "covers"
    modifiedUrl = modifiedUrl.replace("/covers", "/covers/")
    return modifiedUrl
}

fun convertAudioUrl(url: String): String {
    // Сначала удаляем "public-bucket/"
    var modifiedUrl = url.replace("public-bucket/", "")
    // Затем добавляем "/" после "covers"
    modifiedUrl = modifiedUrl.replace("/tracks", "/tracks/")
    return modifiedUrl
}




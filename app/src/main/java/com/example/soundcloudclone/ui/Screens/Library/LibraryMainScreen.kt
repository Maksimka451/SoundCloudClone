package com.example.soundcloudclone.ui.Screens.Library

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.soundcloudclone.R
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource

@Composable
fun LibraryMainScreen(
    onNavigate: (String) -> Unit,
    paddingValues: PaddingValues,
    hazeState: HazeState
) {
    Column(
        modifier = Modifier
            .fillMaxSize().padding(paddingValues)
            .hazeSource(hazeState, zIndex = 0f)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().padding(top = 15.dp)
        ) {
            Text(
                text = "Library",
                color = Color.White,
                style = TextStyle(
                    fontSize = 20.sp,
                    fontWeight = FontWeight.W500
                ),
                modifier = Modifier.align(Alignment.Center)
            )

            Row(
                modifier = Modifier.align(Alignment.CenterEnd),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.settings_2),
                    contentDescription = null,
                    tint = Color.LightGray,
                    modifier = Modifier
                        .padding(start = 20.dp)
                        .size(27.dp)
                )
                Image(
                    painter = painterResource(id = R.drawable.opium),
                    contentDescription = null,
                    modifier = Modifier
                        .padding(start = 10.dp)
                        .size(42.dp)
                        .clip(RoundedCornerShape(30.dp))
                        .border(0.1.dp, Color.Gray, RoundedCornerShape(30.dp)),
                    contentScale = ContentScale.Crop
                )
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        LibraryMenu("Your likes", onClick = {onNavigate("likes")})
        LibraryMenu("Playlists")
        LibraryMenu("Albums")
        LibraryMenu("Following")
        LibraryMenu("Stations")
        LibraryMenu("Your insights")
        LibraryMenu("Your uploads")

        Text(
            text = "Recently played",
            style = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.W500),
            modifier = Modifier.padding(top = 35.dp),
            color = Color.White
        )
    }
}


@Composable
fun LibraryMenu(textMenu: String, onClick: ((String) -> Unit)? = null){
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clickable {onClick?.invoke(textMenu) }
    ) {
        Text(
            text = textMenu,
            color = Color.White,
            style = TextStyle(
                fontSize = 20.sp,
                fontWeight = FontWeight.W300
            ),
            modifier = Modifier.align(Alignment.CenterStart)
        )
        Row(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .height(56.dp)
                .clickable { onClick?.invoke(textMenu) },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(id = R.drawable.arrow_right),
                contentDescription = null,
                tint = Color.LightGray,
                modifier = Modifier
                    .size(width = 18.dp, height = 18.dp)
                    .clickable {onClick?.invoke(textMenu)}
            )
        }
    }
}
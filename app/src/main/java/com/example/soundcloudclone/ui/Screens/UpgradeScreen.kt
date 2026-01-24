package com.example.soundcloudclone.ui.Screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.soundcloudclone.R
import com.example.soundcloudclone.ui.Models.LocalHazeState
import com.example.soundcloudclone.ui.theme.JetnewsTheme
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource

@Composable
public fun UpgradeScreen(hazeState: HazeState) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF992e67), Color(0xFFe368aa)
                        )
                    )
                )
                .hazeSource(hazeState, zIndex = 0f)
        ) {
            Column(
                modifier = Modifier.padding(start = 25.dp, end = 25.dp,),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "What`s next in music is first on SoundCloud",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.W500,
                        fontSize = 30.sp,
                        lineHeight = 40.sp
                    ),
                    modifier = Modifier.padding(top = 35.dp, bottom = 10.dp),
                    color = Color.White
                )

                Box(
                    modifier = Modifier
                        .size(width = 350.dp, height = 470.dp)
                        .fillMaxSize()
                        .background(color = Color.Black)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 90.dp, height = 25.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(color = Color(0xFF4742db)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "FOR ARTISTS",
                                style = TextStyle(
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.W500
                                ),
                                color = Color.Black
                            )
                        }
                        Row(
                            modifier = Modifier
                                .padding(top = 8.dp)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.Start,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Next Pro",
                                style = TextStyle(
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.W500
                                ),
                                color = Color.White
                            )
                            Image(
                                modifier = Modifier
                                    .padding(start = 5.dp)
                                    .size(width = 18.dp, height = 18.dp),
                                painter = painterResource(id = R.drawable.star_circle_2),
                                contentDescription = null
                            )
                        }
                        Text(
                            text = "9 990,00 ₽/year",
                            style = TextStyle(
                                fontSize = 18.sp,
                                fontWeight = FontWeight.W500
                            ),
                            color = Color.White,
                            modifier = Modifier.padding(top = 10.dp)
                        )
                        //Строка с галочкой и текстом
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 25.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(width = 18.dp, height = 18.dp)
                            )
                            Spacer(modifier = Modifier.size(width = 11.dp, height = 2.dp))
                            Text(
                                text = "Unlimited track uploads",
                                style = TextStyle(
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.W300
                                ),
                                color = Color.White
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(width = 18.dp, height = 18.dp)
                            )
                            Spacer(modifier = Modifier.size(width = 11.dp, height = 2.dp))
                            Text(
                                text = "Get paid directly and more fairly",
                                style = TextStyle(
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.W300
                                ),
                                color = Color.White
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(width = 18.dp, height = 18.dp)
                            )
                            Spacer(modifier = Modifier.size(width = 11.dp, height = 2.dp))
                            Text(
                                text = "Discover and connect with your biggest fans",
                                style = TextStyle(
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.W300,
                                    lineHeight = 26.sp
                                ),
                                color = Color.White,
                                maxLines = 2,
                                modifier = Modifier.width(230.dp)
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(width = 18.dp, height = 18.dp)
                            )
                            Spacer(modifier = Modifier.size(width = 11.dp, height = 2.dp))
                            Text(
                                text = "Unlimited distribution to all major streaming and social platforms",
                                style = TextStyle(
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.W300,
                                    lineHeight = 26.sp
                                ),
                                color = Color.White,
                                maxLines = 2
                            )
                        }

                        Button(
                            onClick = { /*TODO*/ },
                            colors = ButtonDefaults.buttonColors(Color.White),
                            modifier = Modifier
                                .size(width = 330.dp, height = 70.dp)
                                .padding(top = 25.dp)
                        ) {
                            Text(
                                text = "Subscribe now",
                                style = TextStyle(
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.W500
                                ),
                                color = Color.Black
                            )
                        }

                        Text(
                            text = "Cancel anytime.",
                            style = TextStyle(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.W300
                            ),
                            color = Color.LightGray,
                            modifier = Modifier.padding(top = 20.dp)
                        )

                        Text(
                            text = "Restrictions apply",
                            style = TextStyle(
                                fontSize = 16.sp,
                                fontWeight = FontWeight.W300
                            ),
                            color = Color(0xFF6A8DF5),
                            modifier = Modifier.padding(top = 10.dp)
                        )

                    }
                }
            }
        }
    }
}

//@Preview(showBackground = true)
//@Composable
//fun UpgradePreview() {
//    UpgradeScreen()
//}
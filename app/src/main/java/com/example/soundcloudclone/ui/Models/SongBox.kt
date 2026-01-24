package com.example.soundcloudclone.ui.Models

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@Composable
public fun SongBox(songWriter: String?, songLabel: String?, amountOfTime: String?, image: Int, amountOfListeners: String?, onTrackSelected:(String?, String?) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 20.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable {
                onTrackSelected(
                    songLabel, songWriter
                )
            }
    ) {
        Image(
            painter = painterResource(id = image),
            contentDescription = null,
            modifier = Modifier
                .size(width = 75.dp, height = 75.dp)
                .clip(RoundedCornerShape(10.dp))
                .border(width = 0.5.dp, color = Color.Gray, shape = RoundedCornerShape(10.dp)),
        )

        Column(
            modifier = Modifier.padding(horizontal = 12.dp)
        ) {
            if (songLabel != null) {
                Text(text = songLabel,
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontWeight = FontWeight.W500
                    ),
                    maxLines = 1, // Ограничение текста одной строкой
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.width(250.dp),
                    color = Color.White
                )
            }
            if (songWriter != null) {
                Text(
                    text = songWriter,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium
                    ),
                    color = Color.LightGray,
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .width(200.dp)
                )
            }
            Row(
                modifier = Modifier.padding(top = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier
                        .size(width = 20.dp, height = 20.dp),
                    tint = Color.LightGray
                )
                if (amountOfListeners != null) {
                    Text(
                        text = amountOfListeners,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Medium
                        ),
                        color = Color.LightGray,
                        modifier = Modifier.padding(start = 10.dp)
                    )
                }
                if (amountOfTime != null) {
                    Text(
                        text = amountOfTime,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Medium
                        ),
                        color = Color.LightGray,
                        modifier = Modifier.padding(start = 10.dp)
                    )
                }
            }
        }
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.CenterEnd
        ) {
            IconButton(
                onClick = { /*TODO*/ },
                modifier = Modifier
                    .padding(top = 25.dp)
                    .rotate(90f)
            ) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = null,
                    tint = Color.LightGray
                )
            }

        }
    }
}
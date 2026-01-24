package com.example.soundcloudclone.ui.Models.AppBars

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.soundcloudclone.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
public fun NonScrollAppBar(label: String, image: Int) {

    TopAppBar(
        navigationIcon = {
            Icon(
                painter = painterResource(id = image),
                contentDescription = null,
                modifier = Modifier.padding(horizontal = dimensionResource(id = R.dimen.padding_semi_small)).size(width = 20.dp, height = 20.dp),
                tint = Color.White,
            )
        },
        title = {
            Text(
                text = label,
                color = Color.White,
                style = MaterialTheme.typography.displaySmall.copy(
                    fontWeight = FontWeight.Medium
                ))
        },
        colors = TopAppBarDefaults.topAppBarColors(MaterialTheme.colorScheme.primary)
    )
}
package com.example.soundcloudclone.ui.Models

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.soundcloudclone.R
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource

@Composable
public fun SongsList(onTrackSelected: (String?, String?) -> Unit, hazeState: HazeState) {
    LazyColumn(
        modifier = Modifier.padding(start = 8.dp, end = 8.dp, bottom = 60.dp).hazeSource(hazeState, zIndex = 0f),
        contentPadding = PaddingValues(bottom = 100.dp)
    ) {
        item {
            SongBox(
                "Кишлак",
                "Тупые предки",
                "2:46",
                R.drawable.stupid,
                "256,9K",
                onTrackSelected
            )
            SongBox(
                "Автостопом по фазе сна",
                "Слепые",
                "4:23",
                R.drawable.opium,
                "256,9K",
                onTrackSelected
            )
            SongBox(
                "Кишлак",
                "Апноэ",
                "3:12",
                R.drawable.apnoe,
                "256,9K",
                onTrackSelected
            )
            SongBox(
                "Автостопом по фазе сна",
                "Зачем я сегодня проснулся",
                "3:22",
                R.drawable.zysp,
                "256,9K",
                onTrackSelected
            )
            SongBox(
                "Автостопом по фазе сна",
                "Порно",
                "2:53",
                R.drawable.opium,
                "256,9K",
                onTrackSelected
            )
            SongBox(
                "Автостопом по фазе сна",
                "Опиаты",
                "3:05",
                R.drawable.opium,
                "256,9K",
                onTrackSelected
            )
            SongBox(
                "Автостопом по фазе сна",
                "Героиновый шейк",
                "2:33",
                R.drawable.opium,
                "256,9K",
                onTrackSelected
            )
            SongBox(
                "Автостопом по фазе сна",
                "Открой мне",
                "3:16",
                R.drawable.opium,
                "256,9K",
                onTrackSelected
            )
            SongBox(
                "Автостопом по фазе сна",
                "Я летаю во Вселенной",
                "2:02",
                R.drawable.space,
                "256,9K",
                onTrackSelected
            )
            SongBox(
                "Автостопом по фазе сна",
                "105 оттенков автобуса",
                "3:46",
                R.drawable.opium,
                "256,9K",
                onTrackSelected
            )
            SongBox(
                "Автостопом по фазе сна",
                "Собачий вальс",
                "2:50",
                R.drawable.dogs,
                "256,9K",
                onTrackSelected
            )
            SongBox(
                "Автостопом по фазе сна",
                "Покурил и упал в обморок",
                "3:02",
                R.drawable.dogs,
                "256,9K",
                onTrackSelected
            )
            SongBox(
                "Автостопом по фазе сна",
                "Панацея",
                "2:37",
                R.drawable.opium,
                "256,9K",
                onTrackSelected
            )
            SongBox(
                "Автостопом по фазе сна",
                "Выпить или выпилиться",
                "2:37",
                R.drawable.viv,
                "256,9K",
                onTrackSelected
            )
            SongBox(
                "Автостопом по фазе сна",
                "Спокойной ночи, Максим",
                "2:37",
                R.drawable.viv,
                "256,9K",
                onTrackSelected
            )
            SongBox(
                "Автостопом по фазе сна",
                "Таблетки",
                "2:37",
                R.drawable.opium,
                "256,9K",
                onTrackSelected
            )
            SongBox(
                "Автостопом по фазе сна",
                "Девочка",
                "2:37",
                R.drawable.opium,
                "256,9K",
                onTrackSelected
            )
            SongBox("Автостопом по фазе сна",
                "Я некрасивый",
                "2:37",
                R.drawable.opium,
                "256,9K",
                onTrackSelected
            )
            SongBox("Кишлак",
                "Ты меня не любишь",
                "2:45",
                R.drawable.shik,
                "256,9K",
                onTrackSelected
            )
            SongBox("Кишлак",
                "Я диско шар",
                "2:28",
                R.drawable.shik,
                "256,9K",
                onTrackSelected
            )
            SongBox("Кишлак",
                "Сборник хуйни и картинки",
                "1:49",
                R.drawable.shik,
                "256,9K",
                onTrackSelected
            )
            SongBox("Кишлак",
                "Alpha-pvp",
                "3:01",
                R.drawable.shik,
                "256,9K",
                onTrackSelected
            )
            SongBox("Кишлак",
                "Нонсенс",
                "2:04",
                R.drawable.shik,
                "256,9K",
                onTrackSelected
            )
            SongBox("Кишлак",
                "Я утонул в своей ванной",
                "3:24",
                R.drawable.bath,
                "256,9K",
                onTrackSelected
            )
        }
    }
}
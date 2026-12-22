package com.personal.tiktokdl.ui

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.personal.tiktokdl.data.DownloadedVideo
import com.personal.tiktokdl.domain.DateRange
import com.personal.tiktokdl.domain.contains
import com.personal.tiktokdl.domain.formatSize
import com.personal.tiktokdl.ui.components.EmptyState
import com.personal.tiktokdl.ui.components.FilterChips
import com.personal.tiktokdl.ui.theme.Palette
import java.time.ZonedDateTime

private val RANGES = listOf(DateRange.ALL, DateRange.TODAY, DateRange.WEEK, DateRange.MONTH)
private val RANGE_LABELS = listOf("Todo", "Hoy", "7 días", "30 días")

@Composable
fun LibraryScreen(
    videos: List<DownloadedVideo>,
    highlightedUri: Uri?,
    loadThumbnail: suspend (Uri, Int) -> Bitmap,
    onOpenVideo: (DownloadedVideo) -> Unit,
    onDeleteVideo: (DownloadedVideo) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selected by rememberSaveable { mutableIntStateOf(0) }
    val filtered = remember(videos, selected) {
        val now = ZonedDateTime.now()
        videos.filter { RANGES[selected].contains(it.dateAddedEpochSeconds, now) }
    }
    val totalBytes = remember(videos) { videos.sumOf { it.sizeBytes } }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Biblioteca",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Palette.TextPrimary,
                )
                Text(
                    text = "${videos.size} videos · ${formatSize(totalBytes)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = Palette.TextSecondary,
                )
            }
        }
        item {
            FilterChips(
                options = RANGE_LABELS,
                selectedIndex = selected,
                onSelect = { selected = it },
            )
        }
        if (filtered.isEmpty()) {
            item {
                EmptyState(message = "Nada en este rango")
            }
        } else {
            items(filtered, key = { it.id }) { video ->
                VideoItem(
                    video = video,
                    highlighted = video.uri == highlightedUri,
                    loadThumbnail = loadThumbnail,
                    onOpen = onOpenVideo,
                    onDelete = onDeleteVideo,
                )
            }
        }
    }
}

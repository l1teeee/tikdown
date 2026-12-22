package com.personal.tiktokdl.ui

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.personal.tiktokdl.data.DownloadedVideo
import com.personal.tiktokdl.domain.DateRange
import com.personal.tiktokdl.domain.contains
import com.personal.tiktokdl.domain.formatSize
import com.personal.tiktokdl.ui.components.EmptyState
import com.personal.tiktokdl.ui.components.HeroCard
import com.personal.tiktokdl.ui.components.SectionHeader
import com.personal.tiktokdl.ui.components.UrlCard
import com.personal.tiktokdl.ui.theme.Palette
import java.time.ZonedDateTime

@Composable
fun HomeScreen(
    url: String,
    state: DownloadUiState,
    videos: List<DownloadedVideo>,
    highlightedUri: Uri?,
    loadThumbnail: suspend (Uri, Int) -> Bitmap,
    onUrlChange: (String) -> Unit,
    onPaste: () -> Unit,
    onClear: () -> Unit,
    onDownload: () -> Unit,
    onOpenVideo: (DownloadedVideo) -> Unit,
    onDeleteVideo: (DownloadedVideo) -> Unit,
    modifier: Modifier = Modifier,
) {
    val busy = state.isBusy
    val todayCount = remember(videos) {
        val now = ZonedDateTime.now()
        videos.count { DateRange.TODAY.contains(it.dateAddedEpochSeconds, now) }
    }
    val totalBytes = remember(videos) {
        videos.sumOf { it.sizeBytes }
    }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item {
            Text(
                text = "tikdown",
                style = MaterialTheme.typography.headlineSmall.copy(letterSpacing = (-0.5).sp),
                color = Palette.TextPrimary,
            )
        }
        item {
            HeroCard(
                value = videos.size.toString(),
                caption = "videos · ${formatSize(totalBytes)} · +$todayCount hoy",
            )
        }
        item {
            UrlCard(
                url = url,
                onUrlChange = onUrlChange,
                onPaste = onPaste,
                onClear = onClear,
                onSubmit = onDownload,
                enabled = !busy,
                submitEnabled = !busy && url.isNotBlank(),
            )
        }
        if (state !is DownloadUiState.Idle) {
            item {
                StatusSection(state = state)
            }
        }
        if (videos.isEmpty()) {
            item {
                EmptyState(message = "Pega un link o comparte desde TikTok")
            }
        } else {
            item {
                SectionHeader(
                    title = "Recientes",
                    actionText = null,
                    onAction = null,
                )
            }
            items(videos.take(6), key = { it.id }) { video ->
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

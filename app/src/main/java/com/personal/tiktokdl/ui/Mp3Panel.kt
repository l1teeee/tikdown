package com.personal.tiktokdl.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.personal.tiktokdl.data.LibraryItem
import com.personal.tiktokdl.domain.displayTitle
import com.personal.tiktokdl.domain.formatSize
import com.personal.tiktokdl.domain.mediaSubtitle
import com.personal.tiktokdl.ui.components.BottomPanel
import com.personal.tiktokdl.ui.components.Glyphs
import com.personal.tiktokdl.ui.components.MediaThumb
import com.personal.tiktokdl.ui.theme.Palette
import com.personal.tiktokdl.ui.theme.softClick

@Composable
fun Mp3Panel(
    visible: Boolean,
    videos: List<LibraryItem>,
    thumbnails: ThumbnailSource,
    onPick: (LibraryItem) -> Unit,
    onDismiss: () -> Unit,
) {
    BottomPanel(
        visible = visible,
        onDismiss = onDismiss,
    ) {
        Text(
            text = "Video a MP3",
            style = MaterialTheme.typography.titleLarge,
            color = Palette.Ink,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Elige un video y guardamos solo su audio.",
            style = MaterialTheme.typography.labelMedium,
            color = Palette.InkMuted,
        )
        Spacer(Modifier.height(14.dp))
        if (videos.isEmpty()) {
            Text(
                text = "Aún no tienes videos guardados.",
                style = MaterialTheme.typography.bodyMedium,
                color = Palette.InkMuted,
                modifier = Modifier.padding(vertical = 24.dp),
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(videos, key = { it.uri.toString() }) { item ->
                    Mp3VideoRow(
                        item = item,
                        thumbnails = thumbnails,
                        onClick = { onPick(item) },
                    )
                }
            }
        }
    }
}

@Composable
private fun Mp3VideoRow(
    item: LibraryItem,
    thumbnails: ThumbnailSource,
    onClick: () -> Unit,
) {
    val thumbnail = rememberThumbnail(thumbnails, item.uri, 52.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .softClick(onClick = onClick)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MediaThumb(
            image = thumbnail,
            kind = item.kind,
            tone = item.platform.tone,
            size = 52.dp,
        )
        Spacer(Modifier.width(12.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = displayTitle(item.fileName),
                style = MaterialTheme.typography.titleSmall,
                color = Palette.Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${mediaSubtitle(item.kind, item.width, item.height, item.durationMs)} · ${formatSize(item.sizeBytes)}",
                style = MaterialTheme.typography.labelMedium,
                color = Palette.InkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(12.dp))
        Icon(
            imageVector = Glyphs.Wave,
            contentDescription = null,
            tint = Palette.Ember,
            modifier = Modifier.size(20.dp),
        )
    }
}

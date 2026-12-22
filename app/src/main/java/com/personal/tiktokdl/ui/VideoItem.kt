package com.personal.tiktokdl.ui

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.personal.tiktokdl.data.DownloadedVideo
import com.personal.tiktokdl.domain.displayTitle
import com.personal.tiktokdl.domain.formatSize
import com.personal.tiktokdl.domain.videoSubtitle
import com.personal.tiktokdl.ui.components.VideoRow
import com.personal.tiktokdl.ui.theme.Palette
import java.io.IOException

@Composable
fun VideoItem(
    video: DownloadedVideo,
    highlighted: Boolean,
    loadThumbnail: suspend (Uri, Int) -> Bitmap,
    onOpen: (DownloadedVideo) -> Unit,
    onDelete: (DownloadedVideo) -> Unit,
    modifier: Modifier = Modifier,
) {
    val sizePx = with(LocalDensity.current) { 48.dp.roundToPx() }
    val thumbnail by produceState<ImageBitmap?>(null, video.uri) {
        value = try {
            loadThumbnail(video.uri, sizePx).asImageBitmap()
        } catch (_: IOException) {
            null
        }
    }
    var confirmDelete by remember { mutableStateOf(false) }

    VideoRow(
        title = displayTitle(video.fileName),
        subtitle = videoSubtitle(video.width, video.height, video.durationMs) + " · " + formatSize(video.sizeBytes),
        thumbnail = thumbnail,
        highlighted = highlighted,
        onClick = { onOpen(video) },
        onLongClick = { confirmDelete = true },
        modifier = modifier,
    )

    if (confirmDelete) {
        val close = { confirmDelete = false }
        AlertDialog(
            onDismissRequest = close,
            containerColor = Palette.Surface,
            title = { Text(text = "¿Borrar video?", color = Palette.TextPrimary) },
            text = { Text(text = displayTitle(video.fileName), color = Palette.TextSecondary) },
            confirmButton = {
                TextButton(
                    onClick = {
                        close()
                        onDelete(video)
                    },
                ) {
                    Text(text = "Borrar", color = Palette.Pink)
                }
            },
            dismissButton = {
                TextButton(onClick = close) {
                    Text(text = "Cancelar", color = Palette.TextPrimary)
                }
            },
        )
    }
}

package com.personal.tiktokdl.ui

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.personal.tiktokdl.data.LibraryItem
import com.personal.tiktokdl.domain.MediaKind
import com.personal.tiktokdl.domain.displayTitle
import com.personal.tiktokdl.domain.formatSize
import com.personal.tiktokdl.domain.mediaSubtitle
import com.personal.tiktokdl.ui.components.MediaRow
import com.personal.tiktokdl.ui.theme.Palette
import java.io.IOException

class ItemActions(
    val onOpen: (LibraryItem) -> Unit,
    val onConvert: (LibraryItem) -> Unit,
    val onDelete: (LibraryItem) -> Unit,
)

@Composable
fun MediaItem(
    item: LibraryItem,
    highlighted: Boolean,
    loadThumbnail: suspend (Uri, Int) -> Bitmap,
    actions: ItemActions,
    modifier: Modifier = Modifier,
) {
    val sizePx = with(LocalDensity.current) { 48.dp.roundToPx() }
    val thumbnail by produceState<ImageBitmap?>(null, item.uri) {
        value = try {
            loadThumbnail(item.uri, sizePx).asImageBitmap()
        } catch (_: IOException) {
            null
        }
    }
    var menuOpen by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }

    MediaRow(
        title = displayTitle(item.fileName),
        subtitle = "${item.platform.label} · ${mediaSubtitle(item.kind, item.width, item.height, item.durationMs)} · ${formatSize(item.sizeBytes)}",
        thumbnail = thumbnail,
        highlighted = highlighted,
        onClick = { actions.onOpen(item) },
        onLongClick = { menuOpen = true },
        trailing = {
            Box {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .clickable { menuOpen = true },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = "Opciones",
                        tint = Palette.TextSecondary,
                        modifier = Modifier.size(18.dp),
                    )
                }
                DropdownMenu(
                    expanded = menuOpen,
                    onDismissRequest = { menuOpen = false },
                    containerColor = Palette.SurfaceRaised,
                ) {
                    if (item.kind == MediaKind.VIDEO) {
                        DropdownMenuItem(
                            text = { Text(text = "Convertir a MP3", color = Palette.TextPrimary) },
                            onClick = {
                                menuOpen = false
                                actions.onConvert(item)
                            },
                        )
                    }
                    DropdownMenuItem(
                        text = { Text(text = "Borrar", color = Palette.TextPrimary) },
                        onClick = {
                            menuOpen = false
                            confirmDelete = true
                        },
                    )
                }
            }
        },
        modifier = modifier,
    )

    if (confirmDelete) {
        val close = { confirmDelete = false }
        AlertDialog(
            onDismissRequest = close,
            containerColor = Palette.Surface,
            title = { Text(text = "¿Borrar archivo?", color = Palette.TextPrimary) },
            text = { Text(text = displayTitle(item.fileName), color = Palette.TextSecondary) },
            confirmButton = {
                TextButton(
                    onClick = {
                        close()
                        actions.onDelete(item)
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

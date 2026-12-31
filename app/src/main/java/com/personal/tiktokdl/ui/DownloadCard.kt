package com.personal.tiktokdl.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.personal.tiktokdl.data.LibraryItem
import com.personal.tiktokdl.domain.MediaKind
import com.personal.tiktokdl.domain.displayTitle
import com.personal.tiktokdl.domain.formatSize
import com.personal.tiktokdl.domain.mediaSubtitle
import com.personal.tiktokdl.ui.components.GlowButton
import com.personal.tiktokdl.ui.components.GlyphButton
import com.personal.tiktokdl.ui.components.Glyphs
import com.personal.tiktokdl.ui.components.MediaThumb
import com.personal.tiktokdl.ui.theme.Palette
import com.personal.tiktokdl.ui.theme.Radii
import com.personal.tiktokdl.ui.theme.softClick

class ItemActions(
    val onOpen: (LibraryItem) -> Unit,
    val onConvert: (LibraryItem) -> Unit,
    val onDelete: (LibraryItem) -> Unit,
)

@Composable
fun DownloadCard(
    item: LibraryItem,
    thumbnails: ThumbnailSource,
    actions: ItemActions,
    modifier: Modifier = Modifier,
) {
    val thumbnail = rememberThumbnail(thumbnails, item.uri, 108.dp)
    var menuOpen by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .softClick(
                onClick = { actions.onOpen(item) },
                onLongClick = { menuOpen = true },
            )
            .clip(RoundedCornerShape(Radii.Item))
            .background(Palette.Card)
            .padding(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
        ) {
            MediaThumb(
                image = thumbnail,
                kind = item.kind,
                tone = item.platform.tone,
                size = 108.dp,
                corner = 18.dp,
                showPlay = item.kind == MediaKind.VIDEO,
            )
            Spacer(Modifier.width(14.dp))
            Column(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 108.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(
                        text = displayTitle(item.fileName),
                        style = MaterialTheme.typography.titleMedium,
                        color = Palette.Ink,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(end = 28.dp),
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = mediaSubtitle(item.kind, item.width, item.height, item.durationMs),
                        style = MaterialTheme.typography.labelMedium,
                        color = Palette.InkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${formatSize(item.sizeBytes)} · ${item.platform.label}",
                        style = MaterialTheme.typography.labelMedium,
                        color = Palette.InkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                GlowButton(
                    text = if (item.kind == MediaKind.AUDIO) "Oír" else "Ver",
                    onClick = { actions.onOpen(item) },
                    compact = true,
                )
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 10.dp, y = (-10).dp),
        ) {
            GlyphButton(
                glyph = Glyphs.More,
                contentDescription = "Opciones",
                onClick = { menuOpen = true },
                tint = Palette.Ink,
            )
            DropdownMenu(
                expanded = menuOpen,
                onDismissRequest = { menuOpen = false },
                shape = RoundedCornerShape(20.dp),
                containerColor = Palette.Card,
                shadowElevation = 12.dp,
            ) {
                if (item.kind == MediaKind.VIDEO) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "Convertir a MP3",
                                style = MaterialTheme.typography.labelLarge,
                                color = Palette.Ink,
                            )
                        },
                        onClick = {
                            menuOpen = false
                            actions.onConvert(item)
                        },
                    )
                }
                DropdownMenuItem(
                    text = {
                        Text(
                            text = "Borrar",
                            style = MaterialTheme.typography.labelLarge,
                            color = Palette.Danger,
                        )
                    },
                    onClick = {
                        menuOpen = false
                        actions.onDelete(item)
                    },
                )
            }
        }
    }
}

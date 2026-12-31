package com.personal.tiktokdl.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.personal.tiktokdl.data.LibraryItem
import com.personal.tiktokdl.data.MediaTask
import com.personal.tiktokdl.data.TaskStatus
import com.personal.tiktokdl.domain.DownloadFormat
import com.personal.tiktokdl.domain.Platform
import com.personal.tiktokdl.ui.components.EmptyWell
import com.personal.tiktokdl.ui.components.Glyphs
import com.personal.tiktokdl.ui.components.QuickTile
import com.personal.tiktokdl.ui.components.TileTone
import com.personal.tiktokdl.ui.theme.Palette
import com.personal.tiktokdl.ui.theme.itemMotion
import com.personal.tiktokdl.ui.theme.softClick
import com.personal.tiktokdl.ui.theme.staggeredRise

@Composable
fun HomeScreen(
    url: String,
    message: String?,
    format: DownloadFormat,
    working: Boolean,
    tasks: List<MediaTask>,
    items: List<LibraryItem>?,
    loginPlatforms: Set<Platform>,
    activeSessions: Set<Platform>,
    thumbnails: ThumbnailSource,
    listState: LazyListState,
    onUrlChange: (String) -> Unit,
    onPaste: () -> Unit,
    onClear: () -> Unit,
    onSubmit: () -> Unit,
    onSelectFormat: (DownloadFormat) -> Unit,
    taskActions: TaskActions,
    onOpenItem: (LibraryItem) -> Unit,
    onOpenDownloads: () -> Unit,
    onHowTo: () -> Unit,
    onMp3: () -> Unit,
    onAccounts: () -> Unit,
    onSites: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var entered by rememberSaveable { mutableStateOf(false) }
    val rise = remember { Animatable(if (entered) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (!entered) {
            rise.animateTo(1f, tween(durationMillis = 900, easing = LinearEasing))
            entered = true
        }
    }

    val loadedItems = items.orEmpty()
    val itemsByUri = remember(loadedItems) { loadedItems.associateBy { it.uri } }
    val orderedTasks = remember(tasks) { tasks.asReversed() }
    val savedUris = remember(tasks) {
        tasks.asSequence()
            .mapNotNull { it.status as? TaskStatus.Saved }
            .flatMap { it.uris.asSequence() }
            .toSet()
    }
    val itemSlots = (5 - orderedTasks.size).coerceAtLeast(2)
    val shownItems = remember(loadedItems, savedUris, itemSlots) {
        loadedItems.asSequence()
            .filter { it.uri !in savedUris }
            .take(itemSlots)
            .toList()
    }
    val shownLibraryCount = remember(shownItems, orderedTasks, itemsByUri) {
        shownItems.size + orderedTasks.count { task ->
            val firstUri = (task.status as? TaskStatus.Saved)?.uris?.firstOrNull()
            firstUri != null && firstUri in itemsByUri
        }
    }
    val hasMoreDownloads = loadedItems.size > shownLibraryCount

    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    LazyColumn(
        state = listState,
        modifier = modifier,
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 18.dp,
            bottom = navBottom + 28.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "paste") {
            PasteCard(
                url = url,
                message = message,
                format = format,
                working = working,
                onUrlChange = onUrlChange,
                onPaste = onPaste,
                onClear = onClear,
                onSubmit = onSubmit,
                onSelectFormat = onSelectFormat,
                modifier = itemMotion().staggeredRise({ rise.value }, 0),
            )
        }

        if (items != null) {
            item(key = "recents-header") {
                Row(
                    modifier = itemMotion()
                        .staggeredRise({ rise.value }, 1)
                        .fillMaxWidth()
                        .padding(top = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Descargas recientes",
                        style = MaterialTheme.typography.titleLarge,
                        color = Palette.Ink,
                    )
                    if (hasMoreDownloads) {
                        Text(
                            text = "Ver todas",
                            style = MaterialTheme.typography.labelMedium,
                            color = Palette.InkMuted,
                            modifier = Modifier
                                .softClick(onClick = onOpenDownloads)
                                .padding(vertical = 4.dp),
                        )
                    }
                }
            }

            if (orderedTasks.isEmpty() && shownItems.isEmpty()) {
                item(key = "empty") {
                    EmptyWell(
                        title = "Tu primera descarga cae aquí",
                        hint = "Pega un link o comparte un video desde cualquier app",
                        modifier = itemMotion()
                            .staggeredRise({ rise.value }, 1)
                            .fillMaxWidth(),
                    )
                }
            } else {
                items(orderedTasks, key = { "task-${it.id}" }) { task ->
                    val savedItem = (task.status as? TaskStatus.Saved)
                        ?.uris
                        ?.firstOrNull()
                        ?.let(itemsByUri::get)
                    RecentTaskCard(
                        task = task,
                        item = savedItem,
                        thumbnails = thumbnails,
                        canSignIn = canSignIn(task, loginPlatforms, activeSessions),
                        actions = taskActions,
                        onOpen = onOpenItem,
                        onOpenAll = onOpenDownloads,
                        modifier = itemMotion().staggeredRise({ rise.value }, 1),
                    )
                }

                items(shownItems, key = { it.uri }) { item ->
                    RecentItemCard(
                        item = item,
                        thumbnails = thumbnails,
                        onOpen = onOpenItem,
                        modifier = itemMotion().staggeredRise({ rise.value }, 1),
                    )
                }
            }

            item(key = "actions-header") {
                Text(
                    text = "Acciones rápidas",
                    style = MaterialTheme.typography.titleLarge,
                    color = Palette.Ink,
                    modifier = itemMotion()
                        .staggeredRise({ rise.value }, 2)
                        .padding(top = 14.dp),
                )
            }

            item(key = "actions-row-1") {
                Row(
                    modifier = itemMotion()
                        .staggeredRise({ rise.value }, 2)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    QuickTile(
                        title = "Cómo descargar",
                        glyph = Glyphs.Help,
                        tone = TileTone.LEAF,
                        onClick = onHowTo,
                        modifier = Modifier.weight(1f),
                    )
                    QuickTile(
                        title = "Video a MP3",
                        glyph = Glyphs.Wave,
                        tone = TileTone.SUN,
                        onClick = onMp3,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            item(key = "actions-row-2") {
                Row(
                    modifier = itemMotion()
                        .staggeredRise({ rise.value }, 2)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    QuickTile(
                        title = "Cuentas",
                        glyph = Glyphs.User,
                        tone = TileTone.VIOLET,
                        onClick = onAccounts,
                        modifier = Modifier.weight(1f),
                    )
                    QuickTile(
                        title = "Sitios",
                        glyph = Glyphs.Globe,
                        tone = TileTone.ROSE,
                        onClick = onSites,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

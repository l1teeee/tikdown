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
import com.personal.tiktokdl.data.LibraryItem
import com.personal.tiktokdl.data.MediaTask
import com.personal.tiktokdl.domain.DateRange
import com.personal.tiktokdl.domain.DownloadFormat
import com.personal.tiktokdl.domain.Platform
import com.personal.tiktokdl.domain.contains
import com.personal.tiktokdl.domain.formatSize
import com.personal.tiktokdl.ui.components.EmptyState
import com.personal.tiktokdl.ui.components.FilterChips
import com.personal.tiktokdl.ui.components.HeroCard
import com.personal.tiktokdl.ui.components.SectionHeader
import com.personal.tiktokdl.ui.components.StatusLine
import com.personal.tiktokdl.ui.components.StatusTone
import com.personal.tiktokdl.ui.components.UrlCard
import com.personal.tiktokdl.ui.theme.Palette
import java.time.ZonedDateTime

@Composable
fun HomeScreen(
    url: String,
    message: String?,
    format: DownloadFormat,
    tasks: List<MediaTask>,
    items: List<LibraryItem>,
    loginPlatforms: Set<Platform>,
    activeSessions: Set<Platform>,
    highlightedUris: Set<Uri>,
    loadThumbnail: suspend (Uri, Int) -> Bitmap,
    onUrlChange: (String) -> Unit,
    onPaste: () -> Unit,
    onClear: () -> Unit,
    onSubmit: () -> Unit,
    onSelectFormat: (DownloadFormat) -> Unit,
    taskActions: TaskActions,
    itemActions: ItemActions,
    modifier: Modifier = Modifier,
) {
    val todayCount = remember(items) {
        val now = ZonedDateTime.now()
        items.count { DateRange.TODAY.contains(it.dateAddedEpochSeconds, now) }
    }
    val totalBytes = remember(items) {
        items.sumOf { it.sizeBytes }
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
                value = items.size.toString(),
                caption = "archivos · ${formatSize(totalBytes)} · +$todayCount hoy",
            )
        }
        item {
            UrlCard(
                url = url,
                onUrlChange = onUrlChange,
                onPaste = onPaste,
                onClear = onClear,
                onSubmit = onSubmit,
                enabled = true,
                submitEnabled = url.isNotBlank(),
            )
        }
        item {
            FilterChips(
                options = listOf("Máxima calidad", "720p", "Solo audio"),
                selectedIndex = format.ordinal,
                onSelect = { onSelectFormat(DownloadFormat.entries[it]) },
            )
        }
        if (message != null) {
            item {
                StatusLine(
                    text = message,
                    progress = null,
                    tone = StatusTone.Error,
                )
            }
        }
        items(tasks.asReversed(), key = { "task-${it.id}" }) { task ->
            TaskCard(
                task = task,
                canSignIn = canSignIn(task, loginPlatforms, activeSessions),
                actions = taskActions,
            )
        }
        if (items.isEmpty()) {
            item {
                EmptyState(message = "Pega un link o comparte desde cualquier app")
            }
        } else {
            item {
                SectionHeader(
                    title = "Recientes",
                    actionText = null,
                    onAction = null,
                )
            }
            items(items.take(6), key = { it.uri.toString() }) { item ->
                MediaItem(
                    item = item,
                    highlighted = item.uri in highlightedUris,
                    loadThumbnail = loadThumbnail,
                    actions = itemActions,
                )
            }
        }
    }
}

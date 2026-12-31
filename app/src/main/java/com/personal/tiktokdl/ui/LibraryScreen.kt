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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.personal.tiktokdl.data.LibraryItem
import com.personal.tiktokdl.domain.DateRange
import com.personal.tiktokdl.domain.MediaKind
import com.personal.tiktokdl.domain.Platform
import com.personal.tiktokdl.domain.contains
import com.personal.tiktokdl.domain.formatSize
import com.personal.tiktokdl.ui.components.EmptyState
import com.personal.tiktokdl.ui.components.FilterChips
import com.personal.tiktokdl.ui.theme.Palette
import java.time.ZonedDateTime

private val RANGES = listOf(DateRange.ALL, DateRange.TODAY, DateRange.WEEK, DateRange.MONTH)
private val RANGE_LABELS = listOf("Todo", "Hoy", "7 días", "30 días")

private fun kindLabel(kind: MediaKind): String = when (kind) {
    MediaKind.VIDEO -> "Videos"
    MediaKind.AUDIO -> "Audio"
    MediaKind.IMAGE -> "Fotos"
}

@Composable
fun LibraryScreen(
    items: List<LibraryItem>,
    highlightedUris: Set<Uri>,
    loadThumbnail: suspend (Uri, Int) -> Bitmap,
    itemActions: ItemActions,
    modifier: Modifier = Modifier,
) {
    var selectedRange by rememberSaveable { mutableIntStateOf(0) }
    var selectedPlatform by rememberSaveable { mutableStateOf<Platform?>(null) }
    var selectedKind by rememberSaveable { mutableStateOf<MediaKind?>(null) }

    val availablePlatforms = remember(items) {
        val present = items.mapTo(mutableSetOf()) { it.platform }
        Platform.entries.filter { it in present }
    }
    val availableKinds = remember(items) {
        val present = items.mapTo(mutableSetOf()) { it.kind }
        MediaKind.entries.filter { it in present }
    }

    val activePlatform = selectedPlatform?.takeIf { it in availablePlatforms }
    val activeKind = selectedKind?.takeIf { it in availableKinds }

    val filtered = remember(items, selectedRange, activePlatform, activeKind) {
        val now = ZonedDateTime.now()
        items.filter { item ->
            RANGES[selectedRange].contains(item.dateAddedEpochSeconds, now) &&
                (activePlatform == null || item.platform == activePlatform) &&
                (activeKind == null || item.kind == activeKind)
        }
    }
    val filteredBytes = remember(filtered) { filtered.sumOf { it.sizeBytes } }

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
                    text = "${filtered.size} archivos · ${formatSize(filteredBytes)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = Palette.TextSecondary,
                )
            }
        }
        if (availablePlatforms.size > 1) {
            item {
                FilterChips(
                    options = listOf("Todos") + availablePlatforms.map { it.label },
                    selectedIndex = if (activePlatform == null) 0 else availablePlatforms.indexOf(activePlatform) + 1,
                    onSelect = { index ->
                        selectedPlatform = if (index == 0) null else availablePlatforms[index - 1]
                    },
                )
            }
        }
        if (availableKinds.size > 1) {
            item {
                FilterChips(
                    options = listOf("Todo") + availableKinds.map(::kindLabel),
                    selectedIndex = if (activeKind == null) 0 else availableKinds.indexOf(activeKind) + 1,
                    onSelect = { index ->
                        selectedKind = if (index == 0) null else availableKinds[index - 1]
                    },
                )
            }
        }
        item {
            FilterChips(
                options = RANGE_LABELS,
                selectedIndex = selectedRange,
                onSelect = { selectedRange = it },
            )
        }
        if (items.isEmpty()) {
            item {
                EmptyState(message = "Aún no hay descargas")
            }
        } else if (filtered.isEmpty()) {
            item {
                EmptyState(message = "Nada con estos filtros")
            }
        } else {
            items(filtered, key = { it.uri.toString() }) { item ->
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

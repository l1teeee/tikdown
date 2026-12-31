package com.personal.tiktokdl.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import com.personal.tiktokdl.domain.DateRange
import com.personal.tiktokdl.domain.MediaKind
import com.personal.tiktokdl.domain.Platform
import com.personal.tiktokdl.domain.contains
import com.personal.tiktokdl.domain.formatSize
import com.personal.tiktokdl.ui.components.EmptyWell
import com.personal.tiktokdl.ui.components.FilterPill
import com.personal.tiktokdl.ui.theme.Palette
import com.personal.tiktokdl.ui.theme.itemMotion
import java.time.ZonedDateTime

private val RANGES = listOf(DateRange.ALL, DateRange.TODAY, DateRange.WEEK, DateRange.MONTH)
private val RANGE_LABELS = listOf("Cualquier fecha", "Hoy", "7 días", "30 días")

private fun kindLabel(kind: MediaKind): String = when (kind) {
    MediaKind.VIDEO -> "Videos"
    MediaKind.AUDIO -> "Audio"
    MediaKind.IMAGE -> "Fotos"
}

@Composable
fun DownloadsScreen(
    library: LibraryUiState?,
    thumbnails: ThumbnailSource,
    actions: ItemActions,
    modifier: Modifier = Modifier,
) {
    val items = library?.items.orEmpty()
    val storage = library?.storage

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
    val filterActive = activePlatform != null || activeKind != null || selectedRange != 0

    val filtered = remember(items, selectedRange, activePlatform, activeKind) {
        val now = ZonedDateTime.now()
        items.filter { item ->
            RANGES[selectedRange].contains(item.dateAddedEpochSeconds, now) &&
                (activePlatform == null || item.platform == activePlatform) &&
                (activeKind == null || item.kind == activeKind)
        }
    }
    val allBytes = remember(items) { items.sumOf { it.sizeBytes } }
    val filteredBytes = remember(filtered) { filtered.sumOf { it.sizeBytes } }
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 18.dp,
            bottom = bottomInset + 28.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (library != null) {
            if (storage != null) {
                item(key = "storage") {
                    StorageCard(
                        space = storage,
                        appBytes = allBytes,
                        fileCount = items.size,
                        modifier = itemMotion(),
                    )
                }
            }
            if (items.isNotEmpty()) {
                item(key = "filters") {
                    Row(
                        modifier = itemMotion()
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (availablePlatforms.size > 1) {
                            FilterPill(
                                title = "Sitio",
                                options = listOf("Todos los sitios") + availablePlatforms.map { it.label },
                                selectedIndex = if (activePlatform == null) 0 else availablePlatforms.indexOf(activePlatform) + 1,
                                onSelect = { index ->
                                    selectedPlatform = if (index == 0) null else availablePlatforms[index - 1]
                                },
                            )
                        }
                        if (availableKinds.size > 1) {
                            FilterPill(
                                title = "Tipo",
                                options = listOf("Todo") + availableKinds.map(::kindLabel),
                                selectedIndex = if (activeKind == null) 0 else availableKinds.indexOf(activeKind) + 1,
                                onSelect = { index ->
                                    selectedKind = if (index == 0) null else availableKinds[index - 1]
                                },
                            )
                        }
                        FilterPill(
                            title = "Fecha",
                            options = RANGE_LABELS,
                            selectedIndex = selectedRange,
                            onSelect = { selectedRange = it },
                        )
                    }
                }
                if (filterActive) {
                    item(key = "summary") {
                        Text(
                            text = "${filesLabel(filtered.size)} · ${formatSize(filteredBytes)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Palette.InkMuted,
                            modifier = itemMotion(),
                        )
                    }
                }
            }
            if (items.isEmpty()) {
                item(key = "empty") {
                    EmptyWell(
                        title = "Aún no hay descargas",
                        hint = "Lo que bajes se guarda aquí y en tu galería",
                        modifier = itemMotion(),
                    )
                }
            } else if (filtered.isEmpty()) {
                item(key = "no-match") {
                    EmptyWell(
                        title = "Nada con estos filtros",
                        hint = "Prueba con otro sitio, tipo o fecha",
                        modifier = itemMotion(),
                    )
                }
            } else {
                items(filtered, key = { it.uri.toString() }) { item ->
                    DownloadCard(
                        item = item,
                        thumbnails = thumbnails,
                        actions = actions,
                        modifier = itemMotion(),
                    )
                }
            }
        }
    }
}

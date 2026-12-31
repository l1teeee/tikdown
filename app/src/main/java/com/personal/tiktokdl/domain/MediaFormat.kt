package com.personal.tiktokdl.domain

import java.util.Locale

fun formatSize(bytes: Long): String = when {
    bytes < 1024L * 1024 -> String.format(Locale.ROOT, "%.0f KB", bytes / 1024.0)
    bytes < 1024L * 1024 * 1024 -> String.format(Locale.ROOT, "%.1f MB", bytes / (1024.0 * 1024))
    else -> String.format(Locale.ROOT, "%.1f GB", bytes / (1024.0 * 1024 * 1024))
}

fun formatDuration(ms: Long): String {
    val seconds = ms / 1000
    return if (seconds < 3600) {
        String.format(Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60)
    } else {
        String.format(Locale.ROOT, "%d:%02d:%02d", seconds / 3600, seconds / 60 % 60, seconds % 60)
    }
}

fun qualityLabel(width: Int, height: Int): String {
    val shortSide = minOf(width, height)
    return if (shortSide >= 2160) "4K" else "${shortSide}p"
}

fun displayTitle(fileName: String): String {
    val title = fileName.substringBeforeLast('.', fileName)
        .replace(Regex("\\s*\\[[^\\]]+]$"), "")
        .trim()
    return title.ifBlank { fileName }
}

fun mediaSubtitle(kind: MediaKind, width: Int?, height: Int?, durationMs: Long?): String = when (kind) {
    MediaKind.VIDEO -> {
        val parts = listOfNotNull(
            if (width != null && height != null) qualityLabel(width, height) else null,
            durationMs?.let(::formatDuration),
        )
        parts.joinToString(" · ").ifEmpty { "Procesando…" }
    }
    MediaKind.AUDIO -> listOfNotNull("Audio", durationMs?.let(::formatDuration)).joinToString(" · ")
    MediaKind.IMAGE -> "Foto"
}

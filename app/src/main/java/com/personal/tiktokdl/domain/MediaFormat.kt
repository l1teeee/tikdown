package com.personal.tiktokdl.domain

import java.util.Locale

// Android shows sizes in units of 1000.
fun formatSize(bytes: Long): String = when {
    bytes < 1_000_000L -> String.format(Locale.ROOT, "%.0f KB", bytes / 1_000.0)
    bytes < 1_000_000_000L -> formatLargeSize(bytes / 1_000_000.0, "MB")
    else -> formatLargeSize(bytes / 1_000_000_000.0, "GB")
}

private fun formatLargeSize(value: Double, unit: String): String {
    val formatted = String.format(Locale.ROOT, if (value >= 100) "%.0f" else "%.1f", value)
    return "${formatted.removeSuffix(".0")} $unit"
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

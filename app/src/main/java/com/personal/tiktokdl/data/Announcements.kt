package com.personal.tiktokdl.data

import java.io.File
import java.io.IOException

internal const val ANNOUNCE_ITEM = "before_dl:%(playlist_autonumber|1)s|%(n_entries|1)s|%(requested_formats.1.format_id&2|1)s|%(filename)s"

internal class AnnouncedItem(val position: Int, val count: Int, val streams: Int, val file: File)

internal class Announcements(private val log: File) {
    private var lastLength = 0L

    fun next(): AnnouncedItem? {
        val length = log.length()
        if (length == lastLength) return null
        lastLength = length
        // This runs on the engine's reader thread, where an exception would kill the app.
        return try {
            val fields = log.readLines(Charsets.UTF_8).lastOrNull { it.isNotBlank() }?.split('|', limit = 4)
                ?: return null
            if (fields.size < 4) return null
            AnnouncedItem(fields[0].toIntOrNull() ?: 1, fields[1].toIntOrNull() ?: 1, fields[2].toIntOrNull() ?: 1, File(fields[3]))
        } catch (_: IOException) {
            null
        }
    }
}

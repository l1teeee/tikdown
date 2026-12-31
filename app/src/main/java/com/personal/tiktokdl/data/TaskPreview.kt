package com.personal.tiktokdl.data

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import com.personal.tiktokdl.domain.displayTitle
import java.io.File
import java.io.IOException
import kotlin.math.max
import kotlin.math.min

class TaskPreview(val title: String, val thumbnail: Bitmap?)

private val COVER_EXTENSIONS = setOf("jpg", "jpeg", "png", "webp", "heic", "avif", "image")

/** yt-dlp writes both files right before an item starts downloading; TikTok covers end in `.image`. */
internal fun AnnouncedItem.toPreview(): TaskPreview = TaskPreview(displayTitle(file.name), loadCover(file))

private fun loadCover(file: File): Bitmap? {
    val cover = file.parentFile?.listFiles()?.firstOrNull {
        it.isFile && it.nameWithoutExtension == file.nameWithoutExtension && it.extension.lowercase() in COVER_EXTENSIONS
    } ?: return null
    return try {
        ImageDecoder.decodeBitmap(ImageDecoder.createSource(cover)) { decoder, info, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            decoder.setTargetSampleSize(max(1, min(info.size.width, info.size.height) / 320))
        }
    } catch (_: IOException) {
        // A cover is decoration; the download goes on.
        null
    }
}

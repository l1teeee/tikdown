package com.personal.tiktokdl.data

import android.content.ContentUris
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.provider.MediaStore
import android.util.Size
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class VideoLibrary(context: Context) {
    private val contentResolver = context.applicationContext.contentResolver
    private val collection = MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)

    suspend fun loadVideos(): List<DownloadedVideo> = withContext(Dispatchers.IO) {
        val projection = arrayOf(
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.DISPLAY_NAME,
            MediaStore.Video.Media.MIME_TYPE,
            MediaStore.Video.Media.SIZE,
            MediaStore.Video.Media.DURATION,
            MediaStore.Video.Media.WIDTH,
            MediaStore.Video.Media.HEIGHT,
            MediaStore.Video.Media.DATE_ADDED,
        )
        val cursor = contentResolver.query(
            collection,
            projection,
            "${MediaStore.Video.Media.RELATIVE_PATH} LIKE ?",
            arrayOf("Movies/tikdown/%"),
            "${MediaStore.Video.Media.DATE_ADDED} DESC",
        ) ?: throw IllegalStateException("No se pudo leer la galería")

        cursor.use {
            val idColumn = it.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
            val nameColumn = it.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)
            val mimeColumn = it.getColumnIndexOrThrow(MediaStore.Video.Media.MIME_TYPE)
            val sizeColumn = it.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE)
            val durationColumn = it.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION)
            val widthColumn = it.getColumnIndexOrThrow(MediaStore.Video.Media.WIDTH)
            val heightColumn = it.getColumnIndexOrThrow(MediaStore.Video.Media.HEIGHT)
            val dateColumn = it.getColumnIndexOrThrow(MediaStore.Video.Media.DATE_ADDED)
            buildList {
                while (it.moveToNext()) {
                    val id = it.getLong(idColumn)
                    add(
                        DownloadedVideo(
                            id = id,
                            uri = ContentUris.withAppendedId(collection, id),
                            fileName = it.getString(nameColumn),
                            mimeType = it.getString(mimeColumn),
                            sizeBytes = it.getLong(sizeColumn),
                            durationMs = if (it.isNull(durationColumn)) null else it.getLong(durationColumn),
                            width = if (it.isNull(widthColumn)) null else it.getInt(widthColumn).takeUnless { value -> value == 0 },
                            height = if (it.isNull(heightColumn)) null else it.getInt(heightColumn).takeUnless { value -> value == 0 },
                            dateAddedEpochSeconds = it.getLong(dateColumn),
                        ),
                    )
                }
            }
        }
    }

    suspend fun delete(video: DownloadedVideo) = withContext(Dispatchers.IO) {
        if (contentResolver.delete(video.uri, null, null) == 0) {
            throw IllegalStateException("No se pudo borrar el video")
        }
    }

    suspend fun loadThumbnail(uri: Uri, sizePx: Int): Bitmap = withContext(Dispatchers.IO) {
        contentResolver.loadThumbnail(uri, Size(sizePx, sizePx), null)
    }
}

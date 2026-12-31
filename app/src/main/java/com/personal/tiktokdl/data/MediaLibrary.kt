package com.personal.tiktokdl.data

import android.app.usage.StorageStatsManager
import android.content.ContentUris
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.storage.StorageManager
import android.provider.MediaStore
import android.util.LruCache
import android.util.Size
import com.personal.tiktokdl.domain.MediaKind
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MediaLibrary(context: Context) {
    private val contentResolver = context.applicationContext.contentResolver
    private val storageStats = context.applicationContext.getSystemService(StorageStatsManager::class.java)
    // Without this cache, every scroll and tab change decodes and fades covers again.
    private val thumbnails = object : LruCache<String, Bitmap>(24 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.allocationByteCount
    }

    suspend fun storage(): StorageSpace = withContext(Dispatchers.IO) {
        StorageSpace(storageStats.getTotalBytes(StorageManager.UUID_DEFAULT), storageStats.getFreeBytes(StorageManager.UUID_DEFAULT))
    }

    suspend fun load(): List<LibraryItem> = withContext(Dispatchers.IO) {
        MediaKind.entries.flatMap { kind -> loadCollection(kind) }
            .sortedByDescending { it.dateAddedEpochSeconds }
    }

    private fun loadCollection(kind: MediaKind): List<LibraryItem> {
        val collection = collectionFor(kind)
        val projection = arrayOf(
            MediaStore.MediaColumns._ID,
            MediaStore.MediaColumns.DISPLAY_NAME,
            MediaStore.MediaColumns.MIME_TYPE,
            MediaStore.MediaColumns.SIZE,
            MediaStore.MediaColumns.DURATION,
            MediaStore.MediaColumns.WIDTH,
            MediaStore.MediaColumns.HEIGHT,
            MediaStore.MediaColumns.DATE_ADDED,
            MediaStore.MediaColumns.RELATIVE_PATH,
        )
        val cursor = contentResolver.query(
            collection,
            projection,
            "${MediaStore.MediaColumns.RELATIVE_PATH} LIKE ?",
            arrayOf(rootFolder(kind) + "%"),
            "${MediaStore.MediaColumns.DATE_ADDED} DESC",
        ) ?: throw IllegalStateException("No se pudo leer la galería")

        return cursor.use {
            val idColumn = it.getColumnIndexOrThrow(MediaStore.MediaColumns._ID)
            val nameColumn = it.getColumnIndexOrThrow(MediaStore.MediaColumns.DISPLAY_NAME)
            val mimeColumn = it.getColumnIndexOrThrow(MediaStore.MediaColumns.MIME_TYPE)
            val sizeColumn = it.getColumnIndexOrThrow(MediaStore.MediaColumns.SIZE)
            val durationColumn = it.getColumnIndexOrThrow(MediaStore.MediaColumns.DURATION)
            val widthColumn = it.getColumnIndexOrThrow(MediaStore.MediaColumns.WIDTH)
            val heightColumn = it.getColumnIndexOrThrow(MediaStore.MediaColumns.HEIGHT)
            val dateColumn = it.getColumnIndexOrThrow(MediaStore.MediaColumns.DATE_ADDED)
            val pathColumn = it.getColumnIndexOrThrow(MediaStore.MediaColumns.RELATIVE_PATH)
            buildList {
                while (it.moveToNext()) {
                    val id = it.getLong(idColumn)
                    add(
                        LibraryItem(
                            id = id,
                            uri = ContentUris.withAppendedId(collection, id),
                            fileName = it.getString(nameColumn),
                            mimeType = it.getString(mimeColumn),
                            kind = kind,
                            platform = platformFromFolder(kind, it.getString(pathColumn).orEmpty()),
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

    suspend fun delete(item: LibraryItem) = withContext(Dispatchers.IO) {
        if (contentResolver.delete(item.uri, null, null) == 0) {
            throw IllegalStateException("No se pudo borrar el archivo")
        }
    }

    fun cachedThumbnail(uri: Uri, sizePx: Int): Bitmap? = thumbnails.get("$uri@$sizePx")

    suspend fun loadThumbnail(uri: Uri, sizePx: Int): Bitmap = withContext(Dispatchers.IO) {
        cachedThumbnail(uri, sizePx) ?: contentResolver.loadThumbnail(uri, Size(sizePx, sizePx), null).also {
            thumbnails.put("$uri@$sizePx", it)
        }
    }
}

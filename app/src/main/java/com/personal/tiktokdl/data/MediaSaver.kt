package com.personal.tiktokdl.data

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import android.webkit.MimeTypeMap
import com.personal.tiktokdl.domain.MediaKind
import com.personal.tiktokdl.domain.Platform
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MediaSaver(context: Context) {
    private val contentResolver = context.applicationContext.contentResolver

    suspend fun save(source: File, platform: Platform): Uri = withContext(Dispatchers.IO) {
        val mimeType = MimeTypeMap.getSingleton().getMimeTypeFromExtension(source.extension.lowercase())
            ?: throw IllegalArgumentException("Tipo de archivo no soportado: ${source.extension}")
        val kind = when {
            mimeType.startsWith("video/") -> MediaKind.VIDEO
            mimeType.startsWith("audio/") -> MediaKind.AUDIO
            mimeType.startsWith("image/") -> MediaKind.IMAGE
            else -> throw IllegalArgumentException("Tipo de archivo no soportado: ${source.extension}")
        }
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, source.name)
            put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
            put(MediaStore.MediaColumns.RELATIVE_PATH, folderFor(kind, platform))
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
        val uri = contentResolver.insert(collectionFor(kind), values)
            ?: throw IllegalStateException("No se pudo crear el archivo en la galería")

        try {
            val output = contentResolver.openOutputStream(uri)
                ?: throw IllegalStateException("No se pudo abrir el archivo en la galería")
            output.use { outStream ->
                source.inputStream().use { inStream -> inStream.copyTo(outStream) }
            }
            val completed = ContentValues().apply { put(MediaStore.MediaColumns.IS_PENDING, 0) }
            contentResolver.update(uri, completed, null, null)
        } catch (e: Throwable) {
            contentResolver.delete(uri, null, null)
            throw e
        }
        uri
    }
}

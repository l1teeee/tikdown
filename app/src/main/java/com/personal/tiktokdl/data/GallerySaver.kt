package com.personal.tiktokdl.data

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import android.webkit.MimeTypeMap
import java.io.File

class GallerySaver(context: Context) {
    private val contentResolver = context.applicationContext.contentResolver

    fun saveVideo(source: File): Uri {
        val mimeType = MimeTypeMap.getSingleton().getMimeTypeFromExtension(source.extension)
            ?: throw IllegalArgumentException("Tipo de archivo no soportado: ${source.extension}")

        val values = ContentValues().apply {
            put(MediaStore.Video.Media.DISPLAY_NAME, source.name)
            put(MediaStore.Video.Media.MIME_TYPE, mimeType)
            put(MediaStore.Video.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/tikdown")
            put(MediaStore.Video.Media.IS_PENDING, 1)
        }

        val collection = MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        val uri = contentResolver.insert(collection, values)
            ?: throw IllegalStateException("No se pudo crear el archivo en la galería")

        try {
            val output = contentResolver.openOutputStream(uri)
                ?: throw IllegalStateException("No se pudo abrir el archivo en la galería")
            output.use { outStream ->
                source.inputStream().use { inStream ->
                    inStream.copyTo(outStream)
                }
            }

            val completed = ContentValues().apply {
                put(MediaStore.Video.Media.IS_PENDING, 0)
            }
            contentResolver.update(uri, completed, null, null)
        } catch (e: Throwable) {
            contentResolver.delete(uri, null, null)
            throw e
        }

        return uri
    }
}

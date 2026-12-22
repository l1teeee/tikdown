package com.personal.tiktokdl.data

import android.net.Uri

data class DownloadedVideo(
    val id: Long,
    val uri: Uri,
    val fileName: String,
    val mimeType: String,
    val sizeBytes: Long,
    val durationMs: Long?,
    val width: Int?,
    val height: Int?,
    val dateAddedEpochSeconds: Long,
)

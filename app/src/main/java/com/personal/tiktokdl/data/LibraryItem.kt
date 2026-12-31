package com.personal.tiktokdl.data

import android.net.Uri
import com.personal.tiktokdl.domain.MediaKind
import com.personal.tiktokdl.domain.Platform

data class LibraryItem(
    val id: Long,
    val uri: Uri,
    val fileName: String,
    val mimeType: String,
    val kind: MediaKind,
    val platform: Platform,
    val sizeBytes: Long,
    val durationMs: Long?,
    val width: Int?,
    val height: Int?,
    val dateAddedEpochSeconds: Long,
)

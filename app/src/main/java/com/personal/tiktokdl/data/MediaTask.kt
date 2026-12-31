package com.personal.tiktokdl.data

import android.net.Uri
import com.personal.tiktokdl.domain.DownloadFormat
import com.personal.tiktokdl.domain.FailureReason
import com.personal.tiktokdl.domain.Platform

sealed interface TaskSource {
    data class Link(val url: String, val format: DownloadFormat) : TaskSource
    data class Conversion(val item: LibraryItem) : TaskSource
}

sealed interface TaskStatus {
    data object Queued : TaskStatus
    /** [percent] is null until the engine reports progress, and always for a conversion. */
    data class Running(val percent: Float?) : TaskStatus
    data object Saving : TaskStatus
    data class Saved(val uris: List<Uri>, val fileNames: List<String>, val failedCount: Int) : TaskStatus
    data class Failed(val reason: FailureReason, val detail: String) : TaskStatus
}

data class MediaTask(
    val id: Long,
    val source: TaskSource,
    val platform: Platform,
    val status: TaskStatus,
    val preview: TaskPreview? = null,
)

val MediaTask.isActive: Boolean
    get() = status is TaskStatus.Queued || status is TaskStatus.Running || status is TaskStatus.Saving

package com.personal.tiktokdl.ui

import com.personal.tiktokdl.data.MediaTask
import com.personal.tiktokdl.data.TaskSource
import com.personal.tiktokdl.data.TaskStatus
import com.personal.tiktokdl.domain.FailureReason
import com.personal.tiktokdl.domain.Platform
import com.personal.tiktokdl.domain.displayTitle
import com.personal.tiktokdl.domain.hostOf

fun taskTitle(task: MediaTask): String = when (val source = task.source) {
    is TaskSource.Link -> if (task.platform == Platform.OTHER) {
        hostOf(source.url) ?: "Link"
    } else {
        task.platform.label
    }
    is TaskSource.Conversion -> "MP3 · ${displayTitle(source.item.fileName)}"
}

fun taskCardTitle(task: MediaTask): String {
    val previewTitle = task.preview?.title?.takeIf { it.isNotBlank() }
    if (previewTitle != null) return previewTitle
    val savedName = (task.status as? TaskStatus.Saved)?.fileNames?.firstOrNull()
    if (savedName != null) return displayTitle(savedName)
    if (task.source is TaskSource.Conversion) return displayTitle(task.source.item.fileName)
    return taskTitle(task)
}

fun taskStatusText(task: MediaTask): String = when (val status = task.status) {
    TaskStatus.Queued -> "En cola"
    is TaskStatus.Running -> when {
        task.source is TaskSource.Conversion -> "Convirtiendo…"
        status.percent == null -> "Preparando…"
        else -> "${status.percent.toInt()}% completado"
    }
    TaskStatus.Saving -> "Guardando en la galería…"
    is TaskStatus.Saved -> {
        val base = if (status.fileNames.size == 1) {
            "Guardado"
        } else {
            "${status.fileNames.size} archivos guardados"
        }
        val failedSuffix = when {
            status.failedCount == 1 -> " · 1 no se pudo bajar"
            status.failedCount > 1 -> " · ${status.failedCount} no se pudieron bajar"
            else -> ""
        }
        base + failedSuffix
    }
    is TaskStatus.Failed -> failureText(taskTitle(task), status)
}

fun failureText(site: String, failed: TaskStatus.Failed): String = when (failed.reason) {
    FailureReason.LOGIN_REQUIRED -> "$site no muestra este contenido sin iniciar sesión. Puede ser privado o ya no existir."
    FailureReason.UNSUPPORTED_LINK -> "Ese link no lleva a un video, audio o foto que se pueda bajar. Puede ser privado o estar borrado."
    FailureReason.NO_MEDIA -> "Ese link no tiene video, audio ni fotos que se puedan bajar. Los directos tampoco se pueden."
    FailureReason.UNAVAILABLE -> "El contenido ya no existe, es privado o no está disponible."
    FailureReason.RATE_LIMITED -> "$site limitó las descargas por un momento. Espera unos minutos y reintenta."
    FailureReason.BLOCKED_BY_SITE -> "$site bloquea la descarga desde la app o desde tu país."
    FailureReason.DRM -> "$site protege su contenido con DRM y no se puede bajar."
    FailureReason.NO_AUDIO -> "Ese video no tiene audio."
    FailureReason.NO_SPACE -> "No queda espacio en el teléfono."
    FailureReason.NETWORK -> "No hay conexión o se cortó. Revisa tu internet y reintenta."
    FailureReason.UNKNOWN -> failed.detail.removePrefix("ERROR: ")
}

fun canSignIn(task: MediaTask, loginPlatforms: Set<Platform>, activeSessions: Set<Platform>): Boolean {
    val reason = (task.status as? TaskStatus.Failed)?.reason ?: return false
    if (!reason.sessionMayHelp || task.platform !in loginPlatforms) return false
    // The app already tried with the session; signing in again only helps when the site rejected it.
    return reason == FailureReason.LOGIN_REQUIRED || task.platform !in activeSessions
}

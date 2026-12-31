package com.personal.tiktokdl.data

import com.personal.tiktokdl.domain.FailureReason

class DownloadException(val reason: FailureReason, detail: String) : Exception(detail)

internal fun classifyEngineErrors(errors: List<String>): FailureReason {
    if (errors.isEmpty()) return FailureReason.NO_MEDIA
    val text = errors.joinToString("\n").lowercase()
    // Order matters: specific failures must take precedence over broader fragments.
    val reasons = listOf(
        FailureReason.NO_SPACE to listOf("no space left on device"),
        FailureReason.DRM to listOf("[drm]", "drm protect"),
        // YouTube asks to sign in when it distrusts the network; waiting or changing networks fixes it.
        FailureReason.RATE_LIMITED to listOf("not a bot"),
        FailureReason.LOGIN_REQUIRED to listOf("--cookies", "log in", "login required", "sign in", "registered users"),
        FailureReason.UNSUPPORTED_LINK to listOf("unsupported url"),
        FailureReason.NO_MEDIA to listOf("no video could be found", "there is no video", "no media found", "no video formats found", "requested format is not available"),
        FailureReason.NO_AUDIO to listOf("unable to obtain file audio codec"),
        FailureReason.RATE_LIMITED to listOf("http error 429", "too many requests"),
        FailureReason.BLOCKED_BY_SITE to listOf("impersonat", "http error 403", "ip address is blocked", "geo restriction", "in your country", "from your location"),
        FailureReason.UNAVAILABLE to listOf("http error 404", "http error 410", "unavailable", "not available", "removed", "does not exist", "private"),
        FailureReason.NETWORK to listOf("transporterror", "incompleteread", "sslerror", "timed out", "failed to resolve", "no address associated with hostname", "network is unreachable", "connection reset"),
    )
    return reasons.firstOrNull { (_, fragments) -> fragments.any { it in text } }?.first
        ?: FailureReason.UNKNOWN
}

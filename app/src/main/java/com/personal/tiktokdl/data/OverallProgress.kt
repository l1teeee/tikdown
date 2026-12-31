package com.personal.tiktokdl.data

// Smaller drops are changes in size estimates, not new streams.
private const val NEW_STREAM_DROP = 25f
// Audio is a small part of the bytes.
private const val VIDEO_SHARE = 0.9f
private const val AUDIO_SHARE = 1f - VIDEO_SHARE

/** yt-dlp restarts its percentage for each post item and each item stream; the UI needs one that only grows. */
internal class OverallProgress {
    private var position = 1
    private var count = 1
    private var streams = 1
    private var stream = 0
    private var lastPercent: Float? = null
    private var highest = 0f

    fun start(item: AnnouncedItem) {
        position = item.position.coerceAtLeast(1)
        count = item.count.coerceAtLeast(1)
        streams = item.streams
        stream = 0
        lastPercent = null
    }

    fun update(percent: Float): Float {
        if (lastPercent?.let { percent < it - NEW_STREAM_DROP } == true) stream++
        lastPercent = percent
        val fraction = percent.coerceIn(0f, 100f) / 100f
        val itemFraction = itemFraction(fraction)
        highest = maxOf(highest, ((position - 1 + itemFraction) / count * 100f).coerceAtMost(100f))
        return highest
    }

    private fun itemFraction(fraction: Float): Float = when {
        streams < 2 -> fraction
        stream == 0 -> fraction * VIDEO_SHARE
        else -> VIDEO_SHARE + fraction * AUDIO_SHARE
    }
}

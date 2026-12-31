package com.personal.tiktokdl.data

import android.content.Context
import androidx.core.content.edit
import com.yausername.ffmpeg.FFmpeg
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLException
import com.yausername.youtubedl_android.YoutubeDLRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runInterruptible
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

private const val PROCESS_ID = "tikdown-engine"
private const val KEY_LAST_UPDATE = "last_update_epoch_ms"
private const val UPDATE_INTERVAL_MS = 24L * 60 * 60 * 1000
private val DOWNLOAD_PROGRESS = Regex("\\[download]\\s+(\\d+(?:\\.\\d+)?)%")

data class EngineUpdate(val updated: Boolean, val version: String?)

class Engine(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences("engine", Context.MODE_PRIVATE)
    // An update replaces the engine file that a running task is still reading.
    private val mutex = Mutex()

    private fun initEngine() {
        YoutubeDL.getInstance().init(appContext)
        FFmpeg.getInstance().init(appContext)
    }

    suspend fun run(request: YoutubeDLRequest, onProgress: (Float) -> Unit): List<String> =
        mutex.withLock {
            runInterruptible(Dispatchers.IO) {
                try {
                    initEngine()
                    YoutubeDL.getInstance().execute(request, PROCESS_ID) { _, _, line ->
                        // The library repeats a stale percentage when a new file starts.
                        DOWNLOAD_PROGRESS.find(line)?.groupValues?.get(1)?.toFloatOrNull()?.let(onProgress)
                    }
                    emptyList()
                } catch (e: YoutubeDLException) {
                    val lines = e.message.orEmpty().lineSequence().toList()
                    lines.filter { it.startsWith("ERROR:") }.ifEmpty {
                        listOf(lines.lastOrNull { it.isNotBlank() } ?: e.javaClass.simpleName)
                    }
                }
            }
        }

    suspend fun update(): EngineUpdate = mutex.withLock { updateLocked() }

    private suspend fun updateLocked(): EngineUpdate = withContext(Dispatchers.IO) {
        initEngine()
        val youtubeDl = YoutubeDL.getInstance()
        // yt-dlp recommends nightly for regular users because stable goes stale when sites change.
        val status = youtubeDl.updateYoutubeDL(appContext, YoutubeDL.UpdateChannel.NIGHTLY)
        prefs.edit { putLong(KEY_LAST_UPDATE, System.currentTimeMillis()) }
        EngineUpdate(
            updated = status == YoutubeDL.UpdateStatus.DONE,
            version = youtubeDl.versionName(appContext),
        )
    }

    suspend fun updateIfStale(): EngineUpdate? = mutex.withLock {
        if (System.currentTimeMillis() - prefs.getLong(KEY_LAST_UPDATE, 0L) < UPDATE_INTERVAL_MS) {
            null
        } else {
            updateLocked()
        }
    }

    // Reads a stored preference only, so it needs neither init nor the lock.
    fun version(): String? = YoutubeDL.getInstance().versionName(appContext)
}

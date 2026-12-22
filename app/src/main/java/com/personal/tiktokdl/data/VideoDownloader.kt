package com.personal.tiktokdl.data

import android.content.Context
import com.yausername.ffmpeg.FFmpeg
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLRequest
import java.io.File
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val PROCESS_ID = "tiktok-download"
private const val KEY_LAST_UPDATE = "last_update_epoch_ms"
private const val UPDATE_INTERVAL_MS = 24L * 60 * 60 * 1000

data class EngineUpdate(val updated: Boolean, val version: String?)

class VideoDownloader(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences("engine", Context.MODE_PRIVATE)

    private fun initEngine() {
        YoutubeDL.getInstance().init(appContext)
        FFmpeg.getInstance().init(appContext)
    }

    suspend fun download(url: String, onProgress: (Float) -> Unit): File =
        withContext(Dispatchers.IO) {
            val youtubeDl = YoutubeDL.getInstance()
            initEngine()

            val dir = File(appContext.cacheDir, "downloads/${UUID.randomUUID()}")
            dir.mkdirs()

            val request = YoutubeDLRequest(url)
                .addOption("--no-playlist")
                .addOption("--no-mtime")
                .addOption("-f", "bv*+ba/b")
                .addOption("-S", "res,br")
                .addOption("--merge-output-format", "mp4")
                .addOption("-o", "${dir.absolutePath}/%(uploader|TikTok).40s - %(title|video).70s [%(id)s].%(ext)s")

            youtubeDl.execute(request, PROCESS_ID) { progress, _, _ ->
                onProgress(progress)
            }

            dir.listFiles()
                ?.filter { it.isFile }
                ?.maxByOrNull { it.length() }
                ?: throw IllegalStateException("yt-dlp terminó sin generar un archivo")
        }

    fun discard(file: File) {
        file.parentFile?.deleteRecursively()
    }

    suspend fun updateEngine(): EngineUpdate = withContext(Dispatchers.IO) {
        val youtubeDl = YoutubeDL.getInstance()
        initEngine()
        val status = youtubeDl.updateYoutubeDL(appContext, YoutubeDL.UpdateChannel.STABLE)
        prefs.edit().putLong(KEY_LAST_UPDATE, System.currentTimeMillis()).apply()
        EngineUpdate(
            updated = status == YoutubeDL.UpdateStatus.DONE,
            version = youtubeDl.versionName(appContext),
        )
    }

    suspend fun updateEngineIfStale(): EngineUpdate? {
        if (System.currentTimeMillis() - prefs.getLong(KEY_LAST_UPDATE, 0L) < UPDATE_INTERVAL_MS) return null
        return updateEngine()
    }

    suspend fun engineVersion(): String? = withContext(Dispatchers.IO) {
        initEngine()
        YoutubeDL.getInstance().versionName(appContext)
    }
}

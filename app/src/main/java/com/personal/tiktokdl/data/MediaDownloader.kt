package com.personal.tiktokdl.data

import android.content.Context
import android.net.Uri
import com.personal.tiktokdl.domain.DownloadFormat
import com.personal.tiktokdl.domain.Platform
import com.yausername.youtubedl_android.YoutubeDLRequest
import java.io.File
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

class FetchedMedia(val files: List<File>, val failedCount: Int)

class MediaDownloader(
    context: Context,
    private val engine: Engine,
    private val sessions: SessionStore,
) {
    private val contentResolver = context.applicationContext.contentResolver
    private val workRoot = File(context.applicationContext.cacheDir, "downloads")

    suspend fun clearLeftovers() = withContext(Dispatchers.IO) {
        workRoot.deleteRecursively()
        Unit
    }

    private suspend fun <T> withWorkDir(block: suspend (File) -> T): T {
        val dir = File(workRoot, UUID.randomUUID().toString())
        try {
            withContext(Dispatchers.IO) { dir.mkdirs() }
            return block(dir)
        } finally {
            withContext(NonCancellable + Dispatchers.IO) { dir.deleteRecursively() }
        }
    }

    suspend fun <T> download(
        link: TaskSource.Link,
        platform: Platform,
        onProgress: (Float) -> Unit,
        onPreview: (TaskPreview) -> Unit,
        onFetched: suspend (FetchedMedia) -> T,
    ): T = withWorkDir { dir ->
        // Public content never needs to touch the owner's account.
        val media = try {
            attempt(link, platform, File(dir, "public"), null, onProgress, onPreview)
        } catch (e: DownloadException) {
            if (!e.reason.sessionMayHelp) throw e
            val jar = sessions.cookieJar(platform) ?: throw e
            attempt(link, platform, File(dir, "session"), jar, onProgress, onPreview)
        }
        onFetched(media)
    }

    private suspend fun attempt(
        link: TaskSource.Link,
        platform: Platform,
        dir: File,
        cookieJar: String?,
        onProgress: (Float) -> Unit,
        onPreview: (TaskPreview) -> Unit,
    ): FetchedMedia = withContext(Dispatchers.IO) {
        val mediaDir = File(dir, "media").apply { mkdirs() }
        val cookies = cookieJar?.let { jar ->
            File(dir, "cookies.txt").apply { writeText(jar, Charsets.UTF_8) }
        }
        val photos = link.format != DownloadFormat.AUDIO &&
            (platform == Platform.INSTAGRAM || platform == Platform.PINTEREST)
        val request = buildDownloadRequest(link, platform, mediaDir, cookies, photos)
        addCompletedFileCommand(request, dir)
        request.addCommands(listOf("--print-to-file", ANNOUNCE_ITEM, File(dir, "announced.txt").absolutePath))
        val announcements = Announcements(File(dir, "announced.txt"))
        val overall = OverallProgress()
        val errors = engine.run(request) { progress ->
            announcements.next()?.let { item ->
                overall.start(item)
                onPreview(item.toPreview())
            }
            onProgress(overall.update(progress))
        }
        collectResult(dir, errors, photos)
    }

    private fun buildDownloadRequest(
        link: TaskSource.Link,
        platform: Platform,
        mediaDir: File,
        cookies: File?,
        photos: Boolean,
    ): YoutubeDLRequest {
        val request = YoutubeDLRequest(link.url)
            .addOption("--no-playlist")
            .addOption("--playlist-items", "1:20")
            .addOption("--match-filters", "!is_live")
            .addOption("--no-mtime")
            .addOption("--write-thumbnail")
        addFormatOptions(request, link.format)
        if (photos) {
            request.addOption("--ignore-no-formats-error")
        }
        if (cookies != null) request.addOption("--cookies", cookies.absolutePath)
        val title = when (platform) {
            Platform.INSTAGRAM, Platform.FACEBOOK, Platform.X -> "description,title"
            else -> "title"
        }
        request.addOption(
            "-o",
            "${mediaDir.absolutePath}/%(uploader,channel,webpage_url_domain|Media).40B - %($title|archivo).110B [%(id).40B].%(ext)s",
        )
        return request
    }

    private fun addFormatOptions(request: YoutubeDLRequest, format: DownloadFormat) {
        when (format) {
            DownloadFormat.BEST, DownloadFormat.HD -> {
                request.addOption("-f", "bv*+ba/b")
                    .addOption(
                        "-S",
                        if (format == DownloadFormat.BEST) "res,vcodec:h264,acodec:aac,br"
                        else "res:720,vcodec:h264,acodec:aac,br",
                    )
                    .addOption("--merge-output-format", "mp4")
            }
            DownloadFormat.AUDIO -> {
                request.addOption("-f", "ba/b")
                    .addOption("-x")
                    .addOption("--audio-format", "mp3")
                    .addOption("--audio-quality", "0")
                    .addOption("--embed-metadata")
                    .addOption("--embed-thumbnail")
                    .addOption("--convert-thumbnails", "jpg")
            }
        }
    }

    private fun addCompletedFileCommand(request: YoutubeDLRequest, dir: File) {
        request.addCommands(listOf("--print-to-file", "after_move:filepath", File(dir, "completed.txt").absolutePath))
    }

    private fun collectResult(dir: File, errors: List<String>, photos: Boolean): FetchedMedia {
        val completed = File(dir, "completed.txt")
        val recordedFiles = if (completed.isFile) {
            completed.readLines(Charsets.UTF_8).filter { it.isNotBlank() }
                .map(::File).filter { it.isFile }
        } else {
            emptyList()
        }
        val imageFiles = if (photos) collectPhotos(File(dir, "media")) else emptyList()
        val files = (recordedFiles + imageFiles).distinctBy { it.absolutePath }
        if (files.isEmpty()) {
            throw DownloadException(
                classifyEngineErrors(errors),
                errors.lastOrNull() ?: "yt-dlp terminó sin generar un archivo",
            )
        }
        val remainingErrors = if (photos) {
            errors.filterNot { it.contains("No video formats found", ignoreCase = true) }
        } else {
            errors
        }
        return FetchedMedia(files, remainingErrors.size)
    }

    private fun collectPhotos(mediaDir: File): List<File> {
        val files = mediaDir.listFiles()?.filter { it.isFile }.orEmpty()
        val imageExtensions = setOf("jpg", "jpeg", "png", "webp", "heic", "avif")
        return files.filter { image ->
            image.extension.lowercase() in imageExtensions && files.none { other ->
                other != image && other.name.startsWith("${image.nameWithoutExtension}.")
            }
        }
    }

    suspend fun <T> convertToMp3(
        item: LibraryItem,
        onFetched: suspend (FetchedMedia) -> T,
    ): T = withWorkDir { dir ->
        val media = withContext(Dispatchers.IO) {
            val source = File(dir, "source.${File(item.fileName).extension}")
            val input = contentResolver.openInputStream(item.uri)
                ?: throw IllegalStateException("No se pudo leer el archivo")
            input.use { inStream -> source.outputStream().use { outStream -> inStream.copyTo(outStream) } }
            val request = buildConversionRequest(item, source, File(dir, "media").apply { mkdirs() })
            addCompletedFileCommand(request, dir)
            // yt-dlp only reports the local file copy, which finishes before FFmpeg conversion.
            val errors = engine.run(request) { }
            collectResult(dir, errors, photos = false)
        }
        onFetched(media)
    }

    private fun buildConversionRequest(item: LibraryItem, source: File, mediaDir: File): YoutubeDLRequest {
        val fileName = File(item.fileName).nameWithoutExtension.replace("%", "%%")
        return YoutubeDLRequest(Uri.fromFile(source).toString())
            .addOption("--enable-file-urls")
            .addOption("-x")
            .addOption("--audio-format", "mp3")
            .addOption("--audio-quality", "0")
            .addOption("-o", "${mediaDir.absolutePath}/$fileName.%(ext)s")
    }
}

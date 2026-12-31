package com.personal.tiktokdl.data

import com.personal.tiktokdl.domain.Platform
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Public functions are called from the main thread and [scope] uses the main dispatcher,
 * so task state needs no locks.
 */
class MediaTaskQueue(
    private val scope: CoroutineScope,
    private val downloader: MediaDownloader,
    private val saver: MediaSaver,
    private val onWorkQueued: () -> Unit,
) {
    private val _tasks = MutableStateFlow<List<MediaTask>>(emptyList())
    val tasks: StateFlow<List<MediaTask>> = _tasks.asStateFlow()
    private val pending = Channel<Long>(Channel.UNLIMITED)
    private var nextId = 1L
    private var runningId: Long? = null
    private var runningJob: Job? = null

    init {
        scope.launch {
            downloader.clearLeftovers()
            for (id in pending) {
                val task = _tasks.value.firstOrNull { it.id == id && it.status is TaskStatus.Queued }
                    ?: continue
                setStatus(id, TaskStatus.Running(null))
                runningId = id
                val job = scope.launch { work(task) }
                runningJob = job
                job.join()
                runningId = null
                runningJob = null
            }
        }
    }

    fun enqueue(source: TaskSource, platform: Platform) {
        if (_tasks.value.any { it.isActive && it.source == source }) return
        val task = MediaTask(nextId++, source, platform, TaskStatus.Queued)
        _tasks.update { tasks -> tasks.filterNot { it.status is TaskStatus.Saved || it.source == source } + task }
        pending.trySend(task.id)
        onWorkQueued()
    }

    fun retry(id: Long) {
        if (_tasks.value.none { it.id == id && it.status is TaskStatus.Failed }) return
        setStatus(id, TaskStatus.Queued)
        pending.trySend(id)
        onWorkQueued()
    }

    fun cancel(id: Long) {
        val task = _tasks.value.firstOrNull { it.id == id } ?: return
        if (task.status !is TaskStatus.Queued && task.status !is TaskStatus.Running) return
        _tasks.update { tasks -> tasks.filterNot { it.id == id } }
        if (runningId == id) runningJob?.cancel()
    }

    fun dismiss(id: Long) {
        if (_tasks.value.none { it.id == id && !it.isActive }) return
        _tasks.update { tasks -> tasks.filterNot { it.id == id } }
    }

    private fun setStatus(id: Long, status: TaskStatus) {
        _tasks.update { tasks -> tasks.map { if (it.id == id) it.copy(status = status) else it } }
    }

    private suspend fun work(task: MediaTask) {
        val onProgress: (Float) -> Unit = { percent ->
            _tasks.update { tasks ->
                tasks.map {
                    if (it.id == task.id && it.status is TaskStatus.Running) {
                        it.copy(status = TaskStatus.Running(percent))
                    } else {
                        it
                    }
                }
            }
        }
        val onPreview: (TaskPreview) -> Unit = { preview ->
            _tasks.update { tasks -> tasks.map { if (it.id == task.id) it.copy(preview = preview) else it } }
        }
        val onFetched: suspend (FetchedMedia) -> TaskStatus.Saved = { media ->
            setStatus(task.id, TaskStatus.Saving)
            withContext(NonCancellable) {
                val uris = media.files.map { saver.save(it, task.platform) }
                TaskStatus.Saved(uris, media.files.map { it.name }, media.failedCount)
            }
        }
        try {
            val result = when (val source = task.source) {
                is TaskSource.Link -> downloader.download(source, task.platform, onProgress, onPreview, onFetched)
                is TaskSource.Conversion -> downloader.convertToMp3(source.item, onFetched)
            }
            setStatus(task.id, result)
        } catch (e: CancellationException) {
            throw e
        } catch (e: DownloadException) {
            setStatus(task.id, TaskStatus.Failed(e.reason, e.message ?: e.javaClass.simpleName))
        } catch (e: Exception) {
            val text = e.message ?: e.javaClass.simpleName
            setStatus(task.id, TaskStatus.Failed(classifyEngineErrors(listOf(text)), text))
        }
    }
}

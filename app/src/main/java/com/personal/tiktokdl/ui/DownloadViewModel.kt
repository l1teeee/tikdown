package com.personal.tiktokdl.ui

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.personal.tiktokdl.TikdownApp
import com.personal.tiktokdl.data.EngineUpdate
import com.personal.tiktokdl.data.LibraryItem
import com.personal.tiktokdl.data.MediaTask
import com.personal.tiktokdl.data.TaskSource
import com.personal.tiktokdl.data.TaskStatus
import com.personal.tiktokdl.domain.DownloadFormat
import com.personal.tiktokdl.domain.Platform
import com.personal.tiktokdl.domain.extractMediaUrl
import com.personal.tiktokdl.domain.platformOf
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

data class LoginRequest(val platform: Platform, val retryTaskId: Long?)

class DownloadViewModel(application: Application) : AndroidViewModel(application) {
    private val container = (application as TikdownApp).container
    private val engineStore = container.engine
    private val sessions = container.sessions
    private val settings = container.settings
    private val library = container.library
    private val queue = container.queue

    private val _url = MutableStateFlow("")
    val url: StateFlow<String> = _url.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _format = MutableStateFlow(settings.downloadFormat)
    val format: StateFlow<DownloadFormat> = _format.asStateFlow()

    val tasks: StateFlow<List<MediaTask>> = queue.tasks

    private val _libraryState = MutableStateFlow<LibraryUiState?>(null)
    val libraryState: StateFlow<LibraryUiState?> = _libraryState.asStateFlow()

    private val _engine = MutableStateFlow(EngineUiState())
    val engine: StateFlow<EngineUiState> = _engine.asStateFlow()

    private val _activeSessions = MutableStateFlow<Set<Platform>>(emptySet())
    val activeSessions: StateFlow<Set<Platform>> = _activeSessions.asStateFlow()

    private val _login = MutableStateFlow<LoginRequest?>(null)
    val login: StateFlow<LoginRequest?> = _login.asStateFlow()

    val loginPlatforms: Set<Platform> = sessions.platforms

    init {
        // First on purpose: it takes the engine lock before a link shared at launch is queued, so that download uses the updated engine.
        runEngineUpdate(reportResult = false) { engineStore.updateIfStale() }
        viewModelScope.launch {
            taskIdsWhere { it is TaskStatus.Saved }
                .drop(1)
                .collect { refreshLibrary() }
        }
        viewModelScope.launch {
            taskIdsWhere { it is TaskStatus.Failed }
                .filter { it.isNotEmpty() }
                .collect { refreshSessions() }
        }
    }

    private fun taskIdsWhere(matches: (TaskStatus) -> Boolean): Flow<Set<Long>> =
        tasks
            .map { list -> list.filter { matches(it.status) }.mapTo(mutableSetOf()) { it.id } }
            .distinctUntilChanged()

    fun loginUrl(platform: Platform): String = sessions.loginUrl(platform)

    fun onUrlChange(value: String) {
        _url.value = value
        _message.value = null
    }

    fun clearUrl() {
        _url.value = ""
        _message.value = null
    }

    fun selectFormat(format: DownloadFormat) {
        _format.value = format
        settings.downloadFormat = format
    }

    fun submitUrl() {
        val link = extractMediaUrl(_url.value)
        if (link == null) {
            _message.value = "Pega un link válido"
            return
        }
        enqueueLink(link)
        _url.value = ""
    }

    fun onSharedText(text: String) {
        val link = extractMediaUrl(text)
        if (link == null) {
            _message.value = "El texto compartido no tiene un link"
            return
        }
        enqueueLink(link)
    }

    private fun enqueueLink(link: String) {
        _message.value = null
        queue.enqueue(TaskSource.Link(link, _format.value), platformOf(link))
    }

    fun cancelTask(id: Long) {
        queue.cancel(id)
    }

    fun retryTask(id: Long) {
        queue.retry(id)
    }

    fun dismissTask(id: Long) {
        queue.dismiss(id)
    }

    fun convertToMp3(item: LibraryItem) {
        queue.enqueue(TaskSource.Conversion(item), item.platform)
    }

    fun refreshLibrary() {
        viewModelScope.launch {
            try {
                val items = library.load()
                val storage = library.storage()
                _libraryState.value = LibraryUiState(items, storage)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _message.value = errorText(e)
                if (_libraryState.value == null) {
                    _libraryState.value = LibraryUiState(emptyList(), null)
                }
            }
        }
    }

    fun deleteItem(item: LibraryItem) {
        viewModelScope.launch {
            try {
                library.delete(item)
                refreshLibrary()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _message.value = errorText(e)
            }
        }
    }

    fun cachedThumbnail(uri: Uri, sizePx: Int): Bitmap? = library.cachedThumbnail(uri, sizePx)

    suspend fun loadThumbnail(uri: Uri, sizePx: Int): Bitmap = library.loadThumbnail(uri, sizePx)

    fun updateEngine() {
        if (_engine.value.isUpdating) return
        runEngineUpdate(reportResult = true) { engineStore.update() }
    }

    private fun runEngineUpdate(reportResult: Boolean, action: suspend () -> EngineUpdate?) {
        _engine.value = _engine.value.copy(isUpdating = true, message = null, failed = false)
        viewModelScope.launch {
            try {
                _engine.value = EngineUiState(version = engineStore.version(), isUpdating = true)
                val result = action()
                val version = result?.version ?: engineStore.version()
                val message = if (reportResult && result != null) {
                    val label = version ?: "versión desconocida"
                    if (result.updated) {
                        "yt-dlp actualizado a $label"
                    } else {
                        "yt-dlp ya estaba al día ($label)"
                    }
                } else {
                    null
                }
                _engine.value = EngineUiState(version = version, isUpdating = false, message = message)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _engine.value = EngineUiState(
                    version = _engine.value.version,
                    isUpdating = false,
                    message = "No se pudo actualizar yt-dlp: ${errorText(e)}",
                    failed = true,
                )
            }
        }
    }

    fun refreshSessions() {
        _activeSessions.value = sessions.platforms.filterTo(mutableSetOf()) { sessions.hasSession(it) }
    }

    fun signOut(platform: Platform) {
        sessions.signOut(platform)
        refreshSessions()
    }

    fun openLogin(platform: Platform, retryTaskId: Long? = null) {
        // Clear any stale session first, otherwise the login screen would close at once.
        sessions.signOut(platform)
        _login.value = LoginRequest(platform, retryTaskId)
    }

    fun closeLogin() {
        _login.value = null
        refreshSessions()
    }

    fun finishLoginIfReady() {
        val request = _login.value ?: return
        if (!sessions.hasSession(request.platform)) return
        sessions.persist()
        _login.value = null
        refreshSessions()
        request.retryTaskId?.let(queue::retry)
    }

    fun showError(message: String) {
        _message.value = message
    }

    private fun errorText(e: Exception): String {
        val message = e.message
        if (message.isNullOrBlank()) {
            return e.javaClass.simpleName
        }
        val lines = message.lines()
        for (i in lines.lastIndex downTo 0) {
            val line = lines[i].trim()
            if (line.isNotEmpty()) {
                return line
            }
        }
        return e.javaClass.simpleName
    }
}

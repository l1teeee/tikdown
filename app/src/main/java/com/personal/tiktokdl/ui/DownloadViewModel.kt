package com.personal.tiktokdl.ui

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.personal.tiktokdl.data.GallerySaver
import com.personal.tiktokdl.data.DownloadedVideo
import com.personal.tiktokdl.data.VideoDownloader
import com.personal.tiktokdl.data.VideoLibrary
import com.personal.tiktokdl.domain.extractTikTokUrl
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DownloadViewModel(application: Application) : AndroidViewModel(application) {
    private val videoDownloader = VideoDownloader(application)
    private val gallerySaver = GallerySaver(application)
    private val videoLibrary = VideoLibrary(application)

    private val _url = MutableStateFlow("")
    val url: StateFlow<String> = _url.asStateFlow()

    private val _state = MutableStateFlow<DownloadUiState>(DownloadUiState.Idle)
    val state: StateFlow<DownloadUiState> = _state.asStateFlow()

    private val _videos = MutableStateFlow<List<DownloadedVideo>>(emptyList())
    val videos: StateFlow<List<DownloadedVideo>> = _videos.asStateFlow()

    private val _engineVersion = MutableStateFlow<String?>(null)
    val engineVersion: StateFlow<String?> = _engineVersion.asStateFlow()

    private val engineUpdateJob: Job = viewModelScope.launch { autoUpdateEngine() }

    private suspend fun autoUpdateEngine() {
        try {
            videoDownloader.updateEngineIfStale()
            _engineVersion.value = videoDownloader.engineVersion()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (_state.value == DownloadUiState.Idle) {
                _state.value = DownloadUiState.Failed("No se pudo actualizar yt-dlp: ${errorText(e)}")
            }
        }
    }

    fun onUrlChange(value: String) {
        _url.value = value
    }

    fun onSharedText(text: String) {
        val link = extractTikTokUrl(text)
        if (link == null) {
            _state.value = DownloadUiState.Failed("El texto compartido no tiene un link de TikTok")
            return
        }
        _url.value = link
        startDownload()
    }

    fun startDownload() {
        if (_state.value.isBusy) return

        val link = extractTikTokUrl(_url.value)
        if (link == null) {
            _state.value = DownloadUiState.Failed("Pega un link de TikTok válido")
            return
        }

        viewModelScope.launch {
            _state.value = DownloadUiState.Downloading(-1f)
            try {
                engineUpdateJob.join()
                val file = videoDownloader.download(link) { progress ->
                    _state.value = DownloadUiState.Downloading(progress)
                }
                val uri = try {
                    withContext(Dispatchers.IO) {
                        gallerySaver.saveVideo(file)
                    }
                } finally {
                    videoDownloader.discard(file)
                }
                _state.value = DownloadUiState.Saved(file.name, uri)
                refreshLibrary()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.value = DownloadUiState.Failed(errorText(e))
            }
        }
    }

    fun updateEngine() {
        if (_state.value.isBusy) return

        viewModelScope.launch {
            _state.value = DownloadUiState.UpdatingEngine
            try {
                val result = videoDownloader.updateEngine()
                _engineVersion.value = result.version
                val version = result.version ?: "versión desconocida"
                val message = if (result.updated) {
                    "yt-dlp actualizado a $version"
                } else {
                    "yt-dlp ya estaba al día ($version)"
                }
                _state.value = DownloadUiState.EngineUpdated(message)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.value = DownloadUiState.Failed(errorText(e))
            }
        }
    }

    fun refreshLibrary() {
        viewModelScope.launch {
            try {
                _videos.value = videoLibrary.loadVideos()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.value = DownloadUiState.Failed(errorText(e))
            }
        }
    }

    fun deleteVideo(video: DownloadedVideo) {
        viewModelScope.launch {
            try {
                videoLibrary.delete(video)
                refreshLibrary()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.value = DownloadUiState.Failed(errorText(e))
            }
        }
    }

    suspend fun loadThumbnail(uri: Uri, sizePx: Int): Bitmap = videoLibrary.loadThumbnail(uri, sizePx)

    fun clearUrl() {
        _url.value = ""
        if (!_state.value.isBusy) _state.value = DownloadUiState.Idle
    }

    fun showError(message: String) {
        _state.value = DownloadUiState.Failed(message)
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

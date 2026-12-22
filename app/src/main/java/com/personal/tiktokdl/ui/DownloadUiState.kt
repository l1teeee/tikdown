package com.personal.tiktokdl.ui

import android.net.Uri

sealed interface DownloadUiState {
    data object Idle : DownloadUiState
    data class Downloading(val percent: Float) : DownloadUiState
    data class Saved(val fileName: String, val uri: Uri) : DownloadUiState
    data class Failed(val message: String) : DownloadUiState
    data object UpdatingEngine : DownloadUiState
    data class EngineUpdated(val message: String) : DownloadUiState
}

val DownloadUiState.isBusy: Boolean
    get() = this is DownloadUiState.Downloading || this is DownloadUiState.UpdatingEngine

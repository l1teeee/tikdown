package com.personal.tiktokdl.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.personal.tiktokdl.domain.displayTitle
import com.personal.tiktokdl.ui.components.StatusLine
import com.personal.tiktokdl.ui.components.StatusTone

@Composable
fun StatusSection(
    state: DownloadUiState,
    modifier: Modifier = Modifier,
) {
    when (state) {
        DownloadUiState.Idle -> Unit
        is DownloadUiState.Downloading -> {
            if (state.percent < 0f) {
                StatusLine(
                    text = "Preparando…",
                    progress = -1f,
                    tone = StatusTone.Info,
                    modifier = modifier,
                )
            } else {
                StatusLine(
                    text = "Descargando ${state.percent.toInt()}%",
                    progress = state.percent / 100f,
                    tone = StatusTone.Info,
                    modifier = modifier,
                )
            }
        }
        is DownloadUiState.Saved -> StatusLine(
            text = "Guardado · ${displayTitle(state.fileName)}",
            progress = null,
            tone = StatusTone.Success,
            modifier = modifier,
        )
        is DownloadUiState.Failed -> StatusLine(
            text = state.message,
            progress = null,
            tone = StatusTone.Error,
            modifier = modifier,
        )
        DownloadUiState.UpdatingEngine -> StatusLine(
            text = "Actualizando yt-dlp…",
            progress = -1f,
            tone = StatusTone.Info,
            modifier = modifier,
        )
        is DownloadUiState.EngineUpdated -> StatusLine(
            text = state.message,
            progress = null,
            tone = StatusTone.Success,
            modifier = modifier,
        )
    }
}

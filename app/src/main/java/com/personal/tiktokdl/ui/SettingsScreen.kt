package com.personal.tiktokdl.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.personal.tiktokdl.ui.theme.Palette

@Composable
fun SettingsScreen(
    state: DownloadUiState,
    engineVersion: String?,
    onUpdateEngine: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val busy = state.isBusy
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Text(
            text = "Ajustes",
            style = MaterialTheme.typography.headlineSmall,
            color = Palette.TextPrimary,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = "yt-dlp",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.W500,
                    color = Palette.TextPrimary,
                )
                Text(
                    text = engineVersion ?: "cargando…",
                    style = MaterialTheme.typography.labelSmall,
                    color = Palette.TextSecondary,
                )
            }
            Text(
                text = "Actualizar",
                style = MaterialTheme.typography.labelMedium,
                color = if (busy) Palette.Lime.copy(alpha = 0.4f) else Palette.Lime,
                modifier = Modifier
                    .clickable(enabled = !busy, onClick = onUpdateEngine)
                    .padding(10.dp),
            )
        }
        if (state is DownloadUiState.UpdatingEngine ||
            state is DownloadUiState.EngineUpdated ||
            state is DownloadUiState.Failed
        ) {
            StatusSection(state = state)
        }
        HorizontalDivider(
            thickness = 1.dp,
            color = Palette.Outline,
        )
        Text(
            text = "Descarga en la mejor calidad disponible, sin marca de agua. Los videos quedan en Movies/tikdown. Desde TikTok: Compartir › Más › tikdown.",
            style = MaterialTheme.typography.labelMedium,
            color = Palette.TextSecondary,
            lineHeight = 18.sp,
        )
    }
}

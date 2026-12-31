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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.personal.tiktokdl.domain.Platform
import com.personal.tiktokdl.ui.components.StatusLine
import com.personal.tiktokdl.ui.components.StatusTone
import com.personal.tiktokdl.ui.theme.Palette

@Composable
fun SettingsScreen(
    engine: EngineUiState,
    canUpdateEngine: Boolean,
    loginPlatforms: Set<Platform>,
    activeSessions: Set<Platform>,
    onUpdateEngine: () -> Unit,
    onSignIn: (Platform) -> Unit,
    onSignOut: (Platform) -> Unit,
    modifier: Modifier = Modifier,
) {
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
        SettingRow(
            title = "yt-dlp",
            subtitle = engine.version ?: if (engine.isUpdating) "cargando…" else "versión incluida en la app",
            actionText = "Actualizar",
            actionColor = Palette.Lime,
            enabled = canUpdateEngine,
            onAction = onUpdateEngine,
        )
        if (engine.isUpdating) {
            StatusLine(
                text = "Actualizando yt-dlp…",
                progress = -1f,
                tone = StatusTone.Info,
            )
        } else if (engine.message != null) {
            StatusLine(
                text = engine.message,
                progress = null,
                tone = if (engine.failed) StatusTone.Error else StatusTone.Success,
            )
        }
        HorizontalDivider(
            thickness = 1.dp,
            color = Palette.Outline,
        )
        Text(
            text = "Cuentas",
            style = MaterialTheme.typography.titleMedium,
            color = Palette.TextPrimary,
        )
        Text(
            text = "Inicia sesión solo si un sitio lo pide. La sesión se guarda en este teléfono y solo se usa cuando el contenido no es público.",
            style = MaterialTheme.typography.labelMedium,
            color = Palette.TextSecondary,
            lineHeight = 18.sp,
        )
        Platform.entries.filter { it in loginPlatforms }.forEach { platform ->
            val signedIn = platform in activeSessions
            SettingRow(
                title = platform.label,
                subtitle = if (signedIn) "Sesión iniciada" else "Sin sesión",
                actionText = if (signedIn) "Cerrar sesión" else "Iniciar sesión",
                actionColor = if (signedIn) Palette.TextSecondary else Palette.Lime,
                enabled = true,
                onAction = {
                    if (signedIn) onSignOut(platform) else onSignIn(platform)
                },
            )
        }
        HorizontalDivider(
            thickness = 1.dp,
            color = Palette.Outline,
        )
        Text(
            text = "Funciona con Instagram, Facebook, TikTok, YouTube, X, Reddit, Pinterest y muchos sitios más. De un link con varias publicaciones se guardan hasta 20 archivos. Los directos y el contenido con DRM no se pueden bajar.",
            style = MaterialTheme.typography.labelMedium,
            color = Palette.TextSecondary,
            lineHeight = 18.sp,
        )
        Text(
            text = "Todo queda en la galería, en la carpeta tikdown, separado por sitio. Descarga solo contenido tuyo o que tengas permiso para guardar.",
            style = MaterialTheme.typography.labelMedium,
            color = Palette.TextSecondary,
            lineHeight = 18.sp,
        )
    }
}

@Composable
private fun SettingRow(
    title: String,
    subtitle: String,
    actionText: String,
    actionColor: Color,
    enabled: Boolean,
    onAction: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.W500,
                color = Palette.TextPrimary,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = Palette.TextSecondary,
            )
        }
        Text(
            text = actionText,
            style = MaterialTheme.typography.labelMedium,
            color = if (enabled) actionColor else actionColor.copy(alpha = 0.4f),
            modifier = Modifier
                .clickable(enabled = enabled, onClick = onAction)
                .padding(10.dp),
        )
    }
}

package com.personal.tiktokdl.ui

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.personal.tiktokdl.domain.Platform
import com.personal.tiktokdl.ui.components.EmberBar
import com.personal.tiktokdl.ui.components.GlowButton
import com.personal.tiktokdl.ui.components.OutlinePill
import com.personal.tiktokdl.ui.theme.Motion
import com.personal.tiktokdl.ui.theme.Palette
import com.personal.tiktokdl.ui.theme.Radii
import com.personal.tiktokdl.ui.theme.staggeredRise

@Composable
fun SettingsScreen(
    openness: () -> Float,
    engine: EngineUiState,
    canUpdateEngine: Boolean,
    loginPlatforms: Set<Platform>,
    activeSessions: Set<Platform>,
    onUpdateEngine: () -> Unit,
    onSignIn: (Platform) -> Unit,
    onSignOut: (Platform) -> Unit,
    modifier: Modifier = Modifier,
) {
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Column(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = 8.dp, start = 88.dp, end = 20.dp)
                .height(52.dp)
                .staggeredRise(openness, index = 0),
            contentAlignment = Alignment.CenterStart,
        ) {
            Text(
                text = "Ajustes",
                style = MaterialTheme.typography.headlineSmall,
                color = Palette.Ink,
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(
                    start = 20.dp,
                    end = 20.dp,
                    top = 12.dp,
                    bottom = bottomInset + 28.dp,
                ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SettingsCard(modifier = Modifier.staggeredRise(openness, index = 1)) {
                EngineCardContent(
                    engine = engine,
                    canUpdateEngine = canUpdateEngine,
                    onUpdateEngine = onUpdateEngine,
                )
            }
            SettingsCard(modifier = Modifier.staggeredRise(openness, index = 2)) {
                AccountsCardContent(
                    loginPlatforms = loginPlatforms,
                    activeSessions = activeSessions,
                    onSignIn = onSignIn,
                    onSignOut = onSignOut,
                )
            }
            SettingsCard(modifier = Modifier.staggeredRise(openness, index = 3)) {
                AboutCardContent()
            }
        }
    }
}

@Composable
private fun SettingsCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radii.Card))
            .background(Palette.Card)
            .animateContentSize(animationSpec = Motion.gentle())
            .padding(20.dp),
        content = content,
    )
}

@Composable
private fun EngineCardContent(
    engine: EngineUiState,
    canUpdateEngine: Boolean,
    onUpdateEngine: () -> Unit,
) {
    Text(
        text = "Motor de descarga",
        style = MaterialTheme.typography.titleMedium,
        color = Palette.Ink,
    )
    Spacer(Modifier.height(14.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "yt-dlp",
                style = MaterialTheme.typography.titleSmall,
                color = Palette.Ink,
            )
            Text(
                text = engine.version ?: if (engine.isUpdating) "cargando…" else "versión incluida en la app",
                style = MaterialTheme.typography.labelMedium,
                color = Palette.InkMuted,
            )
        }
        OutlinePill(
            text = "Actualizar",
            onClick = onUpdateEngine,
            compact = true,
            enabled = canUpdateEngine,
        )
    }
    if (engine.isUpdating) {
        Spacer(Modifier.height(14.dp))
        EmberBar(
            progress = null,
            modifier = Modifier.fillMaxWidth(),
        )
    } else if (engine.message != null) {
        Spacer(Modifier.height(12.dp))
        Text(
            text = engine.message,
            style = MaterialTheme.typography.labelMedium,
            color = if (engine.failed) Palette.Danger else Palette.Leaf,
        )
    }
}

@Composable
private fun AccountsCardContent(
    loginPlatforms: Set<Platform>,
    activeSessions: Set<Platform>,
    onSignIn: (Platform) -> Unit,
    onSignOut: (Platform) -> Unit,
) {
    Text(
        text = "Cuentas",
        style = MaterialTheme.typography.titleMedium,
        color = Palette.Ink,
    )
    Spacer(Modifier.height(6.dp))
    Text(
        text = "Inicia sesión solo si un sitio lo pide. La sesión se guarda en este teléfono y solo se usa cuando el contenido no es público.",
        style = MaterialTheme.typography.labelMedium,
        color = Palette.InkMuted,
    )
    Spacer(Modifier.height(10.dp))
    Platform.entries.filter { it in loginPlatforms }.forEach { platform ->
        AccountRow(
            platform = platform,
            signedIn = platform in activeSessions,
            onSignIn = { onSignIn(platform) },
            onSignOut = { onSignOut(platform) },
        )
    }
}

@Composable
private fun AccountRow(
    platform: Platform,
    signedIn: Boolean,
    onSignIn: () -> Unit,
    onSignOut: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(platform.tone.copy(alpha = 0.10f)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = platform.label.take(1),
                style = MaterialTheme.typography.titleSmall,
                color = platform.tone,
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = platform.label,
                style = MaterialTheme.typography.titleSmall,
                color = Palette.Ink,
            )
            Text(
                text = if (signedIn) "Sesión iniciada" else "Sin sesión",
                style = MaterialTheme.typography.labelMedium,
                color = if (signedIn) Palette.Leaf else Palette.InkMuted,
            )
        }
        if (signedIn) {
            OutlinePill(
                text = "Salir",
                onClick = onSignOut,
                compact = true,
            )
        } else {
            GlowButton(
                text = "Entrar",
                onClick = onSignIn,
                compact = true,
            )
        }
    }
}

@Composable
private fun AboutCardContent() {
    Text(
        text = "Sobre las descargas",
        style = MaterialTheme.typography.titleMedium,
        color = Palette.Ink,
    )
    Spacer(Modifier.height(10.dp))
    Text(
        text = "Funciona con Instagram, Facebook, TikTok, YouTube, X, Reddit, Pinterest y muchos sitios más. De un link con varias publicaciones se guardan hasta 20 archivos. Los directos y el contenido con DRM no se pueden bajar.",
        style = MaterialTheme.typography.labelMedium,
        color = Palette.InkMuted,
    )
    Spacer(Modifier.height(10.dp))
    Text(
        text = "Todo queda en la galería, en la carpeta tikdown, separado por sitio. Descarga solo contenido tuyo o que tengas permiso para guardar.",
        style = MaterialTheme.typography.labelMedium,
        color = Palette.InkMuted,
    )
}

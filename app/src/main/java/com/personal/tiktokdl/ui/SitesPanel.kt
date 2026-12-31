package com.personal.tiktokdl.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.personal.tiktokdl.ui.components.BottomPanel
import com.personal.tiktokdl.ui.theme.Palette

@Composable
fun SitesPanel(
    visible: Boolean,
    onDismiss: () -> Unit,
) {
    BottomPanel(
        visible = visible,
        onDismiss = onDismiss,
    ) {
        Text(
            text = "Sitios",
            style = MaterialTheme.typography.titleLarge,
            color = Palette.Ink,
        )
        Spacer(Modifier.height(16.dp))
        Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
            SiteGroup(
                dotColor = Palette.Leaf,
                title = "Sin cuenta",
                sites = "Instagram · Facebook · TikTok · YouTube · X · Pinterest · SoundCloud · Twitch · Bluesky · Streamable",
            )
            SiteGroup(
                dotColor = Palette.Violet,
                title = "Con tu cuenta",
                sites = "Reddit · Vimeo · historias de Instagram · contenido privado o con límite de edad",
            )
            SiteGroup(
                dotColor = Palette.Rose,
                title = "No disponible",
                sites = "Threads · Snapchat · Dailymotion · Tumblr · directos · contenido con DRM · publicaciones de Facebook o X solo con fotos · carruseles de fotos de TikTok",
            )
        }
        Spacer(Modifier.height(18.dp))
        Text(
            text = "¿Otro sitio? Pega el link e inténtalo: la app reconoce muchos más.",
            style = MaterialTheme.typography.labelMedium,
            color = Palette.Ink,
        )
    }
}

@Composable
private fun SiteGroup(
    dotColor: Color,
    title: String,
    sites: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(dotColor),
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = Palette.Ink,
            )
        }
        Text(
            text = sites,
            style = MaterialTheme.typography.labelMedium,
            color = Palette.InkMuted,
        )
    }
}

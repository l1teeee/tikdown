package com.personal.tiktokdl.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.personal.tiktokdl.data.LibraryItem
import com.personal.tiktokdl.domain.displayTitle
import com.personal.tiktokdl.ui.components.BottomPanel
import com.personal.tiktokdl.ui.components.GlowButton
import com.personal.tiktokdl.ui.components.OutlinePill
import com.personal.tiktokdl.ui.theme.Palette

private val DangerGlow = Color(0xFFFF8A93)

@Composable
fun DeletePanel(
    item: LibraryItem?,
    onConfirm: (LibraryItem) -> Unit,
    onDismiss: () -> Unit,
) {
    var rememberedItem by remember { mutableStateOf(item) }
    if (item != null) {
        rememberedItem = item
    }

    BottomPanel(
        visible = item != null,
        onDismiss = onDismiss,
    ) {
        val target = rememberedItem ?: return@BottomPanel
        Text(
            text = "¿Borrar este archivo?",
            style = MaterialTheme.typography.titleLarge,
            color = Palette.Ink,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = displayTitle(target.fileName),
            style = MaterialTheme.typography.bodyMedium,
            color = Palette.InkMuted,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(20.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinePill(
                text = "Cancelar",
                onClick = onDismiss,
                modifier = Modifier.weight(1f),
            )
            GlowButton(
                text = "Borrar",
                onClick = { onConfirm(target) },
                modifier = Modifier.weight(1f),
                color = Palette.Danger,
                glow = DangerGlow,
            )
        }
    }
}

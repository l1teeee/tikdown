package com.personal.tiktokdl.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.personal.tiktokdl.ui.theme.Palette

enum class StatusTone { Info, Success, Error }

@Composable
fun StatusLine(
    text: String,
    progress: Float?,
    tone: StatusTone,
    modifier: Modifier = Modifier,
) {
    val textColor = when (tone) {
        StatusTone.Info -> Palette.TextPrimary
        StatusTone.Success -> Palette.Lime
        StatusTone.Error -> Palette.Pink
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = textColor,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        if (progress != null) {
            val indicatorModifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
            if (progress < 0f) {
                LinearProgressIndicator(
                    modifier = indicatorModifier,
                    color = Palette.Lime,
                    trackColor = Palette.Outline,
                    strokeCap = StrokeCap.Round,
                )
            } else {
                LinearProgressIndicator(
                    progress = { progress.coerceIn(0f, 1f) },
                    modifier = indicatorModifier,
                    color = Palette.Lime,
                    trackColor = Palette.Outline,
                    strokeCap = StrokeCap.Round,
                )
            }
        }
    }
}

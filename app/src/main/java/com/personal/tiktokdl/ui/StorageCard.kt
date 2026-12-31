package com.personal.tiktokdl.ui

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.onVisibilityChanged
import androidx.compose.ui.unit.dp
import com.personal.tiktokdl.data.StorageSpace
import com.personal.tiktokdl.domain.formatSize
import com.personal.tiktokdl.ui.components.EmberBar
import com.personal.tiktokdl.ui.components.Glyphs
import com.personal.tiktokdl.ui.theme.Motion
import com.personal.tiktokdl.ui.theme.Palette
import com.personal.tiktokdl.ui.theme.Radii
import com.personal.tiktokdl.ui.theme.rememberReduceMotion
import kotlin.math.roundToInt

internal fun filesLabel(count: Int): String =
    if (count == 1) "1 archivo" else "$count archivos"

@Composable
fun StorageCard(
    space: StorageSpace,
    appBytes: Long,
    fileCount: Int,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = rememberReduceMotion()
    var revealed by rememberSaveable { mutableStateOf(false) }
    val target = if (revealed) space.usedFraction.coerceIn(0f, 1f) else 0f
    val spec: AnimationSpec<Float> = remember(reduceMotion) {
        if (reduceMotion) snap() else tween(durationMillis = 900, easing = Motion.Emphasized)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .onVisibilityChanged(minFractionVisible = 0.1f) { visible ->
                if (visible) revealed = true
            }
            .clip(RoundedCornerShape(Radii.Card))
            .background(Palette.Card)
            .padding(20.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Glyphs.Drive,
                contentDescription = null,
                tint = Palette.Ink,
                modifier = Modifier.size(24.dp),
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = "Espacio en el teléfono",
                style = MaterialTheme.typography.titleMedium,
                color = Palette.Ink,
                modifier = Modifier.weight(1f),
            )
            PercentLabel(
                fraction = target,
                animationSpec = spec,
            )
        }
        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "${formatSize(space.usedBytes)} de ${formatSize(space.totalBytes)}",
                style = MaterialTheme.typography.labelMedium,
                color = Palette.InkMuted,
            )
            Text(
                text = "Libres ${formatSize(space.freeBytes)}",
                style = MaterialTheme.typography.labelMedium,
                color = Palette.InkMuted,
            )
        }
        Spacer(Modifier.height(10.dp))
        EmberBar(
            progress = target,
            modifier = Modifier.fillMaxWidth(),
            height = 6.dp,
            glint = false,
            animationSpec = spec,
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = "tikdown ocupa ${formatSize(appBytes)} en ${filesLabel(fileCount)}",
            style = MaterialTheme.typography.labelMedium,
            color = Palette.InkMuted,
        )
    }
}

@Composable
private fun PercentLabel(
    fraction: Float,
    animationSpec: AnimationSpec<Float>,
) {
    val animated = animateFloatAsState(
        targetValue = fraction,
        animationSpec = animationSpec,
        label = "storagePercent",
    )
    val percent by remember(animated) {
        derivedStateOf { (animated.value * 100f).roundToInt() }
    }
    Text(
        text = "$percent%",
        style = MaterialTheme.typography.labelLarge,
        color = Palette.InkMuted,
    )
}

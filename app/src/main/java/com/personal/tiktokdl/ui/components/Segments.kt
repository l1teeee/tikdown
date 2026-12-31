package com.personal.tiktokdl.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.personal.tiktokdl.ui.theme.Palette
import com.personal.tiktokdl.ui.theme.Pill
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.sin

@Composable
fun Segments(
    labels: List<String>,
    selectedIndex: Int,
    position: () -> Float,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 56.dp,
    track: Color = Palette.Card,
    thumb: Color = Palette.Fill,
    raisedThumb: Boolean = false,
) {
    if (labels.isEmpty()) return
    val maxIndex = (labels.size - 1).toFloat()
    val shadowColor = Color.Black.copy(alpha = 0.25f)

    Box(
        modifier = modifier
            .height(height)
            .clip(Pill)
            .background(track)
            .padding(5.dp),
    ) {
        val thumbModifier = Modifier
            .fillMaxWidth(1f / labels.size)
            .fillMaxHeight()
            .graphicsLayer {
                val pos = position().coerceIn(0f, maxIndex)
                val fraction = pos - floor(pos)
                translationX = pos * size.width
                scaleX = 1f + 0.10f * sin(PI.toFloat() * fraction)
            }
            .let { base ->
                if (raisedThumb) {
                    base.shadow(
                        elevation = 4.dp,
                        shape = Pill,
                        ambientColor = shadowColor,
                        spotColor = shadowColor,
                    )
                } else {
                    base
                }
            }
            .background(thumb, Pill)

        Box(modifier = thumbModifier)

        Row(modifier = Modifier.fillMaxSize()) {
            labels.forEachIndexed { index, label ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .selectable(
                            selected = index == selectedIndex,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Tab,
                            onClick = { onSelect(index) },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        color = Palette.Ink,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

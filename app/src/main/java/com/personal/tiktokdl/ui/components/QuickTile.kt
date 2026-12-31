package com.personal.tiktokdl.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.personal.tiktokdl.ui.theme.Motion
import com.personal.tiktokdl.ui.theme.Palette
import com.personal.tiktokdl.ui.theme.Radii
import com.personal.tiktokdl.ui.theme.rememberReduceMotion

enum class TileTone(
    val wash: Color,
    val soft: Color,
    val deep: Color,
) {
    LEAF(Palette.LeafWash, Palette.LeafSoft, Palette.Leaf),
    VIOLET(Palette.VioletWash, Palette.VioletSoft, Palette.Violet),
    SUN(Palette.SunWash, Palette.SunSoft, Palette.Sun),
    ROSE(Palette.RoseWash, Palette.RoseSoft, Palette.Rose),
}

private data class HalftoneDot(val center: Offset, val radius: Float)

@Composable
fun QuickTile(
    title: String,
    glyph: ImageVector,
    tone: TileTone,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val reduceMotion = rememberReduceMotion()
    val press = animateFloatAsState(
        targetValue = if (pressed && !reduceMotion) 1f else 0f,
        animationSpec = Motion.lively(),
        label = "quickTilePress",
    )
    val squircleShape = RoundedCornerShape(16.dp)

    Box(
        modifier = modifier
            .height(132.dp)
            .graphicsLayer {
                val s = lerp(1f, 0.97f, press.value)
                scaleX = s
                scaleY = s
            }
            .clip(RoundedCornerShape(Radii.Item))
            .background(Palette.Card)
            .tileBackdrop(tone)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .graphicsLayer {
                        val p = press.value
                        translationY = -4.dp.toPx() * p
                        rotationZ = -6f * p
                    }
                    .clip(squircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(tone.soft, tone.deep),
                            start = Offset.Zero,
                            end = Offset.Infinite,
                        ),
                    )
                    .border(1.5.dp, Color.White.copy(alpha = 0.35f), squircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = glyph,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp),
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = Palette.Ink,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
    }
}

private fun Modifier.tileBackdrop(tone: TileTone): Modifier = drawWithCache {
    val washHeight = size.height * 0.62f
    val washBrush = Brush.verticalGradient(
        colors = listOf(tone.wash, Palette.Card),
        startY = 0f,
        endY = washHeight,
    )
    val dotColor = tone.soft.copy(alpha = 0.55f)
    val spacing = 9.dp.toPx()
    val maxRadius = 1.9.dp.toPx()
    val width = size.width
    val cutoffY = size.height * 0.58f
    val dots = buildList {
        if (cutoffY > 0f && spacing > 0f) {
            var row = 0
            var y = spacing * 0.5f
            while (y < cutoffY) {
                val radius = maxRadius * (1f - y / cutoffY)
                if (radius > 0.2f) {
                    var x = if (row % 2 == 1) spacing * 0.5f else 0f
                    while (x <= width) {
                        add(HalftoneDot(Offset(x, y), radius))
                        x += spacing
                    }
                }
                row++
                y += spacing
            }
        }
    }
    onDrawBehind {
        drawRect(brush = washBrush, size = Size(size.width, washHeight))
        for (dot in dots) {
            drawCircle(color = dotColor, radius = dot.radius, center = dot.center)
        }
    }
}

package com.personal.tiktokdl.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.personal.tiktokdl.ui.theme.Motion
import com.personal.tiktokdl.ui.theme.Palette
import com.personal.tiktokdl.ui.theme.Pill
import com.personal.tiktokdl.ui.theme.rememberReduceMotion
import com.personal.tiktokdl.ui.theme.softClick

private val PILL_HEIGHT = 54.dp
private val PILL_COMPACT_HEIGHT = 34.dp
private val PILL_PADDING = 24.dp
private val PILL_COMPACT_PADDING = 16.dp
private val PILL_ICON_SIZE = 18.dp
private val PILL_ICON_GAP = 8.dp

@Composable
fun GlowButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    color: Color = Palette.Night,
    glow: Color = Palette.Glow,
    icon: (@Composable () -> Unit)? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val reduceMotion = rememberReduceMotion()
    val press = animateFloatAsState(
        targetValue = if (pressed && !reduceMotion) 1f else 0f,
        animationSpec = Motion.lively(),
        label = "glowPress",
    )
    val height = if (compact) PILL_COMPACT_HEIGHT else PILL_HEIGHT
    val horizontalPadding = if (compact) PILL_COMPACT_PADDING else PILL_PADDING
    val textStyle = if (compact) {
        MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.W500)
    } else {
        MaterialTheme.typography.labelLarge
    }

    Row(
        modifier = modifier
            .height(height)
            .graphicsLayer {
                val s = 1f - 0.035f * press.value
                scaleX = s
                scaleY = s
            }
            .clip(Pill)
            .drawBehind { drawGlowBackground(color = color, glow = glow, press = press.value) }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = horizontalPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        CompositionLocalProvider(LocalContentColor provides Color.White) {
            if (icon != null) {
                Box(
                    modifier = Modifier.size(PILL_ICON_SIZE),
                    contentAlignment = Alignment.Center,
                ) {
                    icon()
                }
                Spacer(Modifier.width(PILL_ICON_GAP))
            }
            Text(
                text = text,
                style = textStyle,
                color = Color.White,
                maxLines = 1,
            )
        }
    }
}

private fun DrawScope.drawGlowBackground(
    color: Color,
    glow: Color,
    press: Float,
) {
    val center = Offset(size.width / 2f, size.height * (1.28f - 0.20f * press))
    val radiusX = size.width * 0.62f
    drawRect(color)
    if (radiusX > 0f) {
        scale(scaleX = 1f, scaleY = size.height * 0.92f / radiusX, pivot = center) {
            drawCircle(
                brush = Brush.radialGradient(listOf(glow, Color.Transparent), center, radiusX),
                radius = radiusX,
                center = center,
            )
        }
    }
}

@Composable
fun OutlinePill(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    enabled: Boolean = true,
    glyph: ImageVector? = null,
) {
    val height = if (compact) PILL_COMPACT_HEIGHT else PILL_HEIGHT
    val horizontalPadding = if (compact) PILL_COMPACT_PADDING else PILL_PADDING
    val textStyle = if (compact) {
        MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.W500)
    } else {
        MaterialTheme.typography.labelLarge
    }

    Row(
        modifier = modifier
            .height(height)
            .graphicsLayer { alpha = if (enabled) 1f else 0.4f }
            .softClick(onClick = onClick, enabled = enabled)
            .clip(Pill)
            .background(Palette.Card)
            .border(1.dp, Palette.Hairline, Pill)
            .padding(horizontal = horizontalPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (glyph != null) {
            Icon(
                imageVector = glyph,
                contentDescription = null,
                tint = Palette.Ink,
                modifier = Modifier.size(PILL_ICON_SIZE),
            )
            Spacer(Modifier.width(PILL_ICON_GAP))
        }
        Text(
            text = text,
            style = textStyle,
            color = Palette.Ink,
            maxLines = 1,
        )
    }
}

@Composable
fun IconDisc(
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .size(52.dp)
            .softClick(onClick = onClick, pressedScale = 0.92f)
            .clip(CircleShape)
            .background(Palette.Card)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
        content = content,
    )
}

@Composable
fun GlyphButton(
    glyph: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = Palette.InkMuted,
) {
    Box(
        modifier = modifier
            .size(40.dp)
            .softClick(onClick = onClick, pressedScale = 0.85f),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = glyph,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(PILL_ICON_SIZE),
        )
    }
}

@Composable
fun MenuButton(
    openness: () -> Float,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    IconDisc(
        onClick = onClick,
        contentDescription = contentDescription,
        modifier = modifier,
    ) {
        Canvas(modifier = Modifier.size(24.dp)) {
            drawMenuGlyph(openness().coerceIn(0f, 1f))
        }
    }
}

private fun DrawScope.drawMenuGlyph(openness: Float) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val halfLength = 19.dp.toPx() / 2f
    val stroke = 2.dp.toPx()
    val gap = 6.2.dp.toPx()

    val topY = lerp(cy - gap, cy, openness)
    rotate(degrees = 45f * openness, pivot = Offset(cx, topY)) {
        drawLine(
            color = Palette.Ink,
            start = Offset(cx - halfLength, topY),
            end = Offset(cx + halfLength, topY),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }

    val midHalf = halfLength * (1f - openness)
    if (midHalf > 0.5f) {
        drawLine(
            color = Palette.Ink.copy(alpha = 1f - openness),
            start = Offset(cx - midHalf, cy),
            end = Offset(cx + midHalf, cy),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }

    val bottomY = lerp(cy + gap, cy, openness)
    rotate(degrees = -45f * openness, pivot = Offset(cx, bottomY)) {
        drawLine(
            color = Palette.Ink,
            start = Offset(cx - halfLength, bottomY),
            end = Offset(cx + halfLength, bottomY),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
}

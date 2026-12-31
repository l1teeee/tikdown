package com.personal.tiktokdl.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.layout.onVisibilityChanged
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.personal.tiktokdl.ui.theme.Motion
import com.personal.tiktokdl.ui.theme.Palette
import com.personal.tiktokdl.ui.theme.rememberReduceMotion
import kotlin.math.PI
import kotlin.math.sin

private val EmberHighlight = Color(0xFFFF9A4D)
private val GlintWidth = 36.dp
private const val LOOP_MS = 1500
private const val MODE_BLEND_MS = 450

@Composable
fun EmberBar(
    progress: Float?,
    modifier: Modifier = Modifier,
    height: Dp = 5.dp,
    glint: Boolean = true,
    animationSpec: AnimationSpec<Float> = Motion.gentle(),
) {
    val reduceMotion = rememberReduceMotion()
    var onScreen by remember { mutableStateOf(false) }
    val loop = remember { Animatable(if (reduceMotion) 0.5f else 0f) }
    val determinate = animateFloatAsState(
        targetValue = (progress ?: 0f).coerceIn(0f, 1f),
        animationSpec = if (reduceMotion) snap() else animationSpec,
        label = "emberProgress",
    )
    val mode = remember { Animatable(if (progress == null) 0f else 1f) }
    val barClip = remember { Path() }
    val needsLoop = onScreen && !reduceMotion && (progress == null || (glint && progress > 0f))

    // Pager keeps off-screen pages composed, so pause the frame loop while hidden.
    LaunchedEffect(needsLoop, reduceMotion) {
        if (reduceMotion) {
            loop.snapTo(0.5f)
            return@LaunchedEffect
        }
        if (!needsLoop) return@LaunchedEffect
        while (true) {
            loop.snapTo(0f)
            loop.animateTo(1f, tween(LOOP_MS, easing = LinearEasing))
        }
    }

    LaunchedEffect(progress != null, reduceMotion) {
        val target = if (progress != null) 1f else 0f
        if (reduceMotion) {
            mode.snapTo(target)
        } else {
            mode.animateTo(target, tween(MODE_BLEND_MS))
        }
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .onVisibilityChanged(minFractionVisible = 0.1f) { onScreen = it },
    ) {
        drawEmberBar(
            loop = loop.value,
            determinate = determinate.value,
            mode = mode.value,
            glint = glint,
            reduceMotion = reduceMotion,
            barClip = barClip,
        )
    }
}

private fun DrawScope.drawEmberBar(
    loop: Float,
    determinate: Float,
    mode: Float,
    glint: Boolean,
    reduceMotion: Boolean,
    barClip: Path,
) {
    if (size.width <= 0f || size.height <= 0f) return
    val radius = size.height / 2f
    val corner = CornerRadius(radius, radius)

    drawRoundRect(color = Palette.Track, cornerRadius = corner)

    val indStart = lerp(-0.35f, 1f, FastOutSlowInEasing.transform(loop))
    val indLength = 0.35f * (1f + 0.4f * sin(PI.toFloat() * loop))
    val indEnd = indStart + indLength

    val start = lerp(indStart, 0f, mode).coerceIn(0f, 1f)
    val end = lerp(indEnd, determinate, mode).coerceIn(0f, 1f)
    val startPx = start * size.width
    val endPx = end * size.width
    val fillWidth = endPx - startPx
    if (fillWidth <= 0f) return

    barClip.reset()
    barClip.addRoundRect(RoundRect(0f, 0f, size.width, size.height, corner))
    clipPath(barClip) {
        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(Palette.EmberDeep, Palette.Ember, EmberHighlight),
                startX = startPx,
                endX = endPx,
            ),
            topLeft = Offset(startPx, 0f),
            size = Size(fillWidth, size.height),
            cornerRadius = corner,
        )

        val glintPx = GlintWidth.toPx()
        if (glint && !reduceMotion && mode > 0.01f && fillWidth > glintPx) {
            val glintCenter = lerp(startPx - glintPx / 2f, endPx + glintPx / 2f, loop)
            val glintLeft = glintCenter - glintPx / 2f
            val glintRight = glintCenter + glintPx / 2f
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = 0.5f * mode),
                        Color.Transparent,
                    ),
                    startX = glintLeft,
                    endX = glintRight,
                ),
                topLeft = Offset(startPx, 0f),
                size = Size(fillWidth, size.height),
            )
        }
    }
}

package com.personal.tiktokdl.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import com.personal.tiktokdl.ui.theme.Motion
import com.personal.tiktokdl.ui.theme.Palette
import com.personal.tiktokdl.ui.theme.rememberReduceMotion
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin

private val DOT_SPACING = 13.dp
private val MAX_DOT_RADIUS = 3.1.dp
private val MIN_DOT_RADIUS = 0.4.dp

@Composable
fun HalftoneField(
    active: Boolean,
    progress: Float?,
    drift: () -> Float,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = rememberReduceMotion()
    val phase = remember { mutableFloatStateOf(0f) }
    val speed = remember { mutableFloatStateOf(if (reduceMotion) 0f else 2.4f) }
    val front = remember { Animatable(0f) }
    val tint = remember { Animatable(0f) }
    var wasActive by remember { mutableStateOf(false) }
    val currentProgress = rememberUpdatedState(progress)

    LaunchedEffect(active, reduceMotion) {
        if (reduceMotion) {
            speed.floatValue = 0f
            return@LaunchedEffect
        }
        val target = if (active) 1.6f else 0f
        var lastNanos = 0L
        while (active || speed.floatValue >= 0.01f) {
            withFrameNanos { now ->
                if (lastNanos != 0L) {
                    val dt = ((now - lastNanos) / 1_000_000_000f).coerceAtMost(0.05f)
                    val nextSpeed = speed.floatValue + (target - speed.floatValue) * dt * 1.8f
                    speed.floatValue = nextSpeed
                    phase.floatValue += nextSpeed * dt
                }
                lastNanos = now
            }
        }
        speed.floatValue = 0f
    }

    LaunchedEffect(active, reduceMotion) {
        if (active) {
            wasActive = true
            front.snapTo(0f)
            launch {
                if (reduceMotion) tint.snapTo(1f) else tint.animateTo(1f, tween(600))
            }
            // Launch each animateTo without cancelling the collector so the spring keeps its velocity across updates.
            snapshotFlow { (currentProgress.value ?: 0f).coerceIn(0f, 1f) }.collect { target ->
                launch {
                    if (reduceMotion) front.snapTo(target) else front.animateTo(target, Motion.gentle())
                }
            }
        } else if (wasActive) {
            wasActive = false
            if (reduceMotion) {
                front.snapTo(1f)
                tint.snapTo(0f)
            } else {
                front.animateTo(1f, tween(500))
                tint.animateTo(0f, tween(900))
            }
        }
    }

    Canvas(modifier = modifier) {
        drawHalftoneDots(
            phase = phase.floatValue + drift(),
            front = front.value,
            tint = tint.value,
        )
    }
}

private fun DrawScope.drawHalftoneDots(
    phase: Float,
    front: Float,
    tint: Float,
) {
    if (size.width <= 0f || size.height <= 0f) return
    val spacing = DOT_SPACING.toPx()
    val maxRadius = MAX_DOT_RADIUS.toPx()
    val minRadius = MIN_DOT_RADIUS.toPx()
    val frontX = front * size.width
    val litColor = lerp(Palette.Mint, Palette.EmberSoft, tint)
    val crestSpread = 3f * spacing

    var row = 0
    var y = spacing * 0.5f
    while (y < size.height) {
        val fade = (1f - y / size.height).pow(1.3f)
        val v = y / spacing
        var x = if (row % 2 == 1) spacing * 0.5f else 0f
        while (x <= size.width) {
            val u = x / spacing
            val wave = 0.5f + 0.5f * sin(u * 0.42f + v * 0.55f - phase) * cos(u * 0.17f + phase * 0.5f)
            val crest = tint * exp(-((x - frontX) / crestSpread).pow(2))
            val radius = maxRadius * fade * (0.40f + 0.60f * wave) * (1f + 0.55f * crest)
            if (radius >= minRadius) {
                val color = if (x <= frontX) litColor else Palette.Mint
                drawCircle(color = color, radius = radius, center = Offset(x, y))
            }
            x += spacing
        }
        row++
        y += spacing
    }
}

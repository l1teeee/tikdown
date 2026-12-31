package com.personal.tiktokdl.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.onVisibilityChanged
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.personal.tiktokdl.ui.theme.Palette
import com.personal.tiktokdl.ui.theme.rememberReduceMotion
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin

private const val WELL_LOOP_MS = 2600

private data class RingSpec(val radius: Dp, val dots: Int, val alpha: Float)

private val WellRings = listOf(
    RingSpec(54.dp, 24, 1f),
    RingSpec(70.dp, 30, 0.75f),
    RingSpec(86.dp, 36, 0.5f),
    RingSpec(102.dp, 42, 0.3f),
)

@Composable
fun EmptyWell(
    title: String,
    hint: String,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = rememberReduceMotion()
    var onScreen by remember { mutableStateOf(false) }
    val loop = remember { Animatable(0f) }
    val trayPath = remember { Path() }
    val fillPath = remember { Path() }
    val arrowPath = remember { Path() }
    val measure = remember { PathMeasure() }

    LaunchedEffect(onScreen, reduceMotion) {
        if (reduceMotion) {
            loop.snapTo(0f)
            return@LaunchedEffect
        }
        if (!onScreen) return@LaunchedEffect
        while (true) {
            loop.snapTo(0f)
            loop.animateTo(1f, tween(WELL_LOOP_MS, easing = LinearEasing))
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(216.dp)
                .onVisibilityChanged(minFractionVisible = 0.1f) { onScreen = it },
        ) {
            val l = loop.value
            drawWellRings(loop = l, reduceMotion = reduceMotion)

            val elapsedMs = l * WELL_LOOP_MS
            val markT = if (reduceMotion || elapsedMs > MARK_CYCLE_MS) {
                MARK_REST
            } else {
                elapsedMs / MARK_CYCLE_MS
            }
            val markSize = 64.dp.toPx()
            val origin = Offset(
                (size.width - markSize) / 2f,
                (size.height - markSize) / 2f,
            )
            drawLivingMark(
                pose = markPoseAt(markT, ignoreLeave = true),
                origin = origin,
                sizePx = markSize,
                arrowColor = Palette.Ink,
                trayColor = Palette.Ember,
                trayPath = trayPath,
                fillPath = fillPath,
                arrowPath = arrowPath,
                measure = measure,
            )
        }

        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = Palette.Ink,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = hint,
            style = MaterialTheme.typography.labelMedium,
            color = Palette.InkMuted,
            textAlign = TextAlign.Center,
        )
    }
}

private fun DrawScope.drawWellRings(loop: Float, reduceMotion: Boolean) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val baseDotRadius = 1.6.dp.toPx()
    val twoPi = 2f * PI.toFloat()

    WellRings.forEachIndexed { index, ring ->
        val pulse = if (reduceMotion) {
            0f
        } else {
            exp(-((loop - 0.22f - index * 0.07f) / 0.05f).pow(2))
        }
        val radiusPx = ring.radius.toPx()
        val dotRadius = baseDotRadius * (1f + 1.2f * pulse)
        val dotColor = lerp(Palette.Mint, Palette.Ember, pulse).copy(alpha = ring.alpha)
        val step = twoPi / ring.dots
        for (dot in 0 until ring.dots) {
            val angle = dot * step
            drawCircle(
                color = dotColor,
                radius = dotRadius,
                center = Offset(cx + cos(angle) * radiusPx, cy + sin(angle) * radiusPx),
            )
        }
    }
}

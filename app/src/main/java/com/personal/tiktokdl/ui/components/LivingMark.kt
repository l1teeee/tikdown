package com.personal.tiktokdl.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onVisibilityChanged
import com.personal.tiktokdl.ui.theme.Motion
import com.personal.tiktokdl.ui.theme.Palette
import com.personal.tiktokdl.ui.theme.rememberReduceMotion
import kotlin.math.PI
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

private const val LANDING = 0.34f
private const val LEAVE_START = 0.82f
internal const val MARK_REST = 0.70f
internal const val MARK_CYCLE_MS = 1500

internal data class MarkPose(
    val arrowY: Float,
    val arrowAlpha: Float,
    val flex: Float,
)

internal fun markPoseAt(t: Float): MarkPose = markPoseAt(t, ignoreLeave = false)

internal fun markPoseAt(t: Float, ignoreLeave: Boolean): MarkPose {
    val fall = (t / LANDING).coerceIn(0f, 1f)
    val settle = ((t - LANDING) / (MARK_REST - LANDING)).coerceIn(0f, 1f)
    val leave = if (ignoreLeave) 0f else ((t - LEAVE_START) / (1f - LEAVE_START)).coerceIn(0f, 1f)
    val flex = 3f * sin(settle * 2f * PI.toFloat()) * (1f - settle).pow(2)
    val arrowY = -10f * (1f - fall * fall) + flex + 2.5f * leave
    val arrowAlpha = (fall * 2.5f).coerceAtMost(1f) * (1f - leave)
    return MarkPose(arrowY = arrowY, arrowAlpha = arrowAlpha, flex = flex)
}

@Composable
fun LivingMark(
    active: Boolean,
    modifier: Modifier = Modifier,
    progress: Float? = null,
    arrowColor: Color = Palette.Ink,
    trayColor: Color = Palette.Ember,
    trackColor: Color = Palette.Track,
) {
    val reduceMotion = rememberReduceMotion()
    var onScreen by remember { mutableStateOf(false) }
    val cycle = remember { Animatable(MARK_REST) }
    val fill = animateFloatAsState(
        targetValue = progress?.coerceIn(0f, 1f) ?: 1f,
        animationSpec = if (reduceMotion) snap() else Motion.gentle(),
        label = "livingMarkFill",
    )
    val trayPath = remember { Path() }
    val fillPath = remember { Path() }
    val arrowPath = remember { Path() }
    val measure = remember { PathMeasure() }

    LaunchedEffect(active, onScreen, reduceMotion) {
        if (reduceMotion) {
            cycle.snapTo(MARK_REST)
            return@LaunchedEffect
        }
        if (!onScreen) return@LaunchedEffect
        if (active) {
            while (true) {
                cycle.runToAtCycleSpeed(1f)
                cycle.snapTo(0f)
            }
        } else {
            if (cycle.value > LEAVE_START) {
                cycle.runToAtCycleSpeed(1f)
                cycle.snapTo(0f)
            }
            if (cycle.value < MARK_REST) {
                cycle.runToAtCycleSpeed(MARK_REST)
            } else if (cycle.value > MARK_REST) {
                cycle.snapTo(MARK_REST)
            }
        }
    }

    Canvas(
        modifier = modifier.onVisibilityChanged(minFractionVisible = 0.1f) { onScreen = it },
    ) {
        val side = size.minDimension
        val origin = Offset((size.width - side) / 2f, (size.height - side) / 2f)
        drawLivingMark(
            pose = markPoseAt(cycle.value),
            origin = origin,
            sizePx = side,
            arrowColor = arrowColor,
            trayColor = trayColor,
            trackColor = trackColor,
            fill = if (progress == null) null else fill.value,
            trayPath = trayPath,
            fillPath = fillPath,
            arrowPath = arrowPath,
            measure = measure,
        )
    }
}

private suspend fun Animatable<Float, *>.runToAtCycleSpeed(target: Float) {
    val distance = (target - value).coerceAtLeast(0f)
    if (distance <= 0f) return
    val durationMs = (distance * MARK_CYCLE_MS).roundToInt().coerceAtLeast(1)
    animateTo(target, tween(durationMs, easing = LinearEasing))
}

internal fun DrawScope.drawLivingMark(
    pose: MarkPose,
    origin: Offset,
    sizePx: Float,
    arrowColor: Color,
    trayColor: Color,
    trackColor: Color = Palette.Track,
    fill: Float? = null,
    trayPath: Path,
    fillPath: Path,
    arrowPath: Path,
    measure: PathMeasure,
) {
    val unit = sizePx / 24f
    val stroke = Stroke(
        width = 2.9f * unit,
        cap = StrokeCap.Round,
        join = StrokeJoin.Round,
    )

    if (pose.arrowAlpha > 0.001f) {
        val arrowTint = arrowColor.copy(alpha = arrowColor.alpha * pose.arrowAlpha)
        val dy = pose.arrowY
        arrowPath.reset()
        arrowPath.moveTo(origin.x + 12f * unit, origin.y + (4.4f + dy) * unit)
        arrowPath.lineTo(origin.x + 12f * unit, origin.y + (15.4f + dy) * unit)
        arrowPath.moveTo(origin.x + 6.9f * unit, origin.y + (10.7f + dy) * unit)
        arrowPath.lineTo(origin.x + 12f * unit, origin.y + (15.8f + dy) * unit)
        arrowPath.lineTo(origin.x + 17.1f * unit, origin.y + (10.7f + dy) * unit)
        drawPath(path = arrowPath, color = arrowTint, style = stroke)
    }

    trayPath.reset()
    trayPath.moveTo(origin.x + 4.2f * unit, origin.y + 20.2f * unit)
    trayPath.quadraticTo(
        origin.x + 12f * unit,
        origin.y + (20.2f + 2f * pose.flex) * unit,
        origin.x + 19.8f * unit,
        origin.y + 20.2f * unit,
    )

    if (fill == null) {
        drawPath(path = trayPath, color = trayColor, style = stroke)
    } else {
        drawPath(path = trayPath, color = trackColor, style = stroke)
        val clampedFill = fill.coerceIn(0f, 1f)
        if (clampedFill > 0f) {
            measure.setPath(trayPath, forceClosed = false)
            fillPath.reset()
            measure.getSegment(
                startDistance = 0f,
                stopDistance = measure.length * clampedFill,
                destination = fillPath,
                startWithMoveTo = true,
            )
            drawPath(path = fillPath, color = trayColor, style = stroke)
        }
    }
}

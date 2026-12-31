package com.personal.tiktokdl.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.personal.tiktokdl.ui.theme.Motion
import com.personal.tiktokdl.ui.theme.Palette
import com.personal.tiktokdl.ui.theme.rememberReduceMotion
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun DoneCheck(
    animated: Boolean,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = rememberReduceMotion()
    val play = animated && !reduceMotion
    val circleScale = remember { Animatable(if (play) 0f else 1f) }
    val checkProgress = remember { Animatable(if (play) 0f else 1f) }
    val fullPath = remember { Path() }
    val drawnPath = remember { Path() }
    val measure = remember { PathMeasure() }

    LaunchedEffect(play) {
        if (!play) {
            circleScale.snapTo(1f)
            checkProgress.snapTo(1f)
            return@LaunchedEffect
        }
        launch { circleScale.animateTo(1f, Motion.lively()) }
        delay(120)
        checkProgress.animateTo(1f, tween(320))
    }

    Canvas(modifier = modifier.size(24.dp)) {
        drawDoneCheck(
            circleScale = circleScale.value,
            checkProgress = checkProgress.value,
            fullPath = fullPath,
            drawnPath = drawnPath,
            measure = measure,
        )
    }
}

private fun DrawScope.drawDoneCheck(
    circleScale: Float,
    checkProgress: Float,
    fullPath: Path,
    drawnPath: Path,
    measure: PathMeasure,
) {
    val side = size.minDimension
    val unit = side / 24f
    val circleRadius = (side / 2f) * circleScale
    if (circleRadius > 0f) {
        drawCircle(color = Palette.LeafWash, radius = circleRadius)
    }
    if (checkProgress <= 0f) return

    fullPath.reset()
    fullPath.moveTo(7.4f * unit, 12.4f * unit)
    fullPath.lineTo(10.7f * unit, 15.6f * unit)
    fullPath.lineTo(16.8f * unit, 9f * unit)

    measure.setPath(fullPath, forceClosed = false)
    drawnPath.reset()
    measure.getSegment(
        startDistance = 0f,
        stopDistance = measure.length * checkProgress.coerceIn(0f, 1f),
        destination = drawnPath,
        startWithMoveTo = true,
    )
    drawPath(
        path = drawnPath,
        color = Palette.Leaf,
        style = Stroke(
            width = 2.2f * unit,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        ),
    )
}

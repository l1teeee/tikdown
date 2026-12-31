package com.personal.tiktokdl.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.personal.tiktokdl.ui.components.BottomPanel
import com.personal.tiktokdl.ui.components.Glyphs
import com.personal.tiktokdl.ui.components.LivingMark
import com.personal.tiktokdl.ui.theme.Motion
import com.personal.tiktokdl.ui.theme.Palette
import com.personal.tiktokdl.ui.theme.Pill
import com.personal.tiktokdl.ui.theme.rememberReduceMotion
import kotlin.math.PI
import kotlin.math.sin

private val STEPS = listOf(
    "Toca Compartir en el video",
    "Elige tikdown en la lista",
    "Listo: queda en tu galería",
)

private fun part(t: Float, from: Float, to: Float): Float =
    ((t - from) / (to - from)).coerceIn(0f, 1f)

private fun overshoot(p: Float): Float {
    if (p <= 0f) return 0f
    if (p >= 1f) return 1f
    val inv = p - 1f
    return 1f + inv * inv * (2.7f * inv + 1.7f)
}

@Composable
fun HowToPanel(
    visible: Boolean,
    onDismiss: () -> Unit,
) {
    BottomPanel(
        visible = visible,
        onDismiss = onDismiss,
    ) {
        HowToContent()
    }
}

@Composable
private fun HowToContent() {
    val reduceMotion = rememberReduceMotion()
    val tState: State<Float> = if (reduceMotion) {
        remember { mutableFloatStateOf(2.85f) }
    } else {
        val transition = rememberInfiniteTransition(label = "howTo")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 3f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 6600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "howToT",
        )
    }
    val currentStep by remember(tState) {
        derivedStateOf { tState.value.toInt().coerceIn(0, STEPS.lastIndex) }
    }

    Text(
        text = "Cómo descargar",
        style = MaterialTheme.typography.titleLarge,
        color = Palette.Ink,
    )
    Spacer(Modifier.height(14.dp))
    HowToStage(t = { tState.value })
    Spacer(Modifier.height(16.dp))
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        STEPS.forEachIndexed { index, label ->
            StepRow(
                number = index + 1,
                text = label,
                active = index == currentStep,
            )
        }
    }
    Spacer(Modifier.height(14.dp))
    Text(
        text = "También puedes copiar el link y pegarlo en Inicio.",
        style = MaterialTheme.typography.labelMedium,
        color = Palette.InkMuted,
    )
}

@Composable
private fun StepRow(
    number: Int,
    text: String,
    active: Boolean,
) {
    val circleColor = animateColorAsState(
        targetValue = if (active) Palette.Night else Palette.Fill,
        animationSpec = tween(300),
        label = "stepCircle",
    )
    val numberColor by animateColorAsState(
        targetValue = if (active) Color.White else Palette.InkMuted,
        animationSpec = tween(300),
        label = "stepNumber",
    )
    val textColor by animateColorAsState(
        targetValue = if (active) Palette.Ink else Palette.InkMuted,
        animationSpec = tween(300),
        label = "stepText",
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .drawBehind { drawCircle(color = circleColor.value) },
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = number.toString(),
                style = MaterialTheme.typography.labelMedium,
                color = numberColor,
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
            color = textColor,
        )
    }
}

@Composable
private fun HowToStage(t: () -> Float) {
    val trayPath = remember { Path() }
    val checkPath = remember { Path() }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(196.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Palette.LeafWash),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = 1f - part(t(), 2.92f, 3f) },
            contentAlignment = Alignment.Center,
        ) {
            // Tray
            Canvas(modifier = Modifier.fillMaxSize()) {
                val now = t()
                val grow = part(now, 2.05f, 2.25f)
                if (grow > 0f) {
                    val bend = sin(part(now, 2.5f, 2.78f) * PI).toFloat()
                    val halfW = 60.dp.toPx() * grow
                    val cx = size.width / 2f
                    val cy = size.height / 2f + 74.dp.toPx()
                    val bendPx = 7.dp.toPx() * bend
                    trayPath.reset()
                    trayPath.moveTo(cx - halfW, cy)
                    // Quadratic control offset is 2x the desired midpoint deflection.
                    trayPath.quadraticTo(cx, cy + bendPx * 2f, cx + halfW, cy)
                    drawPath(
                        path = trayPath,
                        color = Palette.Ember,
                        style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round),
                    )
                }
            }

            // Post
            Box(
                modifier = Modifier
                    .graphicsLayer {
                        val now = t()
                        val enter = part(now, 0f, 0.2f)
                        val dropRaw = part(now, 2.15f, 2.5f)
                        val drop = dropRaw * dropRaw
                        val bend = sin(part(now, 2.5f, 2.78f) * PI).toFloat()
                        val s = (0.9f + 0.1f * enter) * (1f - 0.54f * drop)
                        alpha = enter
                        scaleX = s
                        scaleY = s
                        translationY = (-6f + 51f * drop + 7f * bend).dp.toPx()
                    }
                    .size(width = 92.dp, height = 116.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.linearGradient(listOf(Palette.SunSoft, Palette.Rose))),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Glyphs.Play,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp),
                )
            }

            // Share button
            Box(
                modifier = Modifier
                    .graphicsLayer {
                        val now = t()
                        val enter = part(now, 0.22f, 0.45f)
                        val dip = sin(part(now, 0.58f, 0.76f) * PI).toFloat()
                        val s = enter * (1f - 0.16f * dip)
                        scaleX = s
                        scaleY = s
                        alpha = 1f - part(now, 2f, 2.15f)
                        translationX = 46.dp.toPx()
                        translationY = 44.dp.toPx()
                    }
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Palette.Night),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Glyphs.Share,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp),
                )
            }

            // Row tikdown
            Row(
                modifier = Modifier
                    .graphicsLayer {
                        val now = t()
                        val slide = Motion.Emphasized.transform(part(now, 1.05f, 1.35f))
                        val dip = sin(part(now, 1.58f, 1.76f) * PI).toFloat()
                        val s = 1f - 0.06f * dip
                        scaleX = s
                        scaleY = s
                        alpha = 1f - part(now, 2f, 2.15f)
                        translationY = (130f - 68f * slide).dp.toPx()
                    }
                    .size(width = 136.dp, height = 44.dp)
                    .clip(Pill)
                    .background(Palette.Card),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LivingMark(
                    active = false,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "tikdown",
                    style = MaterialTheme.typography.labelLarge,
                    color = Palette.Ink,
                )
            }

            // Tap ring
            Box(
                modifier = Modifier
                    .graphicsLayer {
                        val now = t()
                        when {
                            now in 0.6f..0.95f -> {
                                val p = part(now, 0.6f, 0.95f)
                                val s = 0.4f + p
                                scaleX = s
                                scaleY = s
                                alpha = 1f - p
                                translationX = 46.dp.toPx()
                                translationY = 44.dp.toPx()
                            }
                            now in 1.6f..1.95f -> {
                                val p = part(now, 1.6f, 1.95f)
                                val s = 0.4f + p
                                scaleX = s
                                scaleY = s
                                alpha = 1f - p
                                translationX = 0f
                                translationY = 62.dp.toPx()
                            }
                            else -> {
                                alpha = 0f
                            }
                        }
                    }
                    .size(56.dp)
                    .border(width = 3.dp, color = Palette.Ember, shape = CircleShape),
            )

            // Check badge
            Box(
                modifier = Modifier
                    .graphicsLayer {
                        val s = overshoot(part(t(), 2.6f, 2.8f))
                        scaleX = s
                        scaleY = s
                        translationX = 24.dp.toPx()
                        translationY = 20.dp.toPx()
                    }
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Palette.Leaf),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.size(14.dp)) {
                    checkPath.reset()
                    checkPath.moveTo(size.width * 0.16f, size.height * 0.54f)
                    checkPath.lineTo(size.width * 0.42f, size.height * 0.80f)
                    checkPath.lineTo(size.width * 0.86f, size.height * 0.24f)
                    drawPath(
                        path = checkPath,
                        color = Color.White,
                        style = Stroke(
                            width = 2.5.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round,
                        ),
                    )
                }
            }
        }
    }
}

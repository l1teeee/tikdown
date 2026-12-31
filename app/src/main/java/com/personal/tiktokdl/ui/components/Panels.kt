package com.personal.tiktokdl.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.personal.tiktokdl.ui.theme.Motion
import com.personal.tiktokdl.ui.theme.Palette
import com.personal.tiktokdl.ui.theme.Pill
import com.personal.tiktokdl.ui.theme.Radii
import com.personal.tiktokdl.ui.theme.rememberReduceMotion
import kotlinx.coroutines.launch
import kotlin.math.hypot

private const val SCRIM_MS = 220
private const val PANEL_EXIT_MS = 240
private val DISMISS_DISTANCE = 110.dp
private val DISMISS_VELOCITY = 1200.dp

@Composable
fun BottomPanel(
    visible: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    BackHandler(enabled = visible, onBack = onDismiss)

    val reduceMotion = rememberReduceMotion()
    val scope = rememberCoroutineScope()
    var mounted by remember { mutableStateOf(visible) }
    val scrimAlpha = remember { Animatable(if (visible) 1f else 0f) }
    val slide = remember { Animatable(if (visible) 0f else 1f) }
    val dragOffset = remember { Animatable(0f) }

    LaunchedEffect(visible, reduceMotion) {
        if (visible) {
            mounted = true
            dragOffset.snapTo(0f)
            if (reduceMotion) {
                scrimAlpha.snapTo(1f)
                slide.snapTo(0f)
            } else {
                launch { scrimAlpha.animateTo(1f, tween(SCRIM_MS)) }
                slide.animateTo(0f, Motion.gentle())
            }
        } else if (mounted) {
            if (reduceMotion) {
                scrimAlpha.snapTo(0f)
                slide.snapTo(1f)
            } else {
                launch { scrimAlpha.animateTo(0f, tween(SCRIM_MS)) }
                slide.animateTo(1f, tween(PANEL_EXIT_MS, easing = Motion.Emphasized))
            }
            mounted = false
        }
    }

    if (!mounted) return

    Box(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = scrimAlpha.value }
                .background(Color.Black.copy(alpha = 0.32f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                ),
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .graphicsLayer {
                    translationY = size.height * slide.value + dragOffset.value
                }
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(10.dp)
                .clip(RoundedCornerShape(Radii.Sheet))
                .background(Palette.Card)
                .blockTouchesBelow(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(32.dp)
                    .pointerInput(onDismiss) {
                        val thresholdPx = DISMISS_DISTANCE.toPx()
                        val velocityPx = DISMISS_VELOCITY.toPx()
                        val tracker = VelocityTracker()
                        var totalDrag = 0f
                        detectVerticalDragGestures(
                            onDragStart = {
                                totalDrag = 0f
                                tracker.resetTracking()
                            },
                            onVerticalDrag = { change, dragAmount ->
                                change.consume()
                                totalDrag += dragAmount
                                tracker.addPosition(change.uptimeMillis, Offset(0f, totalDrag))
                                scope.launch {
                                    dragOffset.snapTo((dragOffset.value + dragAmount).coerceAtLeast(0f))
                                }
                            },
                            onDragEnd = {
                                val velocity = tracker.calculateVelocity().y
                                if (dragOffset.value > thresholdPx || velocity > velocityPx) {
                                    onDismiss()
                                } else {
                                    scope.launch { dragOffset.animateTo(0f, Motion.gentle()) }
                                }
                            },
                            onDragCancel = {
                                scope.launch { dragOffset.animateTo(0f, Motion.gentle()) }
                            },
                        )
                    },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 36.dp, height = 4.dp)
                        .background(Palette.Track, Pill),
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(start = 22.dp, end = 22.dp, bottom = 20.dp),
                content = content,
            )
        }
    }
}

@Composable
fun RevealPanel(
    fraction: () -> Float,
    origin: Offset,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val visible by remember { derivedStateOf { fraction() > 0f } }
    if (!visible) return

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                val f = fraction().coerceIn(0f, 1f)
                val startRadius = 26.dp.toPx()
                val endRadius = farthestCornerDistance(origin, size)
                clip = true
                shape = CircleRevealShape(origin, lerp(startRadius, endRadius, f))
            }
            .background(Palette.Canvas)
            .blockTouchesBelow(),
    ) {
        content()
    }
}

fun Modifier.fadingTop(height: Dp): Modifier = this
    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
    .drawWithContent {
        drawContent()
        val fadePx = height.toPx().coerceAtMost(size.height)
        if (fadePx > 0f) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, Color.Black),
                    startY = 0f,
                    endY = fadePx,
                ),
                size = Size(size.width, fadePx),
                blendMode = BlendMode.DstIn,
            )
        }
    }

// A pointer input node is enough to keep touches from reaching siblings below without breaking children's gestures.
private fun Modifier.blockTouchesBelow(): Modifier = pointerInput(Unit) {}

private fun farthestCornerDistance(origin: Offset, size: Size): Float = maxOf(
    hypot(origin.x, origin.y),
    hypot(size.width - origin.x, origin.y),
    hypot(origin.x, size.height - origin.y),
    hypot(size.width - origin.x, size.height - origin.y),
)

// Outline.Rounded clips on the GPU instead of falling back to generic path clipping.
private class CircleRevealShape(
    private val center: Offset,
    private val radius: Float,
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline = Outline.Rounded(
        RoundRect(
            left = center.x - radius,
            top = center.y - radius,
            right = center.x + radius,
            bottom = center.y + radius,
            cornerRadius = CornerRadius(radius, radius),
        ),
    )
}

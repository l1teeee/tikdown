package com.personal.tiktokdl.ui.theme

import android.animation.ValueAnimator
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

object Motion {
    val Emphasized: Easing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
    fun <T> gentle(): SpringSpec<T> = spring(dampingRatio = 0.9f, stiffness = 260f)
    fun <T> lively(): SpringSpec<T> = spring(dampingRatio = 0.62f, stiffness = 420f)
}

@Composable
fun rememberReduceMotion(): Boolean = remember { !ValueAnimator.areAnimatorsEnabled() }

fun Modifier.softClick(
    onClick: () -> Unit,
    enabled: Boolean = true,
    pressedScale: Float = 0.97f,
    onLongClick: (() -> Unit)? = null,
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val reduceMotion = rememberReduceMotion()
    val scale = animateFloatAsState(
        targetValue = if (pressed && !reduceMotion) pressedScale else 1f,
        animationSpec = Motion.lively(),
        label = "softClick",
    )
    this
        .graphicsLayer {
            val s = scale.value
            scaleX = s
            scaleY = s
        }
        .combinedClickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            role = Role.Button,
            onClick = onClick,
            onLongClick = onLongClick,
        )
}

fun Modifier.staggeredRise(progress: () -> Float, index: Int): Modifier = graphicsLayer {
    val p = Motion.Emphasized.transform(((progress() - index * 0.09f) / 0.55f).coerceIn(0f, 1f))
    alpha = p
    translationY = (1f - p) * 22.dp.toPx()
}

fun LazyItemScope.itemMotion(): Modifier = Modifier.animateItem(
    fadeInSpec = tween(260),
    placementSpec = Motion.gentle(),
    fadeOutSpec = tween(160),
)

package com.personal.tiktokdl.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.util.lerp
import com.personal.tiktokdl.domain.MediaKind
import com.personal.tiktokdl.ui.theme.Motion
import com.personal.tiktokdl.ui.theme.Radii
import com.personal.tiktokdl.ui.theme.rememberReduceMotion

private const val REVEAL_MS = 420

@Composable
fun MediaThumb(
    image: ImageBitmap?,
    kind: MediaKind,
    tone: Color,
    size: Dp,
    modifier: Modifier = Modifier,
    corner: Dp = Radii.Thumb,
    working: Boolean = false,
    showPlay: Boolean = false,
) {
    val reduceMotion = rememberReduceMotion()
    val hadInitialImage = remember { image != null }
    val hasImage = rememberUpdatedState(image != null)
    val reveal = remember { Animatable(if (hadInitialImage || reduceMotion) 1f else 0f) }
    val showPlaceholder by remember { derivedStateOf { !hasImage.value || reveal.value < 1f } }

    LaunchedEffect(image != null, reduceMotion) {
        if (image != null && reveal.value < 1f) {
            if (reduceMotion) {
                reveal.snapTo(1f)
            } else {
                reveal.animateTo(1f, tween(REVEAL_MS, easing = Motion.Emphasized))
            }
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(corner))
            .background(Color.White)
            .background(tone.copy(alpha = 0.10f)),
        contentAlignment = Alignment.Center,
    ) {
        if (showPlaceholder) {
            val placeholderSize = size * 0.42f
            if (kind == MediaKind.AUDIO) {
                Icon(
                    imageVector = Glyphs.Wave,
                    contentDescription = null,
                    tint = tone,
                    modifier = Modifier.size(placeholderSize),
                )
            } else {
                LivingMark(
                    active = working,
                    arrowColor = tone,
                    modifier = Modifier.size(placeholderSize),
                )
            }
        }

        if (image != null) {
            Image(
                bitmap = image,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val p = reveal.value
                        val scale = lerp(1.08f, 1f, p)
                        alpha = p
                        scaleX = scale
                        scaleY = scale
                    },
            )
        }

        if (showPlay) {
            val badgeSize = size * 0.34f
            Box(
                modifier = Modifier
                    .size(badgeSize)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.28f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Glyphs.Play,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(badgeSize * 0.5f),
                )
            }
        }
    }
}

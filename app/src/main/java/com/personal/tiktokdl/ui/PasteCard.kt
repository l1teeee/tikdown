package com.personal.tiktokdl.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.personal.tiktokdl.domain.DownloadFormat
import com.personal.tiktokdl.domain.Platform
import com.personal.tiktokdl.domain.extractMediaUrl
import com.personal.tiktokdl.domain.hostOf
import com.personal.tiktokdl.domain.platformOf
import com.personal.tiktokdl.ui.components.GlowButton
import com.personal.tiktokdl.ui.components.GlyphButton
import com.personal.tiktokdl.ui.components.Glyphs
import com.personal.tiktokdl.ui.components.LivingMark
import com.personal.tiktokdl.ui.components.OutlinePill
import com.personal.tiktokdl.ui.components.Segments
import com.personal.tiktokdl.ui.theme.Motion
import com.personal.tiktokdl.ui.theme.Palette
import com.personal.tiktokdl.ui.theme.Pill
import com.personal.tiktokdl.ui.theme.Radii
import kotlinx.coroutines.launch

@Composable
fun PasteCard(
    url: String,
    message: String?,
    format: DownloadFormat,
    working: Boolean,
    onUrlChange: (String) -> Unit,
    onPaste: () -> Unit,
    onClear: () -> Unit,
    onSubmit: () -> Unit,
    onSelectFormat: (DownloadFormat) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    val shake = remember { Animatable(0f) }

    val extracted = remember(url) { extractMediaUrl(url) }
    val detectedPlatform = remember(extracted) { extracted?.let(::platformOf) }
    val chipLabel = remember(extracted, detectedPlatform) {
        if (extracted == null || detectedPlatform == null) {
            null
        } else if (detectedPlatform == Platform.OTHER) {
            hostOf(extracted) ?: detectedPlatform.label
        } else {
            detectedPlatform.label
        }
    }

    val submit: () -> Unit = {
        if (extracted != null) {
            haptics.performHapticFeedback(HapticFeedbackType.Confirm)
            focusManager.clearFocus()
            onSubmit()
        } else {
            onSubmit()
            haptics.performHapticFeedback(HapticFeedbackType.Reject)
            scope.launch {
                shake.snapTo(0f)
                shake.animateTo(
                    targetValue = 0f,
                    animationSpec = keyframes {
                        durationMillis = 360
                        0f at 0
                        -7f at 72
                        6f at 144
                        -4f at 216
                        2f at 288
                        0f at 360
                    },
                )
            }
        }
    }

    val formatPosition = animateFloatAsState(
        targetValue = format.ordinal.toFloat(),
        animationSpec = Motion.gentle(),
        label = "formatPosition",
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radii.Card))
            .background(Palette.Card)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            UrlField(
                url = url,
                platform = detectedPlatform,
                chipLabel = chipLabel,
                shakeDp = { shake.value },
                onUrlChange = onUrlChange,
                onClear = onClear,
                onSubmit = submit,
            )
            ErrorMessage(message = message)
        }

        Segments(
            labels = listOf("Máxima", "720p", "MP3"),
            selectedIndex = format.ordinal,
            position = { formatPosition.value },
            onSelect = { onSelectFormat(DownloadFormat.entries[it]) },
            modifier = Modifier.fillMaxWidth(),
            height = 44.dp,
            track = Palette.Fill,
            thumb = Palette.Card,
            raisedThumb = true,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinePill(
                text = "Pegar link",
                onClick = onPaste,
                glyph = Glyphs.Copy,
                modifier = Modifier.weight(1f),
            )
            GlowButton(
                text = "Descargar",
                onClick = submit,
                icon = {
                    LivingMark(
                        active = working,
                        modifier = Modifier.size(18.dp),
                        arrowColor = Color.White,
                        trayColor = Palette.Ember,
                        trackColor = Color.White.copy(alpha = 0.25f),
                    )
                },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun UrlField(
    url: String,
    platform: Platform?,
    chipLabel: String?,
    shakeDp: () -> Float,
    onUrlChange: (String) -> Unit,
    onClear: () -> Unit,
    onSubmit: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val focusProgress = animateFloatAsState(
        targetValue = if (focused) 1f else 0f,
        animationSpec = Motion.gentle(),
        label = "urlFocus",
    )

    var lastChip by remember { mutableStateOf<Pair<Platform, String>?>(null) }
    if (platform != null && chipLabel != null) {
        lastChip = platform to chipLabel
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { translationX = shakeDp().dp.toPx() }
            .height(56.dp)
            .clip(Pill)
            .drawWithContent {
                drawContent()
                val stroke = 1.dp.toPx()
                val half = stroke / 2f
                val radius = (size.height - stroke) / 2f
                drawRoundRect(
                    color = lerp(Palette.Hairline, Palette.Ink, focusProgress.value),
                    topLeft = Offset(half, half),
                    size = Size(size.width - stroke, size.height - stroke),
                    cornerRadius = CornerRadius(radius, radius),
                    style = Stroke(width = stroke),
                )
            }
            .padding(start = 20.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (url.isEmpty()) {
                Text(
                    text = "Pega aquí tu link",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Palette.InkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            BasicTextField(
                value = url,
                onValueChange = onUrlChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = Palette.Ink),
                cursorBrush = SolidColor(Palette.Ember),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Uri,
                    imeAction = ImeAction.Go,
                ),
                keyboardActions = KeyboardActions(onGo = { onSubmit() }),
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { focused = it.isFocused },
            )
        }

        AnimatedVisibility(
            visible = platform != null && chipLabel != null,
            enter = scaleIn(initialScale = 0.6f, animationSpec = Motion.lively()) + fadeIn(tween(160)),
            exit = scaleOut(targetScale = 0.6f, animationSpec = tween(140)) + fadeOut(tween(140)),
        ) {
            val (chipPlatform, label) = lastChip ?: return@AnimatedVisibility
            val tone = chipPlatform.tone
            Box(
                modifier = Modifier
                    .padding(start = 6.dp)
                    .height(30.dp)
                    .clip(Pill)
                    .background(tone.copy(alpha = 0.10f))
                    .padding(horizontal = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = tone,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        if (url.isNotEmpty()) {
            GlyphButton(
                glyph = Glyphs.Close,
                contentDescription = "Limpiar",
                onClick = onClear,
            )
        }
    }
}

@Composable
private fun ErrorMessage(message: String?) {
    var lastMessage by remember { mutableStateOf<String?>(null) }
    if (message != null) {
        lastMessage = message
    }
    AnimatedVisibility(
        visible = message != null,
        enter = expandVertically(Motion.gentle()) + fadeIn(tween(180)),
        exit = shrinkVertically(Motion.gentle()) + fadeOut(tween(140)),
    ) {
        val text = lastMessage ?: return@AnimatedVisibility
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = Palette.Danger,
            modifier = Modifier.padding(start = 20.dp, top = 8.dp),
        )
    }
}

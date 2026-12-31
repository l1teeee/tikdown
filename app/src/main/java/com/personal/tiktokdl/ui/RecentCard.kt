package com.personal.tiktokdl.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.personal.tiktokdl.data.LibraryItem
import com.personal.tiktokdl.data.MediaTask
import com.personal.tiktokdl.data.TaskSource
import com.personal.tiktokdl.data.TaskStatus
import com.personal.tiktokdl.domain.DownloadFormat
import com.personal.tiktokdl.domain.FailureReason
import com.personal.tiktokdl.domain.MediaKind
import com.personal.tiktokdl.domain.displayTitle
import com.personal.tiktokdl.domain.formatSize
import com.personal.tiktokdl.domain.mediaSubtitle
import com.personal.tiktokdl.ui.components.DoneCheck
import com.personal.tiktokdl.ui.components.EmberBar
import com.personal.tiktokdl.ui.components.GlowButton
import com.personal.tiktokdl.ui.components.GlyphButton
import com.personal.tiktokdl.ui.components.Glyphs
import com.personal.tiktokdl.ui.components.MediaThumb
import com.personal.tiktokdl.ui.components.OutlinePill
import com.personal.tiktokdl.ui.theme.Motion
import com.personal.tiktokdl.ui.theme.Palette
import com.personal.tiktokdl.ui.theme.Radii
import com.personal.tiktokdl.ui.theme.softClick
import kotlin.math.roundToInt

class TaskActions(
    val onCancel: (Long) -> Unit,
    val onRetry: (Long) -> Unit,
    val onSignIn: (MediaTask) -> Unit,
    val onDismiss: (Long) -> Unit,
)

private enum class RecentPhase { WORKING, DONE, FAILED }

@Composable
fun RecentTaskCard(
    task: MediaTask,
    item: LibraryItem?,
    thumbnails: ThumbnailSource,
    canSignIn: Boolean,
    actions: TaskActions,
    onOpen: (LibraryItem) -> Unit,
    onOpenAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val status = task.status
    val phase = when (status) {
        TaskStatus.Queued, is TaskStatus.Running, TaskStatus.Saving -> RecentPhase.WORKING
        is TaskStatus.Saved -> RecentPhase.DONE
        is TaskStatus.Failed -> RecentPhase.FAILED
    }

    val thumbUri = when (val source = task.source) {
        is TaskSource.Conversion -> source.item.uri
        is TaskSource.Link -> item?.uri
    }
    val loadedThumb = rememberThumbnail(thumbnails, thumbUri, 68.dp)
    val previewThumb = remember(task.preview?.thumbnail) {
        task.preview?.thumbnail?.asImageBitmap()
    }
    val kind = when {
        item != null -> item.kind
        task.source is TaskSource.Conversion -> MediaKind.AUDIO
        (task.source as? TaskSource.Link)?.format == DownloadFormat.AUDIO -> MediaKind.AUDIO
        else -> MediaKind.VIDEO
    }

    val rawPercent = (status as? TaskStatus.Running)?.percent
    val animatedPercent = animateFloatAsState(
        targetValue = rawPercent ?: 0f,
        animationSpec = Motion.gentle(),
        label = "taskPercent",
    )

    val saved = status as? TaskStatus.Saved
    val multiple = saved != null && saved.fileNames.size > 1
    val cardClick: (() -> Unit)? = when {
        phase != RecentPhase.DONE -> null
        multiple -> onOpenAll
        item != null -> { { onOpen(item) } }
        else -> null
    }

    RecentCardLayout(
        title = taskCardTitle(task),
        thumbnail = loadedThumb ?: previewThumb,
        kind = kind,
        tone = task.platform.tone,
        phase = phase,
        onClick = cardClick,
        slot = {
            when (status) {
                TaskStatus.Queued, is TaskStatus.Running -> GlyphButton(
                    glyph = Glyphs.Close,
                    contentDescription = "Cancelar",
                    onClick = { actions.onCancel(task.id) },
                )
                TaskStatus.Saving -> Unit
                is TaskStatus.Saved -> DoneCheck(animated = true)
                is TaskStatus.Failed -> GlyphButton(
                    glyph = Glyphs.Close,
                    contentDescription = "Descartar",
                    onClick = { actions.onDismiss(task.id) },
                )
            }
        },
        body = { targetPhase ->
            when (targetPhase) {
                RecentPhase.WORKING -> WorkingBody(
                    task = task,
                    hasPercent = rawPercent != null,
                    percent = { animatedPercent.value },
                )
                RecentPhase.DONE -> DoneTaskBody(
                    task = task,
                    item = item,
                    onOpen = onOpen,
                    onOpenAll = onOpenAll,
                )
                RecentPhase.FAILED -> FailedBody(
                    task = task,
                    canSignIn = canSignIn,
                    actions = actions,
                )
            }
        },
        modifier = modifier,
    )
}

@Composable
fun RecentItemCard(
    item: LibraryItem,
    thumbnails: ThumbnailSource,
    onOpen: (LibraryItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val thumb = rememberThumbnail(thumbnails, item.uri, 68.dp)
    RecentCardLayout(
        title = displayTitle(item.fileName),
        thumbnail = thumb,
        kind = item.kind,
        tone = item.platform.tone,
        phase = RecentPhase.DONE,
        onClick = { onOpen(item) },
        slot = { DoneCheck(animated = false) },
        body = {
            DoneDetailsRow(
                firstLine = mediaSubtitle(item.kind, item.width, item.height, item.durationMs),
                secondLine = "${formatSize(item.sizeBytes)} · ${item.platform.label}",
                actionLabel = if (item.kind == MediaKind.AUDIO) "Oír" else "Ver",
                onAction = { onOpen(item) },
            )
        },
        modifier = modifier,
    )
}

@Composable
private fun RecentCardLayout(
    title: String,
    thumbnail: ImageBitmap?,
    kind: MediaKind,
    tone: Color,
    phase: RecentPhase,
    onClick: (() -> Unit)?,
    slot: @Composable () -> Unit,
    body: @Composable (RecentPhase) -> Unit,
    modifier: Modifier = Modifier,
) {
    val baseModifier = modifier
        .fillMaxWidth()
        .let { if (onClick != null) it.softClick(onClick = onClick) else it }
        .clip(RoundedCornerShape(Radii.Item))
        .background(Palette.Card)
        .padding(10.dp)

    Row(
        modifier = baseModifier,
        verticalAlignment = Alignment.Top,
    ) {
        Box(modifier = Modifier.size(68.dp)) {
            MediaThumb(
                image = thumbnail,
                kind = kind,
                tone = tone,
                size = 68.dp,
                working = phase == RecentPhase.WORKING,
                showPlay = phase == RecentPhase.DONE && kind == MediaKind.VIDEO,
            )
            if (phase == RecentPhase.FAILED) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(Palette.Danger),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Glyphs.Alert,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }

        Spacer(Modifier.width(12.dp))

        Box(modifier = Modifier.weight(1f)) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = Palette.Ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp, end = 32.dp),
                )
                AnimatedContent(
                    targetState = phase,
                    transitionSpec = {
                        val enter = fadeIn(tween(durationMillis = 260, delayMillis = 90))
                        val exit = fadeOut(tween(durationMillis = 120))
                        (enter togetherWith exit).using(SizeTransform(clip = false) { _, _ -> Motion.gentle() })
                    },
                    label = "recentBody",
                ) { targetPhase ->
                    body(targetPhase)
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 8.dp, y = (-8).dp)
                    .size(40.dp),
                contentAlignment = Alignment.Center,
            ) {
                slot()
            }
        }
    }
}

@Composable
private fun WorkingBody(
    task: MediaTask,
    hasPercent: Boolean,
    percent: () -> Float,
) {
    val barProgress = when (val status = task.status) {
        TaskStatus.Queued -> 0f
        is TaskStatus.Running -> status.percent?.let { (it / 100f).coerceIn(0f, 1f) }
        TaskStatus.Saving -> 1f
        is TaskStatus.Saved, is TaskStatus.Failed -> 1f
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Spacer(Modifier.height(10.dp))
        EmberBar(progress = barProgress, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        if (hasPercent) {
            AnimatedPercentText(percent = percent)
        } else {
            Text(
                text = taskStatusText(task),
                style = MaterialTheme.typography.labelMedium,
                color = Palette.InkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun AnimatedPercentText(percent: () -> Float) {
    val rounded by remember(percent) {
        derivedStateOf { percent().roundToInt() }
    }
    Text(
        text = "$rounded% completado",
        style = MaterialTheme.typography.labelMedium,
        color = Palette.InkMuted,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun DoneTaskBody(
    task: MediaTask,
    item: LibraryItem?,
    onOpen: (LibraryItem) -> Unit,
    onOpenAll: () -> Unit,
) {
    val saved = task.status as? TaskStatus.Saved
    val multiple = saved != null && saved.fileNames.size > 1
    val hasFailed = saved != null && saved.failedCount > 0

    when {
        multiple -> DoneDetailsRow(
            firstLine = taskStatusText(task),
            secondLine = task.platform.label,
            actionLabel = "Ver",
            onAction = onOpenAll,
        )
        item != null -> DoneDetailsRow(
            firstLine = if (hasFailed) {
                taskStatusText(task)
            } else {
                mediaSubtitle(item.kind, item.width, item.height, item.durationMs)
            },
            secondLine = "${formatSize(item.sizeBytes)} · ${item.platform.label}",
            actionLabel = if (item.kind == MediaKind.AUDIO) "Oír" else "Ver",
            onAction = { onOpen(item) },
        )
        else -> {
            Text(
                text = taskStatusText(task),
                style = MaterialTheme.typography.labelMedium,
                color = Palette.InkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 6.dp),
            )
        }
    }
}

@Composable
private fun DoneDetailsRow(
    firstLine: String,
    secondLine: String,
    actionLabel: String,
    onAction: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = firstLine,
                style = MaterialTheme.typography.labelMedium,
                color = Palette.InkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = secondLine,
                style = MaterialTheme.typography.labelMedium,
                color = Palette.InkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        GlowButton(
            text = actionLabel,
            onClick = onAction,
            compact = true,
        )
    }
}

@Composable
private fun FailedBody(
    task: MediaTask,
    canSignIn: Boolean,
    actions: TaskActions,
) {
    val failed = task.status as? TaskStatus.Failed
    val canRetry = failed != null &&
        failed.reason != FailureReason.DRM &&
        failed.reason != FailureReason.NO_AUDIO

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
    ) {
        Text(
            text = taskStatusText(task),
            style = MaterialTheme.typography.labelMedium,
            color = Palette.InkMuted,
            maxLines = 5,
            overflow = TextOverflow.Ellipsis,
        )
        if (canSignIn || canRetry) {
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (canSignIn) {
                    GlowButton(
                        text = "Iniciar sesión",
                        onClick = { actions.onSignIn(task) },
                        compact = true,
                    )
                }
                if (canRetry) {
                    OutlinePill(
                        text = "Reintentar",
                        onClick = { actions.onRetry(task.id) },
                        compact = true,
                    )
                }
            }
        }
    }
}

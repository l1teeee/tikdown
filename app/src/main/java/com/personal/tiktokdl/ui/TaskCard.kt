package com.personal.tiktokdl.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.personal.tiktokdl.data.MediaTask
import com.personal.tiktokdl.data.TaskSource
import com.personal.tiktokdl.data.TaskStatus
import com.personal.tiktokdl.domain.FailureReason
import com.personal.tiktokdl.ui.components.StatusLine
import com.personal.tiktokdl.ui.components.StatusTone
import com.personal.tiktokdl.ui.theme.Palette
import com.personal.tiktokdl.ui.theme.Radii

class TaskActions(
    val onCancel: (Long) -> Unit,
    val onRetry: (Long) -> Unit,
    val onSignIn: (MediaTask) -> Unit,
    val onDismiss: (Long) -> Unit,
)

@Composable
fun TaskCard(
    task: MediaTask,
    canSignIn: Boolean,
    actions: TaskActions,
    modifier: Modifier = Modifier,
) {
    val status = task.status
    val progress = when (status) {
        is TaskStatus.Running -> if (task.source is TaskSource.Link && status.percent != null) {
            status.percent / 100f
        } else {
            -1f
        }
        TaskStatus.Saving -> -1f
        TaskStatus.Queued, is TaskStatus.Saved, is TaskStatus.Failed -> null
    }
    val tone = when (status) {
        is TaskStatus.Saved -> StatusTone.Success
        is TaskStatus.Failed -> StatusTone.Error
        TaskStatus.Queued, is TaskStatus.Running, TaskStatus.Saving -> StatusTone.Info
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(color = Palette.Surface, shape = RoundedCornerShape(Radii.Row))
            .padding(start = 16.dp, end = 8.dp, top = 6.dp, bottom = 14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = taskTitle(task),
                style = MaterialTheme.typography.labelMedium,
                color = Palette.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            when (status) {
                TaskStatus.Queued, is TaskStatus.Running -> {
                    Text(
                        text = "Cancelar",
                        style = MaterialTheme.typography.labelMedium,
                        color = Palette.TextSecondary,
                        modifier = Modifier
                            .clickable { actions.onCancel(task.id) }
                            .padding(8.dp),
                    )
                }
                TaskStatus.Saving -> Unit
                is TaskStatus.Saved, is TaskStatus.Failed -> {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .clickable { actions.onDismiss(task.id) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Descartar",
                            tint = Palette.TextSecondary,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }
        StatusLine(
            text = taskStatusText(task),
            progress = progress,
            tone = tone,
            modifier = Modifier.padding(end = 8.dp),
        )
        if (status is TaskStatus.Failed) {
            val canRetry = status.reason != FailureReason.DRM && status.reason != FailureReason.NO_AUDIO
            if (canSignIn || canRetry) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (canSignIn) {
                        Text(
                            text = "Iniciar sesión",
                            style = MaterialTheme.typography.labelMedium,
                            color = Palette.Lime,
                            modifier = Modifier
                                .clickable { actions.onSignIn(task) }
                                .padding(vertical = 8.dp),
                        )
                    }
                    if (canRetry) {
                        Text(
                            text = "Reintentar",
                            style = MaterialTheme.typography.labelMedium,
                            color = Palette.Lime,
                            modifier = Modifier
                                .clickable { actions.onRetry(task.id) }
                                .padding(vertical = 8.dp),
                        )
                    }
                }
            }
        }
    }
}

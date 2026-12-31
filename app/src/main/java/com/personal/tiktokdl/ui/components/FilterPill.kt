package com.personal.tiktokdl.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.personal.tiktokdl.ui.theme.Motion
import com.personal.tiktokdl.ui.theme.Palette
import com.personal.tiktokdl.ui.theme.Pill
import com.personal.tiktokdl.ui.theme.rememberReduceMotion
import com.personal.tiktokdl.ui.theme.softClick

private const val COLOR_ANIM_MS = 250

@Composable
fun FilterPill(
    title: String,
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    val reduceMotion = rememberReduceMotion()
    val isFiltered = selectedIndex > 0 && selectedIndex in options.indices
    val displayLabel = if (isFiltered) options[selectedIndex] else title

    val activeProgress = animateFloatAsState(
        targetValue = if (isFiltered) 1f else 0f,
        animationSpec = if (reduceMotion) snap() else tween(COLOR_ANIM_MS),
        label = "filterActive",
    )
    val chevronRotation = animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = if (reduceMotion) snap() else Motion.gentle(),
        label = "filterChevron",
    )
    val chevronPainter = rememberVectorPainter(Glyphs.ChevronDown)
    val textStyle = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.W500)

    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .height(40.dp)
                .softClick(onClick = { expanded = true })
                .clip(Pill)
                .drawBehind {
                    drawRect(lerp(Palette.Card, Palette.Night, activeProgress.value))
                }
                .animateContentSize(Motion.gentle())
                .padding(start = 16.dp, end = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            BasicText(
                text = displayLabel,
                style = textStyle,
                color = { lerp(Palette.Ink, Color.White, activeProgress.value) },
                maxLines = 1,
            )
            Canvas(
                modifier = Modifier
                    .size(16.dp)
                    .graphicsLayer { rotationZ = chevronRotation.value },
            ) {
                with(chevronPainter) {
                    draw(
                        size = size,
                        colorFilter = ColorFilter.tint(
                            lerp(Palette.Ink, Color.White, activeProgress.value),
                        ),
                    )
                }
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            offset = DpOffset(0.dp, 8.dp),
            shape = RoundedCornerShape(20.dp),
            containerColor = Palette.Card,
            shadowElevation = 12.dp,
        ) {
            options.forEachIndexed { index, option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = option,
                            style = MaterialTheme.typography.labelLarge,
                            color = Palette.Ink,
                        )
                    },
                    trailingIcon = if (index == selectedIndex) {
                        {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .background(Palette.Ember, CircleShape),
                            )
                        }
                    } else {
                        null
                    },
                    onClick = {
                        expanded = false
                        onSelect(index)
                    },
                )
            }
        }
    }
}

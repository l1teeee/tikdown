package com.personal.tiktokdl.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

object Glyphs {
    val Copy: ImageVector by lazy {
        strokeGlyph(
            name = "Copy",
            paths = arrayOf(
                "M8 8V6.5A2.5 2.5 0 0 1 10.5 4H17.5A2.5 2.5 0 0 1 20 6.5V13.5A2.5 2.5 0 0 1 17.5 16H16",
                "M6.5 8H13.5A2.5 2.5 0 0 1 16 10.5V17.5A2.5 2.5 0 0 1 13.5 20H6.5A2.5 2.5 0 0 1 4 17.5V10.5A2.5 2.5 0 0 1 6.5 8Z",
            ),
        )
    }

    val Close: ImageVector by lazy {
        strokeGlyph(
            name = "Close",
            paths = arrayOf("M7 7L17 17", "M17 7L7 17"),
        )
    }

    val ChevronDown: ImageVector by lazy {
        strokeGlyph(
            name = "ChevronDown",
            paths = arrayOf("M7 10L12 15L17 10"),
        )
    }

    val Drive: ImageVector by lazy {
        strokeGlyph(
            name = "Drive",
            paths = arrayOf(
                "M4.2 14.2L6.4 6.9A2.4 2.4 0 0 1 8.7 5.2H15.3A2.4 2.4 0 0 1 17.6 6.9L19.8 14.2",
                "M6.4 13.2H17.6A2.4 2.4 0 0 1 20 15.6V16.6A2.4 2.4 0 0 1 17.6 19H6.4A2.4 2.4 0 0 1 4 16.6V15.6A2.4 2.4 0 0 1 6.4 13.2Z",
                "M13.2 16.1H13.21",
                "M16.4 16.1H16.41",
            ),
        )
    }

    val More: ImageVector by lazy {
        strokeGlyph(
            name = "More",
            strokeWidth = 2.6f,
            paths = arrayOf("M12 5.6H12.01", "M12 12H12.01", "M12 18.4H12.01"),
        )
    }

    val Play: ImageVector by lazy {
        filledGlyph(
            name = "Play",
            path = "M8.5 6.9V17.1C8.5 18.3 9.8 19 10.8 18.4L18.8 13.3C19.7 12.7 19.7 11.3 18.8 10.7L10.8 5.6C9.8 5 8.5 5.7 8.5 6.9Z",
        )
    }

    val User: ImageVector by lazy {
        strokeGlyph(
            name = "User",
            paths = arrayOf(
                "M12 11.6A3.6 3.6 0 1 0 12 4.4A3.6 3.6 0 0 0 12 11.6Z",
                "M4.9 19.6C5.6 16.5 8.4 14.7 12 14.7C15.6 14.7 18.4 16.5 19.1 19.6",
            ),
        )
    }

    val Globe: ImageVector by lazy {
        strokeGlyph(
            name = "Globe",
            paths = arrayOf(
                "M12 20.2A8.2 8.2 0 1 0 12 3.8A8.2 8.2 0 0 0 12 20.2Z",
                "M4 12H20",
                "M12 3.8C14.3 6.1 15.4 8.9 15.4 12C15.4 15.1 14.3 17.9 12 20.2C9.7 17.9 8.6 15.1 8.6 12C8.6 8.9 9.7 6.1 12 3.8Z",
            ),
        )
    }

    val Wave: ImageVector by lazy {
        strokeGlyph(
            name = "Wave",
            paths = arrayOf(
                "M4.8 10.6V13.4",
                "M8.4 7.6V16.4",
                "M12 4.8V19.2",
                "M15.6 8.4V15.6",
                "M19.2 10.6V13.4",
            ),
        )
    }

    val Help: ImageVector by lazy {
        strokeGlyph(
            name = "Help",
            paths = arrayOf(
                "M12 20.4A8.4 8.4 0 1 0 12 3.6A8.4 8.4 0 0 0 12 20.4Z",
                "M9.6 9.7A2.5 2.5 0 1 1 13 12C12.3 12.3 12 12.8 12 13.6",
                "M12 16.6H12.01",
            ),
        )
    }

    val Alert: ImageVector by lazy {
        strokeGlyph(
            name = "Alert",
            strokeWidth = 2.4f,
            paths = arrayOf("M12 6.4V13.2", "M12 17.4H12.01"),
        )
    }

    val Share: ImageVector by lazy {
        strokeGlyph(
            name = "Share",
            paths = arrayOf(
                "M12 14.5V4.5",
                "M8 8.2L12 4.2L16 8.2",
                "M5 13V17.5A2.5 2.5 0 0 0 7.5 20H16.5A2.5 2.5 0 0 0 19 17.5V13",
            ),
        )
    }

    private fun strokeGlyph(
        name: String,
        strokeWidth: Float = 1.8f,
        vararg paths: String,
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        val brush = SolidColor(Color.Black)
        for (path in paths) {
            addPath(
                pathData = addPathNodes(path),
                stroke = brush,
                strokeLineWidth = strokeWidth,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
        }
    }.build()

    private fun filledGlyph(name: String, path: String): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        addPath(
            pathData = addPathNodes(path),
            fill = SolidColor(Color.Black),
        )
    }.build()
}

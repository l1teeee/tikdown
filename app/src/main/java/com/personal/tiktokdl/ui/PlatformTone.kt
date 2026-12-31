package com.personal.tiktokdl.ui

import androidx.compose.ui.graphics.Color
import com.personal.tiktokdl.domain.Platform

val Platform.tone: Color
    get() = when (this) {
        Platform.TIKTOK -> Color(0xFF111111)
        Platform.INSTAGRAM -> Color(0xFFE1306C)
        Platform.FACEBOOK -> Color(0xFF1877F2)
        Platform.YOUTUBE -> Color(0xFFFF0033)
        Platform.X -> Color(0xFF0F1419)
        Platform.REDDIT -> Color(0xFFFF4500)
        Platform.PINTEREST -> Color(0xFFE60023)
        Platform.VIMEO -> Color(0xFF1187B8)
        Platform.TWITCH -> Color(0xFF9146FF)
        Platform.SOUNDCLOUD -> Color(0xFFFF5500)
        Platform.OTHER -> Color(0xFF5B6470)
    }

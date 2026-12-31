package com.personal.tiktokdl.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.personal.tiktokdl.R

private val Geist = FontFamily(
    Font(R.font.geist, FontWeight.W400),
    Font(R.font.geist, FontWeight.W500),
    Font(R.font.geist, FontWeight.W600),
)

private val AppTypography = Typography(
    headlineSmall = TextStyle(
        fontFamily = Geist,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        fontWeight = FontWeight.W600,
        letterSpacing = (-0.6).sp,
    ),
    titleLarge = TextStyle(
        fontFamily = Geist,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        fontWeight = FontWeight.W500,
        letterSpacing = (-0.35).sp,
    ),
    titleMedium = TextStyle(
        fontFamily = Geist,
        fontSize = 16.sp,
        lineHeight = 21.sp,
        fontWeight = FontWeight.W500,
        letterSpacing = (-0.2).sp,
    ),
    titleSmall = TextStyle(
        fontFamily = Geist,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.W500,
        letterSpacing = (-0.15).sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = Geist,
        fontSize = 15.sp,
        lineHeight = 21.sp,
        fontWeight = FontWeight.W400,
        letterSpacing = (-0.05).sp,
    ),
    labelLarge = TextStyle(
        fontFamily = Geist,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.W500,
        letterSpacing = (-0.1).sp,
        fontFeatureSettings = "tnum",
    ),
    labelMedium = TextStyle(
        fontFamily = Geist,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.W400,
        letterSpacing = 0.sp,
        fontFeatureSettings = "tnum",
    ),
    labelSmall = TextStyle(
        fontFamily = Geist,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.W500,
        letterSpacing = 0.sp,
        fontFeatureSettings = "tnum",
    ),
)

private val AppColorScheme = lightColorScheme(
    background = Palette.Canvas,
    surface = Palette.Card,
    surfaceContainer = Palette.Card,
    onBackground = Palette.Ink,
    onSurface = Palette.Ink,
    onSurfaceVariant = Palette.InkMuted,
    primary = Palette.Ink,
    onPrimary = Palette.Card,
    secondary = Palette.Ember,
    outline = Palette.Hairline,
    error = Palette.Danger,
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppColorScheme,
        typography = AppTypography,
        content = content,
    )
}

package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import com.example.game.GameThemeId

val LocalArrowPalette = staticCompositionLocalOf { GamePalettes.WarmPaper }

@Composable
fun ArrowEscapeTheme(
    themeId: GameThemeId = GameThemeId.WARM_PAPER,
    content: @Composable () -> Unit
) {
    val palette = GamePalettes.forTheme(themeId)
    val colorScheme = if (palette.isDark) {
        darkColorScheme(
            primary = palette.primaryAccent,
            onPrimary = palette.onPrimaryAccent,
            secondary = palette.secondaryAccent,
            onSecondary = palette.onPrimaryAccent,
            background = palette.canvasBgStart,
            onBackground = palette.onSurface,
            surface = palette.hudSurfaceElevated,
            onSurface = palette.onSurface,
            surfaceVariant = palette.hudSurface,
            onSurfaceVariant = palette.onSurfaceMuted,
            error = palette.blockedCrimson
        )
    } else {
        lightColorScheme(
            primary = palette.primaryAccent,
            onPrimary = palette.onPrimaryAccent,
            secondary = palette.secondaryAccent,
            onSecondary = palette.onSurface,
            background = palette.canvasBgStart,
            onBackground = palette.onSurface,
            surface = palette.hudSurfaceElevated,
            onSurface = palette.onSurface,
            surfaceVariant = palette.hudSurface,
            onSurfaceVariant = palette.onSurfaceMuted,
            error = palette.blockedCrimson
        )
    }

    CompositionLocalProvider(LocalArrowPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}

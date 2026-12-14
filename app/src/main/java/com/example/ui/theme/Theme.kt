package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf

val LocalCountryBlastPalette = staticCompositionLocalOf {
    paletteFor(BackgroundScene.SPACE, dark = true)
}

@Composable
fun CountryBlastTheme(
    themeMode: ThemeMode = ThemeMode.AUTO,
    scene: BackgroundScene = BackgroundScene.SPACE,
    lang: String = "en",
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.AUTO -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }
    val palette = paletteFor(scene, isDark)
    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = palette.gold,
            onPrimary = palette.btnInk,
            secondary = palette.btn1,
            onSecondary = palette.btnInk,
            tertiary = palette.ok,
            background = palette.bg,
            onBackground = palette.ink,
            surface = palette.panel,
            onSurface = palette.ink,
            surfaceVariant = palette.panel2,
            onSurfaceVariant = palette.mute,
            outline = palette.line,
            error = palette.hot
        )
    } else {
        lightColorScheme(
            primary = palette.gold,
            onPrimary = palette.ink,
            secondary = palette.btn1,
            onSecondary = palette.btnInk,
            tertiary = palette.ok,
            background = palette.bg,
            onBackground = palette.ink,
            surface = palette.panel,
            onSurface = palette.ink,
            surfaceVariant = palette.panel2,
            onSurfaceVariant = palette.mute,
            outline = palette.line,
            error = palette.hot
        )
    }

    CompositionLocalProvider(LocalCountryBlastPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = appTypographyFor(lang),
            content = content
        )
    }
}

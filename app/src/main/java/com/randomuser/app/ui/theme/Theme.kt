package com.randomuser.app.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = Primary80,
    onPrimary = CardBackground,
    primaryContainer = Primary20,
    onPrimaryContainer = CardBackground,
    secondary = Secondary80,
    onSecondary = CardBackground,
    secondaryContainer = Secondary20,
    onSecondaryContainer = CardBackground,
    tertiary = Tertiary80,
    onTertiary = CardBackground,
    tertiaryContainer = Tertiary20,
    onTertiaryContainer = CardBackground,
    error = Error,
    surface = CardBackgroundDark,
    onSurface = CardBackground,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = Secondary40
)

private val LightColorScheme = lightColorScheme(
    primary = Primary40,
    onPrimary = CardBackground,
    primaryContainer = Primary80,
    onPrimaryContainer = Primary20,
    secondary = Secondary40,
    onSecondary = CardBackground,
    secondaryContainer = Secondary80,
    onSecondaryContainer = Secondary20,
    tertiary = Tertiary40,
    onTertiary = CardBackground,
    tertiaryContainer = Tertiary80,
    onTertiaryContainer = Tertiary20,
    error = Error,
    surface = CardBackground,
    onSurface = CardBackgroundDark,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = Secondary40,
    surfaceDim = SurfaceDim,
    surfaceBright = SurfaceBright
)

@Composable
fun RandomUserTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.surface.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
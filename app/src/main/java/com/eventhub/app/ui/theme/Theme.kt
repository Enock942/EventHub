package com.eventhub.app.ui.theme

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
    primary = PrimaryPurpleLight,
    onPrimary = LightSurface,
    primaryContainer = PrimaryDeepPurple,
    onPrimaryContainer = LightSurface,
    secondary = SecondaryVibrantOrange,
    onSecondary = LightSurface,
    background = DarkBackground,
    onBackground = TextLightWhite,
    surface = DarkSurface,
    onSurface = TextLightWhite,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = TextDarkSecondaryGrey,
    error = ErrorRed
)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryDeepPurple,
    onPrimary = LightSurface,
    primaryContainer = PrimaryPurpleLight,
    onPrimaryContainer = LightSurface,
    secondary = SecondaryVibrantOrange,
    onSecondary = LightSurface,
    background = LightBackground,
    onBackground = TextDarkCharcoal,
    surface = LightSurface,
    onSurface = TextDarkCharcoal,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = TextSecondaryGrey,
    error = ErrorRed
)

@Composable
fun EventHubTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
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
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = EventHubTypography,
        content = content
    )
}

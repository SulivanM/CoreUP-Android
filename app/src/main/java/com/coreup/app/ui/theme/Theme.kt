package com.coreup.app.ui.theme

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

private val CoreUpColorScheme = darkColorScheme(
    primary            = White,
    onPrimary          = Black,
    primaryContainer   = BlackElevated,
    onPrimaryContainer = White,

    secondary          = WhiteMuted,
    onSecondary        = Black,
    secondaryContainer = BlackCard,
    onSecondaryContainer = WhiteDim,

    tertiary           = WhiteDim,
    onTertiary         = Black,

    background         = Black,
    onBackground       = White,

    surface            = BlackSurface,
    onSurface          = White,
    surfaceVariant     = BlackCard,
    onSurfaceVariant   = WhiteMuted,

    outline            = BlackBorder,
    outlineVariant     = BlackElevated,

    error              = Error,
    onError            = White,

    inverseSurface     = White,
    inverseOnSurface   = Black,
)

@Composable
fun CoreUpTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CoreUpColorScheme,
        typography  = Typography,
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color    = Black
        ) {
            content()
        }
    }
}

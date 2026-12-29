package com.xboxcompare.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val XboxDarkColorScheme = darkColorScheme(
    primary = XboxGreenBright,
    onPrimary = BgDark,
    primaryContainer = XboxGreenSoft,
    onPrimaryContainer = XboxGreenBright,
    secondary = XboxGreen,
    onSecondary = TextPrimary,
    secondaryContainer = SurfaceElevated,
    onSecondaryContainer = TextPrimary,
    background = BgDark,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = OutlineSubtle,
    error = ErrorRed,
    onError = BgDark,
    errorContainer = ErrorBg,
    onErrorContainer = ErrorRed
)

@Composable
fun XboxCompareTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = XboxDarkColorScheme,
        typography = XboxTypography,
        content = content
    )
}

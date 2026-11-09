package com.astra.agent.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val AstraDarkColorScheme = darkColorScheme(
    primary = AstraPrimary,
    onPrimary = AstraOnPrimary,
    primaryContainer = AstraPrimaryContainer,
    onPrimaryContainer = AstraOnPrimaryContainer,
    secondary = AstraSecondary,
    onSecondary = AstraOnSecondary,
    secondaryContainer = AstraSecondaryContainer,
    onSecondaryContainer = AstraOnSecondaryContainer,
    tertiary = AstraTertiary,
    onTertiary = AstraOnTertiary,
    tertiaryContainer = AstraTertiaryContainer,
    onTertiaryContainer = AstraOnTertiaryContainer,
    background = AstraSurface,
    onBackground = AstraOnSurface,
    surface = AstraSurface,
    onSurface = AstraOnSurface,
    surfaceVariant = AstraSurfaceVariant,
    onSurfaceVariant = AstraOnSurfaceVariant,
    outline = AstraOutline,
    outlineVariant = AstraOutlineVariant,
    error = AstraError,
    onError = AstraOnError,
    errorContainer = AstraErrorContainer,
    onErrorContainer = AstraOnErrorContainer,
)

@Composable
fun ASTRATheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AstraDarkColorScheme,
        typography = Typography,
        content = content
    )
}

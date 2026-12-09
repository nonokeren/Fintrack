package com.pam.fintrack.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val FintrackLightColorScheme = lightColorScheme(
    primary = PR05,
    onPrimary = Color.White,
    primaryContainer = PR01,
    onPrimaryContainer = PR09,
    secondary = PR04,
    onSecondary = Color.White,
    secondaryContainer = PR02,
    onSecondaryContainer = PR08,
    background = Color(0xFFFAFAFA),
    onBackground = NE09,
    surface = Color.White,
    onSurface = NE09,
    surfaceVariant = PR01,
    onSurfaceVariant = NE06,
    outline = NE03,
    outlineVariant = NE02,
    error = DR00,
    onError = Color.White,
    errorContainer = DR01,
    onErrorContainer = DR00
)

@Composable
fun FintrackTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = FintrackLightColorScheme,
        typography = FintrackTypography,
        content = content
    )
}
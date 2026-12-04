package com.safeguard.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = SafeGuardPrimary,
    secondary = SafeGuardSecondary,
    tertiary = SafeGuardTertiary
)

@Composable
fun SafeGuardTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = SafeGuardTypography,
        content = content
    )
}

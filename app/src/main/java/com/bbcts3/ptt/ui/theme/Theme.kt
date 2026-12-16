package com.bbcts3.ptt.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val NavyColorScheme = darkColorScheme(
    primary = CyanAccent,
    secondary = ElectricBlue,
    tertiary = AmberWarning,
    background = NavyBackgroundTop,
    surface = NavyCardSurface,
    onPrimary = TextPrimary,
    onSecondary = TextPrimary,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
)

@Composable
fun Bbcts3NavyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NavyColorScheme,
        content = content
    )
}

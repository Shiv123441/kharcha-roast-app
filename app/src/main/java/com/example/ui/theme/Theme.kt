package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val RupeeRoastDarkColorScheme =
  darkColorScheme(
    primary = NeonLime,
    onPrimary = OnNeonLime,
    secondary = NeonLime,
    onSecondary = OnNeonLime,
    background = VoidBackground,
    onBackground = OnDarkText,
    surface = VoidBackground,
    onSurface = OnDarkText,
    surfaceVariant = CardSurface,
    onSurfaceVariant = MutedText,
    surfaceContainer = CardSurface,
    surfaceContainerLow = FieldSurface,
    outline = BorderStrokeColor,
    outlineVariant = BorderStrokeColor,
    error = RoastError,
    onError = OnDarkText,
  )

@Composable
fun RupeeRoastTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = RupeeRoastDarkColorScheme,
    typography = Typography,
    content = content,
  )
}

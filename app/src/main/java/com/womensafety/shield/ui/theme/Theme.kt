package com.womensafety.shield.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = HotPink,
    onPrimary = Color.White,
    primaryContainer = BabyPink,
    onPrimaryContainer = DarkPurple,
    secondary = Lavender,
    onSecondary = Color.White,
    secondaryContainer = SoftPurple,
    onSecondaryContainer = DarkPurple,
    tertiary = RoseGold,
    background = LightPink,
    onBackground = TextPrimary,
    surface = Color.White,
    onSurface = TextPrimary,
    surfaceVariant = PastelPink,
    onSurfaceVariant = TextSecondary,
    error = DeepPink,
    onError = Color.White
)

@Composable
fun WomenSafetyShieldTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}

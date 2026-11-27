package com.radharani.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = KrishnaBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDDE3FF),
    onPrimaryContainer = KrishnaBlueDeep,
    secondary = Marigold,
    onSecondary = Ink,
    secondaryContainer = MarigoldContainer,
    onSecondaryContainer = Color(0xFF5A3A00),
    tertiary = LotusPink,
    onTertiary = Color.White,
    tertiaryContainer = LotusPinkContainer,
    onTertiaryContainer = Color(0xFF5E0B2B),
    background = Cream,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = CreamVariant,
    onSurfaceVariant = InkMuted,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFFFBF6),
    surfaceContainer = CreamVariant,
    surfaceContainerHigh = Color(0xFFF1E7D8),
    outline = Color(0xFFCFC3B1),
    outlineVariant = Hairline,
)

private val DarkColorScheme = darkColorScheme(
    primary = KrishnaBlueLight,
    onPrimary = KrishnaBlueDeep,
    primaryContainer = Color(0xFF2F3E85),
    onPrimaryContainer = Color(0xFFDDE3FF),
    secondary = MarigoldLight,
    onSecondary = Color(0xFF3F2800),
    secondaryContainer = Color(0xFF5A3F0B),
    onSecondaryContainer = MarigoldContainer,
    tertiary = Color(0xFFFFB1C8),
    onTertiary = Color(0xFF5E0B2B),
    tertiaryContainer = Color(0xFF7D2445),
    onTertiaryContainer = LotusPinkContainer,
    background = Night,
    onBackground = NightOnSurface,
    surface = NightSurface,
    onSurface = NightOnSurface,
    surfaceVariant = NightSurfaceVariant,
    onSurfaceVariant = NightOnSurfaceMuted,
    surfaceContainerLowest = Night,
    surfaceContainerLow = NightSurface,
    surfaceContainer = NightSurfaceVariant,
    surfaceContainerHigh = Color(0xFF2C3349),
    outline = Color(0xFF4A5170),
    outlineVariant = Color(0xFF2E3448),
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

/**
 * App theme. Dynamic (wallpaper) colour is intentionally not used so the
 * brand palette stays consistent on every device.
 */
@Composable
fun RadhaRaniKidsAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}

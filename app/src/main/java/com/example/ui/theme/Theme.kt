package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.preferences.ThemeMode

private val AutoBridgeDarkScheme = darkColorScheme(
    primary = SkyCyan,
    onPrimary = Color(0xFF041C2B),
    primaryContainer = SkyCyanContainer,
    onPrimaryContainer = OnSkyCyanContainer,
    secondary = SafeEmerald,
    onSecondary = Color(0xFF022016),
    secondaryContainer = SafeEmeraldContainer,
    onSecondaryContainer = OnSafeEmeraldContainer,
    tertiary = CautionAmber,
    onTertiary = Color(0xFF281800),
    tertiaryContainer = CautionAmberContainer,
    onTertiaryContainer = OnCautionAmberContainer,
    background = ObsidianBg,
    onBackground = TextPrimaryDark,
    surface = ObsidianSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = ObsidianSurfaceHigh,
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurfaceHigh,
    surfaceContainerHigh = ObsidianSurfaceHighest,
    outline = ObsidianOutline,
    outlineVariant = Color(0xFF1E293B),
    error = ErrorCoral,
    onError = Color(0xFF2B0610)
)

private val AutoBridgeLightScheme = lightColorScheme(
    primary = SkyBlueLight,
    onPrimary = Color.White,
    primaryContainer = SkyBlueLightContainer,
    onPrimaryContainer = OnSkyBlueLightContainer,
    secondary = SafeGreenLight,
    onSecondary = Color.White,
    secondaryContainer = SafeGreenLightContainer,
    onSecondaryContainer = OnSafeGreenLightContainer,
    tertiary = Color(0xFFB45309),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFEF3C7),
    onTertiaryContainer = Color(0xFF451A03),
    background = DaylightBg,
    onBackground = TextPrimaryLight,
    surface = DaylightSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = DaylightSurfaceHigh,
    onSurfaceVariant = TextSecondaryLight,
    surfaceContainerLow = DaylightSurface,
    surfaceContainer = DaylightSurfaceHigh,
    surfaceContainerHigh = Color(0xFFDFE7F1),
    outline = DaylightOutline,
    outlineVariant = Color(0xFFE2E8F0),
    error = Color(0xFFDC2626),
    onError = Color.White
)

private val AutoBridgeShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun AutoBridgeTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val colorScheme = if (useDark) AutoBridgeDarkScheme else AutoBridgeLightScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AutoBridgeTypography,
        shapes = AutoBridgeShapes,
        content = content
    )
}

package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class BlueThemeIntensity(val id: String) {
    CLASSIC("classic"),   // #1565C0 primary, #1E88E5 secondary, crisp white
    DEEP_ROYAL("deep"),   // #0D47A1 primary, #1565C0 secondary, cooler tint
    SKY_BRIGHT("sky")     // #1E88E5 primary, #42A5F5 secondary, airy light-blue
}

private val ClassicBlueScheme = lightColorScheme(
    primary = RideBluePrimary,
    onPrimary = PureWhite,
    primaryContainer = RideBlueSoft,
    onPrimaryContainer = RideBlueDeep,
    secondary = RideBlueVibrant,
    onSecondary = PureWhite,
    secondaryContainer = RideBlueSurfaceTint,
    onSecondaryContainer = RideBluePrimary,
    tertiary = RideBlueSky,
    onTertiary = PureWhite,
    tertiaryContainer = RideBlueMist,
    onTertiaryContainer = InkNavy,
    background = IceWhite,
    onBackground = InkNavy,
    surface = PureWhite,
    onSurface = InkNavy,
    surfaceVariant = RideBlueMist,
    onSurfaceVariant = SlateBlue,
    surfaceContainerLowest = PureWhite,
    surfaceContainerLow = Color(0xFFF6FAFF),
    surfaceContainer = RideBlueMist,
    surfaceContainerHigh = RideBlueSurfaceTint,
    surfaceContainerHighest = RideBlueSoft,
    outline = RideBlueBorder,
    outlineVariant = Color(0xFFE1EEFC),
    error = StatusRed,
    onError = PureWhite,
    errorContainer = StatusRedBg,
    onErrorContainer = Color(0xFF8E1B1B)
)

private val DeepRoyalBlueScheme = ClassicBlueScheme.copy(
    primary = RideBlueDeep,
    secondary = RideBluePrimary,
    primaryContainer = Color(0xFFD6E7FF),
    background = Color(0xFFF2F7FF),
    surfaceContainer = Color(0xFFEAF2FF)
)

private val SkyBrightBlueScheme = ClassicBlueScheme.copy(
    primary = RideBlueVibrant,
    secondary = RideBlueSky,
    primaryContainer = Color(0xFFE8F5FF),
    background = Color(0xFFFAFDFF),
    surfaceContainer = Color(0xFFF2F9FF)
)

val RideHubShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun RideHubTheme(
    intensity: BlueThemeIntensity = BlueThemeIntensity.CLASSIC,
    content: @Composable () -> Unit
) {
    val colorScheme = when (intensity) {
        BlueThemeIntensity.CLASSIC -> ClassicBlueScheme
        BlueThemeIntensity.DEEP_ROYAL -> DeepRoyalBlueScheme
        BlueThemeIntensity.SKY_BRIGHT -> SkyBrightBlueScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = RideHubTypography,
        shapes = RideHubShapes,
        content = content
    )
}

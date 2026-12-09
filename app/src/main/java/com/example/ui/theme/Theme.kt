package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class UpcycleExtendedColors(
    val reuseAccent: Color,
    val reuseContainer: Color,
    val onReuseContainer: Color,
    val recycleAccent: Color,
    val recycleContainer: Color,
    val onRecycleContainer: Color,
    val upcycleAccent: Color,
    val upcycleContainer: Color,
    val onUpcycleContainer: Color,
    val hazardAccent: Color,
    val hazardContainer: Color,
    val onHazardContainer: Color,
    val liveGreen: Color
)

private val DarkExtendedColors = UpcycleExtendedColors(
    reuseAccent = ReuseCyan,
    reuseContainer = ReuseCyanContainerDark,
    onReuseContainer = OnReuseCyanContainerDark,
    recycleAccent = RecycleAmber,
    recycleContainer = RecycleAmberContainerDark,
    onRecycleContainer = OnRecycleAmberContainerDark,
    upcycleAccent = ElectricLime,
    upcycleContainer = LimeContainerDark,
    onUpcycleContainer = OnLimeContainerDark,
    hazardAccent = HazardCrimson,
    hazardContainer = HazardContainerDark,
    onHazardContainer = OnHazardContainerDark,
    liveGreen = ElectricLime
)

private val LightExtendedColors = UpcycleExtendedColors(
    reuseAccent = ReuseTealLight,
    reuseContainer = ReuseContainerLight,
    onReuseContainer = OnReuseContainerLight,
    recycleAccent = RecycleOchreLight,
    recycleContainer = RecycleContainerLight,
    onRecycleContainer = OnRecycleContainerLight,
    upcycleAccent = IndustrialGreen,
    upcycleContainer = IndustrialGreenContainer,
    onUpcycleContainer = OnIndustrialGreenContainer,
    hazardAccent = HazardRedLight,
    hazardContainer = HazardContainerLight,
    onHazardContainer = OnHazardContainerLight,
    liveGreen = IndustrialGreen
)

val LocalUpcycleColors = staticCompositionLocalOf { DarkExtendedColors }

private val DarkColorScheme = darkColorScheme(
    primary = ElectricLime,
    onPrimary = ElectricLimeDark,
    primaryContainer = LimeContainerDark,
    onPrimaryContainer = OnLimeContainerDark,
    secondary = ReuseCyan,
    onSecondary = Color(0xFF003640),
    secondaryContainer = ReuseCyanContainerDark,
    onSecondaryContainer = OnReuseCyanContainerDark,
    tertiary = RecycleAmber,
    onTertiary = Color(0xFF3E2200),
    tertiaryContainer = RecycleAmberContainerDark,
    onTertiaryContainer = OnRecycleAmberContainerDark,
    error = HazardCrimson,
    onError = Color(0xFFFFFFFF),
    errorContainer = HazardContainerDark,
    onErrorContainer = OnHazardContainerDark,
    background = ForestObsidian,
    onBackground = OffWhiteInk,
    surface = SlateWorkshop,
    onSurface = OffWhiteInk,
    surfaceVariant = WorkshopCard,
    onSurfaceVariant = MutedSageInk,
    surfaceContainerHighest = WorkshopElevated,
    outline = WorkshopOutline
)

private val LightColorScheme = lightColorScheme(
    primary = IndustrialGreen,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = IndustrialGreenContainer,
    onPrimaryContainer = OnIndustrialGreenContainer,
    secondary = ReuseTealLight,
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = ReuseContainerLight,
    onSecondaryContainer = OnReuseContainerLight,
    tertiary = RecycleOchreLight,
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = RecycleContainerLight,
    onTertiaryContainer = OnRecycleContainerLight,
    error = HazardRedLight,
    onError = Color(0xFFFFFFFF),
    errorContainer = HazardContainerLight,
    onErrorContainer = OnHazardContainerLight,
    background = ConcretePaper,
    onBackground = DeepCharcoalInk,
    surface = PureWorkshopSurface,
    onSurface = DeepCharcoalInk,
    surfaceVariant = SoftConcreteCard,
    onSurfaceVariant = SlateSecondaryInk,
    surfaceContainerHighest = SoftConcreteCard,
    outline = LightOutline
)

@Composable
fun UpcycleTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extended = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalUpcycleColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = UpcycleTypography,
            content = content
        )
    }
}

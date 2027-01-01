package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.model.AccentPalette
import com.example.model.ThemeMode

@Immutable
data class BaroExtendedColors(
    val gold: Color,
    val goldContainer: Color,
    val onGoldContainer: Color,
    val success: Color,
    val successContainer: Color,
    val terracotta: Color,
    val terracottaContainer: Color,
    val onTerracottaContainer: Color,
    val mutedText: Color
)

private val LightExtended = BaroExtendedColors(
    gold = SaffronGoldLight,
    goldContainer = SaffronContainerLight,
    onGoldContainer = OnSaffronContainerLight,
    success = SuccessGreenLight,
    successContainer = SuccessContainerLight,
    terracotta = TerracottaLight,
    terracottaContainer = TerracottaContainerLight,
    onTerracottaContainer = OnTerracottaContainerLight,
    mutedText = InkMutedLight
)

private val DarkExtended = BaroExtendedColors(
    gold = SaffronGoldDark,
    goldContainer = SaffronContainerDark,
    onGoldContainer = OnSaffronContainerDark,
    success = SuccessGreenDark,
    successContainer = SuccessContainerDark,
    terracotta = TerracottaDark,
    terracottaContainer = TerracottaContainerDark,
    onTerracottaContainer = OnTerracottaContainerDark,
    mutedText = InkMutedDark
)

val LocalBaroColors = staticCompositionLocalOf { LightExtended }

val BaroShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

private fun buildLightScheme(accent: AccentPalette): ColorScheme {
    val (primary, container, onContainer) = when (accent) {
        AccentPalette.SAHARA_TEAL -> Triple(TealPrimaryLight, TealPrimaryContainerLight, TealOnPrimaryContainerLight)
        AccentPalette.MEDITERRANEAN_BLUE -> Triple(MedBluePrimaryLight, MedBluePrimaryContainerLight, MedBlueOnPrimaryContainerLight)
        AccentPalette.OASIS_EMERALD -> Triple(EmeraldPrimaryLight, EmeraldPrimaryContainerLight, EmeraldOnPrimaryContainerLight)
        AccentPalette.AMBER_SUN -> Triple(AmberPrimaryLight, AmberPrimaryContainerLight, AmberOnPrimaryContainerLight)
    }
    return lightColorScheme(
        primary = primary,
        onPrimary = Color.White,
        primaryContainer = container,
        onPrimaryContainer = onContainer,
        secondary = TerracottaLight,
        onSecondary = Color.White,
        secondaryContainer = TerracottaContainerLight,
        onSecondaryContainer = OnTerracottaContainerLight,
        tertiary = SaffronGoldLight,
        onTertiary = Color.White,
        tertiaryContainer = SaffronContainerLight,
        onTertiaryContainer = OnSaffronContainerLight,
        background = SandCanvasLight,
        onBackground = InkDark,
        surface = SandSurfaceLight,
        onSurface = InkDark,
        surfaceVariant = SandSurfaceVariantLight,
        onSurfaceVariant = InkMutedLight,
        surfaceContainerLowest = Color.White,
        surfaceContainerLow = Color(0xFFFDFBF7),
        surfaceContainer = Color(0xFFF5EFE5),
        surfaceContainerHigh = SandSurfaceVariantLight,
        surfaceContainerHighest = SandSurfaceHighLight,
        outline = SandOutlineLight,
        outlineVariant = SandOutlineVariantLight,
        error = ErrorCoralLight,
        onError = Color.White,
        errorContainer = ErrorContainerLight,
        onErrorContainer = Color(0xFF490B09)
    )
}

private fun buildDarkScheme(accent: AccentPalette): ColorScheme {
    val (primary, container, onContainer) = when (accent) {
        AccentPalette.SAHARA_TEAL -> Triple(TealPrimaryDark, TealPrimaryContainerDark, TealOnPrimaryContainerDark)
        AccentPalette.MEDITERRANEAN_BLUE -> Triple(MedBluePrimaryDark, MedBluePrimaryContainerDark, MedBlueOnPrimaryContainerDark)
        AccentPalette.OASIS_EMERALD -> Triple(EmeraldPrimaryDark, EmeraldPrimaryContainerDark, EmeraldOnPrimaryContainerDark)
        AccentPalette.AMBER_SUN -> Triple(AmberPrimaryDark, AmberPrimaryContainerDark, AmberOnPrimaryContainerDark)
    }
    return darkColorScheme(
        primary = primary,
        onPrimary = Color(0xFF062527),
        primaryContainer = container,
        onPrimaryContainer = onContainer,
        secondary = TerracottaDark,
        onSecondary = Color(0xFF3E1305),
        secondaryContainer = TerracottaContainerDark,
        onSecondaryContainer = OnTerracottaContainerDark,
        tertiary = SaffronGoldDark,
        onTertiary = Color(0xFF332300),
        tertiaryContainer = SaffronContainerDark,
        onTertiaryContainer = OnSaffronContainerDark,
        background = TwilightCanvasDark,
        onBackground = InkLight,
        surface = TwilightSurfaceDark,
        onSurface = InkLight,
        surfaceVariant = TwilightSurfaceVariantDark,
        onSurfaceVariant = InkMutedDark,
        surfaceContainerLowest = Color(0xFF091214),
        surfaceContainerLow = Color(0xFF121F23),
        surfaceContainer = TwilightSurfaceDark,
        surfaceContainerHigh = TwilightSurfaceVariantDark,
        surfaceContainerHighest = TwilightSurfaceHighDark,
        outline = TwilightOutlineDark,
        outlineVariant = TwilightOutlineVariantDark,
        error = ErrorCoralDark,
        onError = Color(0xFF450B09),
        errorContainer = ErrorContainerDark,
        onErrorContainer = Color(0xFFFFDBD8)
    )
}

@Composable
fun BaroLiibiyaTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    accentPalette: AccentPalette = AccentPalette.SAHARA_TEAL,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val colorScheme = if (isDark) buildDarkScheme(accentPalette) else buildLightScheme(accentPalette)
    val extended = if (isDark) DarkExtended else LightExtended

    CompositionLocalProvider(LocalBaroColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = BaroShapes,
            content = content
        )
    }
}

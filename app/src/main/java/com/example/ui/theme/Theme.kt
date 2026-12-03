package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

@Immutable
data class RaedSemanticColors(
    val psychological: Color = PillarPsychologicalColor,
    val social: Color = PillarSocialColor,
    val valuesFaith: Color = PillarValuesFaithColor,
    val health: Color = PillarHealthColor,
    val personal: Color = PillarPersonalColor,
    val success: Color = SuccessGreen,
    val warning: Color = WarningAmber,
)

val LocalRaedSemanticColors = staticCompositionLocalOf { RaedSemanticColors() }

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = OnEmeraldContainer,
    secondary = AmberSecondary,
    onSecondary = Color.White,
    secondaryContainer = AmberContainer,
    onSecondaryContainer = OnAmberContainer,
    tertiary = TealTertiary,
    onTertiary = Color.White,
    tertiaryContainer = TealContainer,
    onTertiaryContainer = OnTealContainer,
    background = WarmIvoryBackground,
    onBackground = InkOnBackground,
    surface = PureCardSurface,
    onSurface = InkOnBackground,
    surfaceVariant = SoftSandSurfaceVariant,
    onSurfaceVariant = MutedInk,
    outline = WarmOutline,
    outlineVariant = WarmOutlineVariant,
    error = ErrorCoral,
    onError = Color.White,
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkEmeraldPrimary,
    onPrimary = OnEmeraldContainer,
    primaryContainer = DarkEmeraldContainer,
    onPrimaryContainer = EmeraldContainer,
    secondary = DarkAmberSecondary,
    onSecondary = OnAmberContainer,
    secondaryContainer = DarkAmberContainer,
    onSecondaryContainer = AmberContainer,
    tertiary = TealContainer,
    onTertiary = OnTealContainer,
    background = DarkBackground,
    onBackground = LightInkOnDark,
    surface = DarkSurface,
    onSurface = LightInkOnDark,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = MutedInkOnDark,
    outline = DarkOutline,
    outlineVariant = DarkOutline,
    error = Color(0xFFFF8A85),
    onError = Color(0xFF4F0A08),
)

private val RaedShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun RaedTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalRaedSemanticColors provides RaedSemanticColors(),
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = RaedTypography,
            shapes = RaedShapes,
            content = content,
        )
    }
}

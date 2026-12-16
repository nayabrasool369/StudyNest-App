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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val SkillMapLightColorScheme = lightColorScheme(
    primary = MidnightNavy,
    onPrimary = PureWhite,
    primaryContainer = ElectricBlueSoft,
    onPrimaryContainer = MidnightNavy,
    secondary = ElectricBlue,
    onSecondary = PureWhite,
    secondaryContainer = CyanSoft,
    onSecondaryContainer = MidnightNavy,
    tertiary = CyanAccent,
    onTertiary = MidnightNavy,
    tertiaryContainer = EmeraldSoft,
    onTertiaryContainer = MidnightNavy,
    background = IceWhite,
    onBackground = TextPrimaryLight,
    surface = PureWhite,
    onSurface = TextPrimaryLight,
    surfaceVariant = SoftSlateSurface,
    onSurfaceVariant = TextSecondaryLight,
    outline = BorderLight,
    outlineVariant = BorderLight.copy(alpha = 0.6f),
    error = CoralError,
    onError = PureWhite,
    errorContainer = CoralSoft,
    onErrorContainer = CoralError
)

private val SkillMapDarkColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = PureWhite,
    primaryContainer = MidnightNavyLight,
    onPrimaryContainer = IceWhite,
    secondary = CyanAccent,
    onSecondary = MidnightNavy,
    secondaryContainer = DarkSurfaceElevated,
    onSecondaryContainer = CyanAccent,
    tertiary = EmeraldSuccess,
    onTertiary = DeepObsidian,
    tertiaryContainer = DarkSurfaceElevated,
    onTertiaryContainer = EmeraldSuccess,
    background = DeepObsidian,
    onBackground = TextPrimaryDark,
    surface = DarkSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = TextSecondaryDark,
    outline = BorderDark,
    outlineVariant = BorderDark.copy(alpha = 0.6f),
    error = CoralError,
    onError = PureWhite,
    errorContainer = CoralError.copy(alpha = 0.18f),
    onErrorContainer = CoralSoft
)

val SkillMapShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Immutable
data class SkillMapTokens(
    val spacingXs: Dp = 4.dp,
    val spacingSm: Dp = 8.dp,
    val spacingMd: Dp = 16.dp,
    val spacingLg: Dp = 24.dp,
    val spacingXl: Dp = 32.dp,
    val success: Color = EmeraldSuccess,
    val successContainer: Color = EmeraldSoft,
    val warning: Color = AmberWarning,
    val warningContainer: Color = AmberSoft,
    val cyan: Color = CyanAccent,
    val electricBlue: Color = ElectricBlue,
    val navy: Color = MidnightNavy
)

val LocalSkillMapTokens = staticCompositionLocalOf { SkillMapTokens() }

@Composable
fun SkillMapTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) SkillMapDarkColorScheme else SkillMapLightColorScheme
    val tokens = if (darkTheme) {
        SkillMapTokens(
            success = EmeraldSuccess,
            successContainer = EmeraldSuccess.copy(alpha = 0.18f),
            warning = AmberWarning,
            warningContainer = AmberWarning.copy(alpha = 0.18f),
            cyan = CyanAccent,
            electricBlue = ElectricBlue,
            navy = MidnightNavy
        )
    } else {
        SkillMapTokens()
    }

    CompositionLocalProvider(LocalSkillMapTokens provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SkillMapTypography,
            shapes = SkillMapShapes,
            content = content
        )
    }
}

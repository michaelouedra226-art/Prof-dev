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
import androidx.compose.ui.unit.dp

val AetherShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Immutable
data class AetherExtendedColors(
    val success: Color,
    val successContainer: Color,
    val error: Color,
    val errorContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val info: Color,
    val infoContainer: Color,
    val orangeLight: Color,
    val subtleBorder: Color,
    val codeBackground: Color,
    val isDark: Boolean
)

@Immutable
data class AetherMotionConfig(
    val reducedMotion: Boolean = false
)

val LocalAetherColors = staticCompositionLocalOf {
    AetherExtendedColors(
        success = SemanticSuccess,
        successContainer = SemanticSuccessContainerLight,
        error = SemanticError,
        errorContainer = SemanticErrorContainerLight,
        warning = SemanticWarning,
        warningContainer = SemanticWarningContainerLight,
        info = SemanticInfo,
        infoContainer = SemanticInfoContainerLight,
        orangeLight = OrangeLight,
        subtleBorder = Gray100,
        codeBackground = CodeBackgroundLight,
        isDark = false
    )
}

val LocalAetherMotion = staticCompositionLocalOf { AetherMotionConfig() }

private val LightColorScheme = lightColorScheme(
    primary = OrangePrimary,
    onPrimary = PureWhite,
    primaryContainer = OrangeLight,
    onPrimaryContainer = OrangePrimary,
    secondary = Gray900,
    onSecondary = PureWhite,
    secondaryContainer = Gray50,
    onSecondaryContainer = Gray900,
    tertiary = SemanticInfo,
    onTertiary = PureWhite,
    background = PureWhite,
    onBackground = Gray900,
    surface = PureWhite,
    onSurface = Gray900,
    surfaceVariant = OffWhite,
    onSurfaceVariant = Gray700,
    outline = Gray100,
    outlineVariant = Gray50,
    error = SemanticError,
    onError = PureWhite,
    errorContainer = SemanticErrorContainerLight,
    onErrorContainer = SemanticError
)

private val DarkColorScheme = darkColorScheme(
    primary = OrangeDarkPrimary,
    onPrimary = PureWhite,
    primaryContainer = OrangeDarkContainer,
    onPrimaryContainer = OrangeSoft,
    secondary = DarkTextPrimary,
    onSecondary = DarkBackground,
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = DarkTextPrimary,
    tertiary = SemanticInfo,
    onTertiary = PureWhite,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkOutline,
    outlineVariant = DarkSurfaceVariant,
    error = SemanticError,
    onError = PureWhite,
    errorContainer = SemanticErrorContainerDark,
    onErrorContainer = SemanticError
)

enum class ThemeMode {
    LIGHT, DARK, SYSTEM
}

@Composable
fun AetherTutorTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    fontScaleMultiplier: Float = 1.0f,
    reducedMotion: Boolean = false,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = if (isDark) DarkColorScheme else LightColorScheme
    val extendedColors = if (isDark) {
        AetherExtendedColors(
            success = SemanticSuccess,
            successContainer = SemanticSuccessContainerDark,
            error = SemanticError,
            errorContainer = SemanticErrorContainerDark,
            warning = SemanticWarning,
            warningContainer = SemanticWarningContainerDark,
            info = SemanticInfo,
            infoContainer = SemanticInfoContainerDark,
            orangeLight = OrangeDarkContainer,
            subtleBorder = DarkOutline,
            codeBackground = CodeBackgroundDark,
            isDark = true
        )
    } else {
        AetherExtendedColors(
            success = SemanticSuccess,
            successContainer = SemanticSuccessContainerLight,
            error = SemanticError,
            errorContainer = SemanticErrorContainerLight,
            warning = SemanticWarning,
            warningContainer = SemanticWarningContainerLight,
            info = SemanticInfo,
            infoContainer = SemanticInfoContainerLight,
            orangeLight = OrangeLight,
            subtleBorder = Gray100,
            codeBackground = CodeBackgroundLight,
            isDark = false
        )
    }

    CompositionLocalProvider(
        LocalAetherColors provides extendedColors,
        LocalAetherMotion provides AetherMotionConfig(reducedMotion = reducedMotion)
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildAetherTypography(fontScaleMultiplier),
            shapes = AetherShapes,
            content = content
        )
    }
}

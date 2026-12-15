package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.core.AppLanguage

private val LightColorScheme = lightColorScheme(
    primary = Emerald900,
    onPrimary = PureWhite,
    primaryContainer = Emerald100,
    onPrimaryContainer = Emerald950,
    secondary = Gold600,
    onSecondary = PureWhite,
    secondaryContainer = Gold100,
    onSecondaryContainer = Gold900,
    tertiary = Emerald700,
    onTertiary = PureWhite,
    tertiaryContainer = Emerald50,
    onTertiaryContainer = Emerald950,
    background = IvoryWhite,
    onBackground = TextDarkPrimary,
    surface = PureWhite,
    onSurface = TextDarkPrimary,
    surfaceVariant = IvoryContainer,
    onSurfaceVariant = TextDarkSecondary,
    outline = IvoryBorder,
    outlineVariant = Emerald200,
    error = ErrorRedLight,
    onError = PureWhite,
    errorContainer = ErrorContainerLight,
    onErrorContainer = ErrorRedLight
)

private val DarkColorScheme = darkColorScheme(
    primary = Emerald300,
    onPrimary = Emerald950,
    primaryContainer = Emerald800,
    onPrimaryContainer = Emerald50,
    secondary = Gold300,
    onSecondary = Obsidian950,
    secondaryContainer = Color(0xFF3A2D0C),
    onSecondaryContainer = Gold100,
    tertiary = Emerald400,
    onTertiary = Obsidian950,
    tertiaryContainer = Obsidian800,
    onTertiaryContainer = Emerald100,
    background = Obsidian950,
    onBackground = TextLightPrimary,
    surface = Obsidian900,
    onSurface = TextLightPrimary,
    surfaceVariant = Obsidian850,
    onSurfaceVariant = TextLightSecondary,
    outline = ObsidianBorder,
    outlineVariant = Obsidian800,
    error = ErrorRedDark,
    onError = Obsidian950,
    errorContainer = ErrorContainerDark,
    onErrorContainer = ErrorRedDark
)

val SiratShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SiratTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    language: AppLanguage = AppLanguage.ENGLISH,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val localizedTypography = remember(language) { typographyFor(language) }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = localizedTypography,
        shapes = SiratShapes,
        content = content
    )
}

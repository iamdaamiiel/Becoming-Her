package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = WinePrimary,
    onPrimary = PureWhite,
    primaryContainer = RoseSoft,
    onPrimaryContainer = WineDark,
    secondary = WineLight,
    onSecondary = PureWhite,
    secondaryContainer = PetalTint,
    onSecondaryContainer = WinePrimary,
    tertiary = RoseGoldAccent,
    onTertiary = PureWhite,
    background = CreamBackground,
    onBackground = CocoaInk,
    surface = PureWhite,
    onSurface = CocoaInk,
    surfaceVariant = PetalTint,
    onSurfaceVariant = MutedMauve,
    outline = HairlineBorder,
    outlineVariant = DividerSubtle,
    error = WineDark,
    onError = PureWhite,
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkWinePrimary,
    onPrimary = DarkOnWinePrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = RoseBlush,
    onTertiary = DarkOnWinePrimary,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = RoseBlush,
    onError = DarkOnWinePrimary,
)

val BecomingHerShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun BecomingHerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = BecomingHerTypography,
        shapes = BecomingHerShapes,
        content = content,
    )
}

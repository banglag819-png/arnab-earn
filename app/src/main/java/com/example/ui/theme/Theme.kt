package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorHighlightDark = androidx.compose.ui.graphics.Color(0xFF20382C)

private val DarkColorScheme =
  darkColorScheme(
    primary = EmeraldDarkPrimary,
    onPrimary = EmeraldDarkOnPrimary,
    primaryContainer = EmeraldDarkContainer,
    onPrimaryContainer = MintTextLight,
    secondary = CoinGoldBright,
    onSecondary = CoinGoldContainerDark,
    secondaryContainer = CoinGoldContainerDark,
    onSecondaryContainer = CoinGoldBright,
    tertiary = EmeraldBright,
    onTertiary = PureWhite,
    background = PineBackground,
    onBackground = MintTextLight,
    surface = PineSurface,
    onSurface = MintTextLight,
    surfaceVariant = PineSurfaceElevated,
    onSurfaceVariant = MintTextMuted,
    surfaceContainerLowest = PineBackground,
    surfaceContainerLow = PineSurface,
    surfaceContainer = PineSurfaceElevated,
    surfaceContainerHigh = ColorHighlightDark,
    outline = PineBorder,
    outlineVariant = PineBorder,
    error = ErrorDark,
    errorContainer = ErrorContainerDark,
    onErrorContainer = MintTextLight,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = PureWhite,
    primaryContainer = EmeraldSoftTint,
    onPrimaryContainer = EmeraldDeep,
    secondary = CoinGold,
    onSecondary = PureWhite,
    secondaryContainer = CoinGoldContainer,
    onSecondaryContainer = WarningAmber,
    tertiary = EmeraldAction,
    onTertiary = PureWhite,
    background = MintBackground,
    onBackground = InkPrimary,
    surface = PureWhite,
    onSurface = InkPrimary,
    surfaceVariant = MintSurfaceVariant,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = PureWhite,
    surfaceContainerLow = MintBackground,
    surfaceContainer = PureWhite,
    surfaceContainerHigh = MintSurfaceVariant,
    outline = EmeraldBorder,
    outlineVariant = EmeraldBorder,
    error = ErrorRed,
    errorContainer = ErrorContainerLight,
    onErrorContainer = ErrorRed,
  )

val AppShapes =
  Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun ArnabEarnTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = AppTypography,
    shapes = AppShapes,
    content = content,
  )
}

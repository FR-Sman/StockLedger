package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

data class SemanticColors(
  val success: Color,
  val successContainer: Color,
  val warning: Color,
  val warningContainer: Color,
  val danger: Color,
  val dangerContainer: Color,
  val info: Color,
  val infoContainer: Color,
  val border: Color,
  val cardElevated: Color,
)

val LocalSemanticColors = staticCompositionLocalOf {
  SemanticColors(
    success = Emerald400,
    successContainer = EmeraldSoftDark,
    warning = Amber400,
    warningContainer = AmberSoftDark,
    danger = Coral400,
    dangerContainer = CoralSoftDark,
    info = Sky500,
    infoContainer = SkySoftDark,
    border = SlateBorderDark,
    cardElevated = Obsidian750,
  )
}

private val DarkColorScheme = darkColorScheme(
  primary = Amber500,
  onPrimary = Obsidian950,
  primaryContainer = AmberSoftDark,
  onPrimaryContainer = Amber400,
  secondary = Emerald500,
  onSecondary = Obsidian950,
  secondaryContainer = EmeraldSoftDark,
  onSecondaryContainer = Emerald400,
  tertiary = Coral500,
  onTertiary = Color.White,
  tertiaryContainer = CoralSoftDark,
  onTertiaryContainer = Coral400,
  background = Obsidian900,
  onBackground = TextPrimaryDark,
  surface = Obsidian800,
  onSurface = TextPrimaryDark,
  surfaceVariant = Obsidian750,
  onSurfaceVariant = TextSecondaryDark,
  surfaceContainerLowest = Obsidian950,
  surfaceContainerLow = Obsidian850,
  surfaceContainer = Obsidian800,
  surfaceContainerHigh = Obsidian750,
  surfaceContainerHighest = Obsidian700,
  outline = SlateBorderDark,
  outlineVariant = Obsidian700,
  error = Coral400,
  onError = Obsidian950,
  errorContainer = CoralSoftDark,
  onErrorContainer = Coral400,
)

private val LightColorScheme = lightColorScheme(
  primary = Amber600,
  onPrimary = Color.White,
  primaryContainer = AmberSoftLight,
  onPrimaryContainer = Color(0xFF78350F),
  secondary = Emerald600,
  onSecondary = Color.White,
  secondaryContainer = EmeraldSoftLight,
  onSecondaryContainer = Color(0xFF065F46),
  tertiary = Coral600,
  onTertiary = Color.White,
  tertiaryContainer = CoralSoftLight,
  onTertiaryContainer = Color(0xFF881337),
  background = LightBg,
  onBackground = TextPrimaryLight,
  surface = LightSurface,
  onSurface = TextPrimaryLight,
  surfaceVariant = LightSurfaceVariant,
  onSurfaceVariant = TextSecondaryLight,
  outline = LightBorder,
  outlineVariant = LightSurfaceVariant,
  error = Coral600,
  onError = Color.White,
  errorContainer = CoralSoftLight,
  onErrorContainer = Color(0xFF881337),
)

private val KroyKhataShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(14.dp),
  large = RoundedCornerShape(18.dp),
  extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun KroyKhataTheme(
  darkTheme: Boolean = true,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val semanticColors = if (darkTheme) {
    SemanticColors(
      success = Emerald400,
      successContainer = EmeraldSoftDark,
      warning = Amber400,
      warningContainer = AmberSoftDark,
      danger = Coral400,
      dangerContainer = CoralSoftDark,
      info = Sky500,
      infoContainer = SkySoftDark,
      border = SlateBorderDark,
      cardElevated = Obsidian750,
    )
  } else {
    SemanticColors(
      success = Emerald600,
      successContainer = EmeraldSoftLight,
      warning = Amber600,
      warningContainer = AmberSoftLight,
      danger = Coral600,
      dangerContainer = CoralSoftLight,
      info = Color(0xFF0284C7),
      infoContainer = Color(0xFFE0F2FE),
      border = LightBorder,
      cardElevated = LightSurfaceVariant,
    )
  }

  CompositionLocalProvider(LocalSemanticColors provides semanticColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = KroyKhataTypography,
      shapes = KroyKhataShapes,
      content = content,
    )
  }
}

object KroyKhataTokens {
  val semantic: SemanticColors
    @Composable get() = LocalSemanticColors.current
}

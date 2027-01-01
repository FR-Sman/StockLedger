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

enum class AccentPreset(val key: String, val label: String, val previewHex: Long) {
  FOREST("forest", "Forest", 0xFF0F5132),
  INDIGO("indigo", "Indigo", 0xFF1E3A8A),
  CLAY("terracotta", "Clay", 0xFF9A3412);

  companion object {
    fun fromKey(raw: String?): AccentPreset =
      entries.firstOrNull { it.key == raw } ?: FOREST
  }
}

data class LedgerSemanticColors(
  val accentSoft: Color,
  val accentBorder: Color,
  val accentText: Color,
  val moneyBg: Color,
  val moneyBorder: Color,
  val moneyText: Color,
  val discountBg: Color,
  val discountBorder: Color,
  val discountText: Color,
  val amberBg: Color,
  val amberText: Color,
  val dangerBg: Color,
  val dangerText: Color,
  val borderSubtle: Color,
  val borderStrong: Color,
  val mutedSurface: Color,
  val selectedBg: Color,
  val chipBg: Color,
)

val LocalLedgerColors = staticCompositionLocalOf {
  LedgerSemanticColors(
    accentSoft = ForestLightSoft,
    accentBorder = ForestLightBorder,
    accentText = ForestLight,
    moneyBg = MoneyBgLight,
    moneyBorder = MoneyBorderLight,
    moneyText = MoneyTextLight,
    discountBg = DiscountBgLight,
    discountBorder = DiscountBorderLight,
    discountText = DiscountTextLight,
    amberBg = AmberBgLight,
    amberText = AmberTextLight,
    dangerBg = DangerBgLight,
    dangerText = DangerSolid,
    borderSubtle = PaperBorderSubtle,
    borderStrong = PaperBorderStrong,
    mutedSurface = PaperMuted,
    selectedBg = ForestLightSelected,
    chipBg = PaperChip,
  )
}

private val LedgerShapes = Shapes(
  small = RoundedCornerShape(8.dp),
  medium = RoundedCornerShape(12.dp),
  large = RoundedCornerShape(16.dp),
  extraLarge = RoundedCornerShape(22.dp),
)

@Composable
fun StockLedgerTheme(
  darkTheme: Boolean = false,
  accent: AccentPreset = AccentPreset.FOREST,
  content: @Composable () -> Unit,
) {
  val (primary, onPrimary, accentSoft, accentBorder, accentText, selectedBg) = when {
    !darkTheme && accent == AccentPreset.FOREST -> Sextuple(ForestLight, Color.White, ForestLightSoft, ForestLightBorder, ForestLight, ForestLightSelected)
    !darkTheme && accent == AccentPreset.INDIGO -> Sextuple(IndigoLight, Color.White, IndigoLightSoft, IndigoLightBorder, IndigoLight, IndigoLightSelected)
    !darkTheme && accent == AccentPreset.CLAY -> Sextuple(ClayLight, Color.White, ClayLightSoft, ClayLightBorder, ClayLight, ClayLightSelected)
    darkTheme && accent == AccentPreset.FOREST -> Sextuple(ForestDark, ForestDarkOn, ForestDarkSoft, ForestDarkBorder, Color(0xFF34D399), ForestDarkSelected)
    darkTheme && accent == AccentPreset.INDIGO -> Sextuple(IndigoDark, IndigoDarkOn, IndigoDarkSoft, IndigoDarkBorder, Color(0xFF93C5FD), IndigoDarkSelected)
    else -> Sextuple(ClayDark, ClayDarkOn, ClayDarkSoft, ClayDarkBorder, Color(0xFFFDBA74), ClayDarkSelected)
  }

  val colorScheme = if (darkTheme) {
    darkColorScheme(
      primary = primary,
      onPrimary = onPrimary,
      primaryContainer = accentSoft,
      onPrimaryContainer = accentText,
      secondary = AmberTextDark,
      background = MidnightCanvas,
      onBackground = MidnightTextPrimary,
      surface = MidnightSurface,
      onSurface = MidnightTextPrimary,
      surfaceVariant = MidnightMuted,
      onSurfaceVariant = MidnightTextMuted,
      outline = MidnightBorderStrong,
      outlineVariant = MidnightBorderSubtle,
      error = DangerTextDark,
      onError = MidnightCanvas,
      errorContainer = DangerBgDark,
      onErrorContainer = DangerTextDark,
    )
  } else {
    lightColorScheme(
      primary = primary,
      onPrimary = onPrimary,
      primaryContainer = accentSoft,
      onPrimaryContainer = accentText,
      secondary = AmberBar,
      background = PaperCanvas,
      onBackground = PaperTextPrimary,
      surface = PaperSurface,
      onSurface = PaperTextPrimary,
      surfaceVariant = PaperMuted,
      onSurfaceVariant = PaperTextMuted,
      outline = PaperBorderStrong,
      outlineVariant = PaperBorderSubtle,
      error = DangerSolid,
      onError = Color.White,
      errorContainer = DangerBgLight,
      onErrorContainer = DangerSolid,
    )
  }

  val semantic = if (darkTheme) {
    LedgerSemanticColors(
      accentSoft = accentSoft,
      accentBorder = accentBorder,
      accentText = accentText,
      moneyBg = MoneyBgDark,
      moneyBorder = MoneyBorderDark,
      moneyText = MoneyTextDark,
      discountBg = DiscountBgDark,
      discountBorder = DiscountBorderDark,
      discountText = DiscountTextDark,
      amberBg = AmberBgDark,
      amberText = AmberTextDark,
      dangerBg = DangerBgDark,
      dangerText = DangerTextDark,
      borderSubtle = MidnightBorderSubtle,
      borderStrong = MidnightBorderStrong,
      mutedSurface = MidnightMuted,
      selectedBg = selectedBg,
      chipBg = MidnightChip,
    )
  } else {
    LedgerSemanticColors(
      accentSoft = accentSoft,
      accentBorder = accentBorder,
      accentText = accentText,
      moneyBg = MoneyBgLight,
      moneyBorder = MoneyBorderLight,
      moneyText = MoneyTextLight,
      discountBg = DiscountBgLight,
      discountBorder = DiscountBorderLight,
      discountText = DiscountTextLight,
      amberBg = AmberBgLight,
      amberText = AmberTextLight,
      dangerBg = DangerBgLight,
      dangerText = DangerSolid,
      borderSubtle = PaperBorderSubtle,
      borderStrong = PaperBorderStrong,
      mutedSurface = PaperMuted,
      selectedBg = selectedBg,
      chipBg = PaperChip,
    )
  }

  CompositionLocalProvider(LocalLedgerColors provides semantic) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = StockLedgerTypography,
      shapes = LedgerShapes,
      content = content,
    )
  }
}

private data class Sextuple<A, B, C, D, E, F>(
  val first: A,
  val second: B,
  val third: C,
  val fourth: D,
  val fifth: E,
  val sixth: F,
)

object LedgerTokens {
  val colors: LedgerSemanticColors
    @Composable get() = LocalLedgerColors.current
}

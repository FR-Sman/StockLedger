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
  COBALT("cobalt", "Cobalt", 0xFF2563EB),
  SLATE("slate", "Slate", 0xFF0F172A),
  TEAL("teal", "Teal", 0xFF0D9488);

  companion object {
    fun fromKey(raw: String?): AccentPreset =
      entries.firstOrNull { it.key == raw } ?: COBALT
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
    accentSoft = CobaltLightSoft,
    accentBorder = CobaltLightBorder,
    accentText = CobaltLight,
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
    borderSubtle = SlateBorderSubtle,
    borderStrong = SlateBorderStrong,
    mutedSurface = SlateMuted,
    selectedBg = CobaltLightSelected,
    chipBg = SlateChip,
  )
}

private val LedgerShapes = Shapes(
  small = RoundedCornerShape(6.dp),
  medium = RoundedCornerShape(10.dp),
  large = RoundedCornerShape(14.dp),
  extraLarge = RoundedCornerShape(18.dp),
)

@Composable
fun StockLedgerTheme(
  darkTheme: Boolean = false,
  accent: AccentPreset = AccentPreset.COBALT,
  content: @Composable () -> Unit,
) {
  val (primary, onPrimary, accentSoft, accentBorder, accentText, selectedBg) = when {
    !darkTheme && accent == AccentPreset.COBALT -> Sextuple(CobaltLight, Color.White, CobaltLightSoft, CobaltLightBorder, CobaltLight, CobaltLightSelected)
    !darkTheme && accent == AccentPreset.SLATE -> Sextuple(GraphiteLight, Color.White, GraphiteLightSoft, GraphiteLightBorder, GraphiteLight, GraphiteLightSelected)
    !darkTheme && accent == AccentPreset.TEAL -> Sextuple(TealLight, Color.White, TealLightSoft, TealLightBorder, TealLight, TealLightSelected)
    darkTheme && accent == AccentPreset.COBALT -> Sextuple(CobaltDark, CobaltDarkOn, CobaltDarkSoft, CobaltDarkBorder, CobaltDark, CobaltDarkSelected)
    darkTheme && accent == AccentPreset.SLATE -> Sextuple(GraphiteDark, GraphiteDarkOn, GraphiteDarkSoft, GraphiteDarkBorder, GraphiteDark, GraphiteDarkSelected)
    else -> Sextuple(TealDark, TealDarkOn, TealDarkSoft, TealDarkBorder, TealDark, TealDarkSelected)
  }

  val colorScheme = if (darkTheme) {
    darkColorScheme(
      primary = primary,
      onPrimary = onPrimary,
      primaryContainer = accentSoft,
      onPrimaryContainer = accentText,
      secondary = AmberTextDark,
      background = ObsidianCanvas,
      onBackground = ObsidianTextPrimary,
      surface = ObsidianSurface,
      onSurface = ObsidianTextPrimary,
      surfaceVariant = ObsidianMuted,
      onSurfaceVariant = ObsidianTextMuted,
      outline = ObsidianBorderStrong,
      outlineVariant = ObsidianBorderSubtle,
      error = DangerTextDark,
      onError = ObsidianCanvas,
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
      background = SlateCanvas,
      onBackground = SlateTextPrimary,
      surface = SlateSurface,
      onSurface = SlateTextPrimary,
      surfaceVariant = SlateMuted,
      onSurfaceVariant = SlateTextMuted,
      outline = SlateBorderStrong,
      outlineVariant = SlateBorderSubtle,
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
      borderSubtle = ObsidianBorderSubtle,
      borderStrong = ObsidianBorderStrong,
      mutedSurface = ObsidianMuted,
      selectedBg = selectedBg,
      chipBg = ObsidianChip,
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
      borderSubtle = SlateBorderSubtle,
      borderStrong = SlateBorderStrong,
      mutedSurface = SlateMuted,
      selectedBg = selectedBg,
      chipBg = SlateChip,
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

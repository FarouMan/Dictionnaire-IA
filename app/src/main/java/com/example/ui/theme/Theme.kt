package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Immutable
data class GlassTokens(
  val isDark: Boolean,
  val useMaterialYou: Boolean,
  val paneTop: Color,
  val paneBottom: Color,
  val paneElevatedTop: Color,
  val paneElevatedBottom: Color,
  val rimBright: Color,
  val rimSoft: Color,
  val dividerHairline: Color,
  val dockFill: Color,
  val lensFillTop: Color,
  val lensFillBottom: Color,
  val lensRim: Color,
  val sheetSurface: Color,
)

val LocalGlassTokens = staticCompositionLocalOf { LightSoftGlassTokens }

private val DarkSoftGlassTokens =
  GlassTokens(
    isDark = true,
    useMaterialYou = false,
    paneTop = Color(0x22FFFFFF),
    paneBottom = Color(0x10FFFFFF),
    paneElevatedTop = Color(0x2CFFFFFF),
    paneElevatedBottom = Color(0x16FFFFFF),
    rimBright = Color(0x3DFFFFFF),
    rimSoft = Color(0x1EFFFFFF),
    dividerHairline = Color(0x24FFFFFF),
    dockFill = Color(0xE01B2127),
    lensFillTop = Color(0x3084BFB0),
    lensFillBottom = Color(0x1C9CB4C4),
    lensRim = Color(0x45FFFFFF),
    sheetSurface = Color(0xF51A2026),
  )

private val LightSoftGlassTokens =
  GlassTokens(
    isDark = false,
    useMaterialYou = false,
    paneTop = Color(0xC8FFFFFF),
    paneBottom = Color(0x98F2F5F2),
    paneElevatedTop = Color(0xE6FFFFFF),
    paneElevatedBottom = Color(0xB8EDF2EE),
    rimBright = Color(0xFFFFFFFF),
    rimSoft = Color(0x88D0D9D4),
    dividerHairline = Color(0x281C2321),
    dockFill = Color(0xE8EEF2EE),
    lensFillTop = Color(0xFFFFFFFF),
    lensFillBottom = Color(0xCCE0ECE7),
    lensRim = Color(0xFFFFFFFF),
    sheetSurface = Color(0xF8F5F7F4),
  )

private val DarkColorScheme =
  darkColorScheme(
    primary = SageDarkPrimary,
    onPrimary = MatteCharcoalBg,
    primaryContainer = Color(0xFF28433D),
    onPrimaryContainer = Color(0xFFCDE8E0),
    secondary = SlateDarkSecondary,
    onSecondary = MatteCharcoalBg,
    secondaryContainer = Color(0xFF2B3A45),
    onSecondaryContainer = Color(0xFFD5E3ED),
    tertiary = WarmSandTertiary,
    onTertiary = MatteCharcoalBg,
    background = MatteCharcoalBg,
    onBackground = SoftDarkInk,
    surface = MatteCharcoalSurface,
    onSurface = SoftDarkInk,
    surfaceContainerLowest = Color(0xFF121518),
    surfaceContainerLow = Color(0xFF1C2126),
    surfaceContainer = MatteCharcoalSurface,
    surfaceContainerHigh = MatteCharcoalCard,
    surfaceVariant = Color(0xFF283037),
    onSurfaceVariant = SoftDarkInkMuted,
    outline = SoftDarkOutline,
    outlineVariant = Color(0xFF2A3138),
    error = SoftTagCoralDark,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = SagePrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD7E8E2),
    onPrimaryContainer = Color(0xFF14362E),
    secondary = SlateSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCE5EC),
    onSecondaryContainer = Color(0xFF1C2D38),
    tertiary = WarmTerracotta,
    onTertiary = Color.White,
    background = SoftPaperBg,
    onBackground = SoftInk,
    surface = SoftPaperSurface,
    onSurface = SoftInk,
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = SoftPaperCard,
    surfaceContainer = SoftPaperSurface,
    surfaceContainerHigh = Color(0xFFE5EAE4),
    surfaceVariant = Color(0xFFE1E6E0),
    onSurfaceVariant = SoftInkMuted,
    outline = SoftOutline,
    outlineVariant = Color(0xFFE0E5DF),
    error = SoftTagCoral,
  )

val LexiGlassShapes =
  Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp),
  )

@Composable
fun LexiGlassTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  useMaterialYou: Boolean = true,
  content: @Composable () -> Unit,
) {
  val context = LocalContext.current
  val colorScheme =
    when {
      useMaterialYou && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }
      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  val baseGlass = if (darkTheme) DarkSoftGlassTokens else LightSoftGlassTokens
  val glassTokens = baseGlass.copy(useMaterialYou = useMaterialYou)

  CompositionLocalProvider(LocalGlassTokens provides glassTokens) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = Typography,
      shapes = LexiGlassShapes,
      content = content,
    )
  }
}

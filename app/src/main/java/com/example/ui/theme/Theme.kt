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

@Immutable
data class GlassTokens(
  val isDark: Boolean,
  val glassFillTop: Color,
  val glassFillBottom: Color,
  val glassElevatedTop: Color,
  val glassElevatedBottom: Color,
  val borderHighlight: Color,
  val borderMid: Color,
  val borderShadow: Color,
  val innerGlow: Color,
  val navCapsuleBg: Color,
  val activePillStart: Color,
  val activePillEnd: Color,
  val backdropOverlay: Color,
)

val LocalGlassTokens = staticCompositionLocalOf {
  DarkGlassTokens
}

private val DarkGlassTokens =
  GlassTokens(
    isDark = true,
    glassFillTop = Color(0x2EFFFFFF),
    glassFillBottom = Color(0x1493C5FD),
    glassElevatedTop = Color(0x42FFFFFF),
    glassElevatedBottom = Color(0x1E60A5FA),
    borderHighlight = Color(0x88FFFFFF),
    borderMid = Color(0x447DD3FC),
    borderShadow = Color(0x1FFFFFFF),
    innerGlow = Color(0x2838BDF8),
    navCapsuleBg = Color(0xCC0C1D35),
    activePillStart = Color(0x5538BDF8),
    activePillEnd = Color(0x443B82F6),
    backdropOverlay = Color(0x99061020),
  )

private val LightGlassTokens =
  GlassTokens(
    isDark = false,
    glassFillTop = Color(0xCCFFFFFF),
    glassFillBottom = Color(0x99E0F2FE),
    glassElevatedTop = Color(0xE6FFFFFF),
    glassElevatedBottom = Color(0xB8DBEAFE),
    borderHighlight = Color(0xFFFFFFFF),
    borderMid = Color(0x99BAE6FD),
    borderShadow = Color(0x440284C7),
    innerGlow = Color(0x330284C7),
    navCapsuleBg = Color(0xDCF0F9FF),
    activePillStart = Color(0x440284C7),
    activePillEnd = Color(0x334F46E5),
    backdropOverlay = Color(0x88E8F4FC),
  )

private val DarkColorScheme =
  darkColorScheme(
    primary = ArcticCyan,
    onPrimary = GlacierDeep,
    primaryContainer = Color(0xFF0E3A5C),
    onPrimaryContainer = ArcticCyanBright,
    secondary = AuroraViolet,
    onSecondary = GlacierDeep,
    secondaryContainer = Color(0xFF281D4D),
    onSecondaryContainer = Color(0xFFDDD6FE),
    tertiary = FrostMint,
    onTertiary = GlacierDeep,
    background = GlacierDeep,
    onBackground = Color(0xFFF1F5F9),
    surface = GlacierMidnight,
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFF152946),
    onSurfaceVariant = Color(0xFFBBD0E8),
    outline = Color(0x557DD3FC),
    error = RoseCoral,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = SapphireDeep,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD0ECFF),
    onPrimaryContainer = Color(0xFF042D4A),
    secondary = IndigoAccent,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0E7FF),
    onSecondaryContainer = Color(0xFF1E1B4B),
    tertiary = Color(0xFF0D9488),
    onTertiary = Color.White,
    background = FrostSky,
    onBackground = DeepInk,
    surface = FrostPearl,
    onSurface = DeepInk,
    surfaceVariant = Color(0xFFDCECFB),
    onSurfaceVariant = SlateInk,
    outline = Color(0x770284C7),
    error = Color(0xFFE11D48),
  )

val LexiGlassShapes =
  Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp),
  )

@Composable
fun LexiGlassTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val glassTokens = if (darkTheme) DarkGlassTokens else LightGlassTokens

  CompositionLocalProvider(LocalGlassTokens provides glassTokens) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = Typography,
      shapes = LexiGlassShapes,
      content = content,
    )
  }
}

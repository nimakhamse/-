package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.example.core.model.AppThemeMode

private val LightColorScheme = lightColorScheme(
  primary = HerbGreenPrimaryLight,
  onPrimary = OnHerbGreenLight,
  primaryContainer = HerbGreenContainerLight,
  onPrimaryContainer = OnHerbGreenContainerLight,
  secondary = SaffronSecondaryLight,
  onSecondary = OnSaffronLight,
  secondaryContainer = SaffronContainerLight,
  onSecondaryContainer = OnSaffronContainerLight,
  tertiary = TerracottaTertiaryLight,
  onTertiary = OnTerracottaLight,
  tertiaryContainer = TerracottaContainerLight,
  onTertiaryContainer = OnTerracottaContainerLight,
  background = CreamBackgroundLight,
  onBackground = OnCreamLight,
  surface = CreamSurfaceLight,
  onSurface = OnCreamLight,
  surfaceVariant = CreamSurfaceVariantLight,
  onSurfaceVariant = OnCreamSurfaceVariantLight,
  surfaceContainerLow = CreamSurfaceContainerLowLight,
  surfaceContainer = CreamSurfaceContainerLight,
  surfaceContainerHigh = CreamSurfaceContainerHighLight,
  outline = OutlineLight,
  outlineVariant = OutlineVariantLight,
  error = ErrorLight,
  errorContainer = ErrorContainerLight,
  onErrorContainer = OnErrorContainerLight,
)

private val DarkColorScheme = darkColorScheme(
  primary = HerbGreenPrimaryDark,
  onPrimary = OnHerbGreenDark,
  primaryContainer = HerbGreenContainerDark,
  onPrimaryContainer = OnHerbGreenContainerDark,
  secondary = SaffronSecondaryDark,
  onSecondary = OnSaffronDark,
  secondaryContainer = SaffronContainerDark,
  onSecondaryContainer = OnSaffronContainerDark,
  tertiary = TerracottaTertiaryDark,
  onTertiary = OnTerracottaDark,
  tertiaryContainer = TerracottaContainerDark,
  onTertiaryContainer = OnTerracottaContainerDark,
  background = CharcoalBackgroundDark,
  onBackground = OnCharcoalDark,
  surface = CharcoalSurfaceDark,
  onSurface = OnCharcoalDark,
  surfaceVariant = CharcoalSurfaceVariantDark,
  onSurfaceVariant = OnCharcoalSurfaceVariantDark,
  surfaceContainerLow = CharcoalSurfaceContainerLowDark,
  surfaceContainer = CharcoalSurfaceContainerDark,
  surfaceContainerHigh = CharcoalSurfaceContainerHighDark,
  outline = OutlineDark,
  outlineVariant = OutlineVariantDark,
  error = ErrorDark,
  errorContainer = ErrorContainerDark,
  onErrorContainer = OnErrorContainerDark,
)

val AppShapes = Shapes(
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(24.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun MyPantryTheme(
  themeMode: AppThemeMode = AppThemeMode.SYSTEM,
  content: @Composable () -> Unit,
) {
  val isDark = when (themeMode) {
    AppThemeMode.LIGHT -> false
    AppThemeMode.DARK -> true
    AppThemeMode.SYSTEM -> isSystemInDarkTheme()
  }

  MaterialTheme(
    colorScheme = if (isDark) DarkColorScheme else LightColorScheme,
    typography = Typography,
    shapes = AppShapes,
    content = content,
  )
}

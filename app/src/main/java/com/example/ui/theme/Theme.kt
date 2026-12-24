package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightNavyColorScheme = lightColorScheme(
  primary = NavyDeep,
  onPrimary = PureWhite,
  primaryContainer = SkySoftContainer,
  onPrimaryContainer = SkyTextOnSoft,
  secondary = SkyAccent,
  onSecondary = PureWhite,
  secondaryContainer = Color(0xFFDBEAFE),
  onSecondaryContainer = NavyDeep,
  tertiary = SkyLight,
  onTertiary = NavyDeep,
  background = IceBackground,
  onBackground = TextNavy,
  surface = PureWhite,
  onSurface = TextNavy,
  surfaceVariant = SurfaceMuted,
  onSurfaceVariant = TextSlate,
  outline = BorderLight,
  error = CoralError,
  onError = PureWhite
)

private val DarkNavyColorScheme = darkColorScheme(
  primary = SkyLight,
  onPrimary = NavyDeep,
  primaryContainer = NavyElevated,
  onPrimaryContainer = PureWhite,
  secondary = SkyAccent,
  onSecondary = PureWhite,
  secondaryContainer = NavySurface,
  onSecondaryContainer = SkySoftContainer,
  tertiary = SkySoftContainer,
  onTertiary = NavyDeep,
  background = NavyDeep,
  onBackground = PureWhite,
  surface = NavyPrimary,
  onSurface = PureWhite,
  surfaceVariant = NavySurface,
  onSurfaceVariant = Color(0xFFCBD5E1),
  outline = Color(0xFF284870),
  error = CoralError,
  onError = PureWhite
)

private val MasseillanShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(22.dp)
)

@Composable
fun MasseillanTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit
) {
  val colorScheme = if (darkTheme) DarkNavyColorScheme else LightNavyColorScheme
  MaterialTheme(
    colorScheme = colorScheme,
    typography = MasseillanTypography,
    shapes = MasseillanShapes,
    content = content
  )
}

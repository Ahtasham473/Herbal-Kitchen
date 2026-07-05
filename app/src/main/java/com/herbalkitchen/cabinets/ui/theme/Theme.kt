package com.herbalkitchen.cabinets.ui.theme

import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val HerbalColorScheme = darkColorScheme(
  primary = HerbalGoldAccent,
  onPrimary = Color.White,
  secondary = HerbalForestGreen,
  onSecondary = HerbalBeigeText,
  tertiary = HerbalGoldLight,
  background = HerbalDarkGreen,
  onBackground = HerbalBeigeText,
  surface = HerbalMediumGreen,
  onSurface = HerbalBeigeText,
  surfaceVariant = HerbalBeigeContainer,
  onSurfaceVariant = HerbalCardTextDark
)

@Composable
fun HerbalKitchenTheme(
  darkTheme: Boolean = true,
  dynamicColor: Boolean = false, // Set to false to preserve brand identity
  content: @Composable () -> Unit,
) {
  val colorScheme = if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
    val context = LocalContext.current
    if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
  } else {
    HerbalColorScheme
  }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    content = content
  )
}

package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(
    primary = DarkSportGreen,
    secondary = BentoHighlightBg,
    tertiary = GoldAccent,
    background = DarkDeepPitch,
    surface = DarkDarkCard,
    surfaceVariant = Color(0xFF2E2442),
    onBackground = Color(0xFFFDF8F8),
    onSurface = Color(0xFFFDF8F8),
    outline = DarkMatchBorder
  )

private val LightColorScheme =
  lightColorScheme(
    primary = SportGreen,
    secondary = BentoHighlightBg,
    tertiary = BentoPaleBg,
    background = DeepPitch,
    surface = DarkCard,
    surfaceVariant = BentoSubtleBg,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    outline = MatchBorder
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Disable dynamic system color to consistently reveal the Bento brand palette
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }

      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    content = content
  )
}

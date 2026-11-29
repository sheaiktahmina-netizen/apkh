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
    primary = EmeraldPrimary,
    onPrimary = DeepEmeraldBg,
    secondary = GoldAccent,
    onSecondary = DeepEmeraldBg,
    background = DeepEmeraldBg,
    onBackground = TextLight,
    surface = EmeraldSurface,
    onSurface = TextLight,
    surfaceVariant = EmeraldSurfaceVariant,
    onSurfaceVariant = TextMuted,
    error = ErrorRed,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    secondary = GoldAccent,
    onSecondary = DeepEmeraldBg,
    background = LightBg,
    onBackground = OnLight,
    surface = LightSurface,
    onSurface = OnLight,
    onSurfaceVariant = Color(0xFF3E5B52),
    error = ErrorRed,
  )

@Composable
fun NamajYrTheme(
  darkTheme: Boolean = true,
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val isDark = darkTheme || isSystemInDarkTheme()
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }

      isDark -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}

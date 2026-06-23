package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val CyberpunkColorScheme = darkColorScheme(
  primary = NeonGreen,
  secondary = NeonPurple,
  tertiary = NeonPurpleLight,
  background = CyberBlack,
  surface = CyberDarkCard,
  onPrimary = CyberBlack,
  onSecondary = TextWhite,
  onBackground = TextWhite,
  onSurface = TextWhite
)

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true, // Force dark theme for cyberpunk look
  dynamicColor: Boolean = false, // Disable dynamic colors to maintain fintech branding
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = CyberpunkColorScheme,
    typography = Typography,
    content = content
  )
}

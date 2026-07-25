package com.example.carmusic.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColors = darkColorScheme(primary = Color(0xFF1DB954), background = Color.Black, surface = Color(0xFF121212), onPrimary = Color.Black, onBackground = Color.White, onSurface = Color.White)
@Composable fun CarMusicTheme(content: @Composable () -> Unit) = MaterialTheme(colorScheme = DarkColors, typography = Typography(), content = content)

package com.example.campus360.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brightness4
import androidx.compose.material.icons.filled.Brightness7
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.campus360.ui.theme.ThemeMode

/**
 * ThemeToggleButton - A button to toggle between light/dark/system theme modes
 */
@Composable
fun ThemeToggleButton(
    currentTheme: ThemeMode,
    onThemeChanged: (ThemeMode) -> Unit,
    tint: Color = Color.White
) {
    IconButton(onClick = {
        val nextTheme = when (currentTheme) {
            ThemeMode.LIGHT -> ThemeMode.DARK
            ThemeMode.DARK -> ThemeMode.LIGHT
            ThemeMode.SYSTEM -> ThemeMode.LIGHT // fallback; system entry no longer used
        }
        onThemeChanged(nextTheme)
    }) {
        Icon(
            imageVector = when (currentTheme) {
                ThemeMode.LIGHT -> Icons.Default.Brightness7      // Sun icon
                ThemeMode.DARK -> Icons.Default.Brightness4       // Moon icon
                ThemeMode.SYSTEM -> Icons.Default.Brightness7
            },
            contentDescription = "Toggle theme",
            tint = tint
        )
    }
}

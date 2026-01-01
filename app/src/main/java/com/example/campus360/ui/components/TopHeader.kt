package com.example.campus360.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.campus360.ui.theme.ThemeMode

@Composable
fun TopHeader(
    title: String,
    currentTheme: ThemeMode? = null,
    onThemeChanged: ((ThemeMode) -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                color = MaterialTheme.colorScheme.onPrimary,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            if (currentTheme != null && onThemeChanged != null) {
                ThemeToggleButton(
                    currentTheme = currentTheme,
                    onThemeChanged = onThemeChanged,
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}

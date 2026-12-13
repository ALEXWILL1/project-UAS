package com.example.restoran.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Light = lightColorScheme(
    primary = Color(0xFFB5451F), onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDBCF), onPrimaryContainer = Color(0xFF3A0B00),
    secondaryContainer = Color(0xFFFFDBCF), onSecondaryContainer = Color(0xFF3A0B00),
    background = Color(0xFFFFF8F5), surface = Color(0xFFFFF8F5),
    surfaceContainer = Color(0xFFFCEBE4), surfaceContainerHighest = Color(0xFFF6E3DB)
)
private val Dark = darkColorScheme(
    primary = Color(0xFFFFB59C), onPrimary = Color(0xFF5F1600),
    primaryContainer = Color(0xFF862200), onPrimaryContainer = Color(0xFFFFDBCF),
    secondaryContainer = Color(0xFF5D4035), onSecondaryContainer = Color(0xFFFFDBCF)
)

@Composable
fun RestoranTheme(content: @Composable () -> Unit) =
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) Dark else Light, content = content)

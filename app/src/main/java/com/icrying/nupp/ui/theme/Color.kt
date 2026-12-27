package com.example.nupp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)

val ColorScheme.successContainer: Color
    @Composable get() = if (isSystemInDarkTheme()) Color(0xFF0F5223) else Color(0xFF1EA94A)

val ColorScheme.onSuccessContainer: Color
    @Composable get() = if (isSystemInDarkTheme()) Color(0xFFC4EED0) else Color(0xFF072711)

val ColorScheme.warningContainer: Color
    @Composable get() = if (isSystemInDarkTheme()) Color(0xFF5D4200) else Color(0xFFFFE082)

val ColorScheme.onWarningContainer: Color
    @Composable get() = if (isSystemInDarkTheme()) Color(0xFFFFE082) else Color(0xFF3E2700)
package com.nammyantra.app.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Brand colors matching the HTML app
val GreenPrimary    = Color(0xFF2D6A2D)
val GreenDark       = Color(0xFF1B4D1B)
val GreenLight      = Color(0xFFEAF3DE)
val GreenMid        = Color(0xFF3B6D11)
val AmberBg         = Color(0xFFFAEEDA)
val AmberDark       = Color(0xFF633806)
val RedLight        = Color(0xFFFAECE7)
val RedDark         = Color(0xFF993C1D)
val SurfaceBg       = Color(0xFFF2F5EE)
val Surface         = Color(0xFFFFFFFF)
val TextPrimary     = Color(0xFF1A1A1A)
val TextMuted       = Color(0xFF6B7280)
val BorderColor     = Color(0xFFE5E7EB)

private val LightColorScheme = lightColorScheme(
    primary         = GreenPrimary,
    onPrimary       = Color.White,
    primaryContainer = GreenLight,
    onPrimaryContainer = GreenDark,
    secondary       = GreenMid,
    background      = SurfaceBg,
    surface         = Surface,
    onBackground    = TextPrimary,
    onSurface       = TextPrimary,
    outline         = BorderColor,
    error           = RedDark,
    errorContainer  = RedLight
)

@Composable
fun NammaYantraTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        content = content
    )
}

package com.example.a216675_wan_project1.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary            = Green40,
    onPrimary          = Color.White,
    primaryContainer   = GreenContainer,
    onPrimaryContainer = OnGreenContainer,
    secondary          = Green30,
    onSecondary        = Color.White,
    background         = Green99,
    onBackground       = Neutral10,
    surface            = Color.White,
    onSurface          = Neutral10,
    surfaceVariant     = NeutralVariant90,
    onSurfaceVariant   = NeutralVariant30,
    outline            = NeutralVariant50,
    error              = Color(0xFFB00020),
)

@Composable
fun A216675_Wan_Project1Theme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography  = Typography,
        content     = content
    )
}
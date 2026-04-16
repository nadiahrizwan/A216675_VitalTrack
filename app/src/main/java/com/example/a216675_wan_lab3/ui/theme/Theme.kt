package com.example.a216675_wan_lab3.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary            = Green40,
    onPrimary          = Color.White, //color atas text
    primaryContainer   = GreenContainer, // daily summary
    onPrimaryContainer = OnGreenContainer,
    secondary          = Green30,
    onSecondary        = Color.White,
    background         = Green99,
    onBackground       = Neutral10,
    surface            = Color.White, //card container
    onSurface          = Neutral10,
    surfaceVariant     = NeutralVariant90,
    onSurfaceVariant   = NeutralVariant30,
    outline            = NeutralVariant50,
)

@Composable
fun A216675_Wan_Lab3Theme(content: @Composable () -> Unit) {
    MaterialTheme(   // all composable use this theme globally
        colorScheme = LightColorScheme,
        typography  = Typography,
        content     = content
    )
}
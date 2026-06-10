package com.cecar.smartbook.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val SmartBookColorScheme = lightColorScheme(
    primary = RojoInstitucional,
    onPrimary = Blanco,
    secondary = AzulOscuro,
    onSecondary = Blanco,
    background = Blanco,
    onBackground = GrisClaro, // Using 0xFF2C3E50 for text as it's dark
    surface = FondoTablas,
    onSurface = AzulOscuro,
    outline = GrisMedio
)

@Composable
fun SmartBookTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SmartBookColorScheme,
        typography = Typography,
        content = content
    )
}
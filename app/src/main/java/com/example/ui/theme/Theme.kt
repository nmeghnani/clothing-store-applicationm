package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val ProfessionalColorScheme = lightColorScheme(
    primary = PrimaryPurple,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    primaryContainer = SoftLavenderContainer,
    onPrimaryContainer = DarkPurpleText,
    secondary = PrimaryPurple,
    onSecondary = androidx.compose.ui.graphics.Color.White,
    background = BackgroundLight,
    onBackground = TextDark,
    surface = androidx.compose.ui.graphics.Color.White,
    onSurface = TextDark,
    surfaceVariant = SoftGreyCard,
    onSurfaceVariant = SubtextDark,
    outline = BorderNeutral,
    error = ErrorRed
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ProfessionalColorScheme,
        typography = Typography,
        content = content
    )
}

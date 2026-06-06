package com.example.techglobalnews.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val TgnLightColorScheme = lightColorScheme(
    primary = TgnNavy,
    onPrimary = TgnSurface,
    primaryContainer = TgnSurfaceVariant,
    onPrimaryContainer = TgnNavy,

    secondary = TgnCyan,
    onSecondary = TgnNavy,
    secondaryContainer = TgnLightBlue,
    onSecondaryContainer = TgnNavy,

    background = TgnBackground,
    onBackground = TgnTextPrimary,

    surface = TgnSurface,
    onSurface = TgnTextPrimary,

    surfaceVariant = TgnSurfaceVariant,
    onSurfaceVariant = TgnTextSecondary,

    outline = TgnOutline,
    error = androidx.compose.ui.graphics.Color(0xFFB3261E)
)

private val TgnShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun TechGlobalNewsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = TgnLightColorScheme,
        typography = TgnTypography,
        shapes = TgnShapes,
        content = content
    )
}
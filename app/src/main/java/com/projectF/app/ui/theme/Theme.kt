package com.projectF.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.dp

private val ProjectFColorScheme = darkColorScheme(
    primary = PfTeal,
    onPrimary = PfOnTeal,
    secondary = PfTeal,
    onSecondary = PfOnTeal,
    background = PfBackground,
    onBackground = PfTextPrimary,
    surface = PfSurface,
    onSurface = PfTextPrimary,
    surfaceVariant = PfSurfaceVariant,
    onSurfaceVariant = PfTextSecondary,
    outline = PfOutline,
    error = PfHpRed
)

private val ProjectFShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun ProjectFTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ProjectFColorScheme,
        typography = Typography,
        shapes = ProjectFShapes
    ) {
        // Default text/icon color for everything that is not inside a Surface.
        // Without this, plain Text() is drawn black on our dark background.
        CompositionLocalProvider(
            LocalContentColor provides PfTextPrimary,
            content = content
        )
    }
}

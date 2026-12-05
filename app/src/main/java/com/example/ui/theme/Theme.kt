package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val ArcaneColorScheme = darkColorScheme(
    primary = AstralGold,
    onPrimary = SpiralMidnight,
    primaryContainer = ArcaneSurfaceElevated,
    onPrimaryContainer = ParchmentCream,
    secondary = ManaCyan,
    onSecondary = SpiralMidnight,
    secondaryContainer = Color(0xFF133A5C),
    onSecondaryContainer = Color(0xFFBAE6FD),
    tertiary = FireAmber,
    onTertiary = SpiralMidnight,
    background = SpiralMidnight,
    onBackground = ParchmentCream,
    surface = ArcaneIndigo,
    onSurface = ParchmentCream,
    surfaceVariant = ArcaneSurface,
    onSurfaceVariant = MutedLilac,
    outline = Color(0xFF4B438F),
    error = HealthCrimson,
    onError = Color.White
)

private val ArcaneShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp)
)

@Composable
fun ArcaneTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ArcaneColorScheme,
        typography = ArcaneTypography,
        shapes = ArcaneShapes,
        content = content
    )
}

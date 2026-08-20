package br.com.valmir.eventshow.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = Color(0xFF1A1B1E),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFF0F766E),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFCCF1EC),
    onSecondaryContainer = Color(0xFF06413C),
    background = Color(0xFFFAFAFA),
    onBackground = Color(0xFF1A1B1E),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1A1B1E),
    surfaceVariant = Color(0xFFF1F1F2),
    onSurfaceVariant = Color(0xFF55565B),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF7F7F8),
    surfaceContainer = Color(0xFFF4F4F5),
    surfaceContainerHigh = Color(0xFFEFEFF0),
    surfaceContainerHighest = Color(0xFFE9E9EA),
    outline = Color(0xFFD6D6DA),
    outlineVariant = Color(0xFFE8E8EA),
    error = Color(0xFFB3261E),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFE9E9EC),
    onPrimary = Color(0xFF1A1B1E),
    secondary = Color(0xFF2DD4BF),
    onSecondary = Color(0xFF00332E),
    secondaryContainer = Color(0xFF0B4F49),
    onSecondaryContainer = Color(0xFFB9EFE8),
    background = Color(0xFF121316),
    onBackground = Color(0xFFE9E9EC),
    surface = Color(0xFF1B1C20),
    onSurface = Color(0xFFE9E9EC),
    surfaceVariant = Color(0xFF26272C),
    onSurfaceVariant = Color(0xFFA5A6AC),
    surfaceContainerLowest = Color(0xFF0E0F11),
    surfaceContainerLow = Color(0xFF191A1D),
    surfaceContainer = Color(0xFF1F2024),
    surfaceContainerHigh = Color(0xFF26272C),
    surfaceContainerHighest = Color(0xFF2C2D31),
    outline = Color(0xFF3D3E44),
    outlineVariant = Color(0xFF2C2D33),
    error = Color(0xFFF2B8B5),
)

private val AppTypography = Typography().run {
    copy(
        headlineMedium = headlineMedium.copy(fontWeight = FontWeight.SemiBold),
        headlineSmall = headlineSmall.copy(fontWeight = FontWeight.SemiBold),
        titleLarge = titleLarge.copy(fontWeight = FontWeight.SemiBold),
        titleMedium = titleMedium.copy(fontWeight = FontWeight.SemiBold),
    )
}

private val AppShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
)

@Composable
fun EventShowTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}

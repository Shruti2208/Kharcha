package com.example.kharcha.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = DustyRose,
    onPrimary = Color.White,
    primaryContainer = LightRose,
    onPrimaryContainer = DeepRose,
    secondary = SoftMauve,
    onSecondary = DarkPlum,
    secondaryContainer = PaleMauve,
    onSecondaryContainer = DarkPlum,
    tertiary = ChampagneGold,
    onTertiary = DarkPlum,
    tertiaryContainer = PaleGold,
    onTertiaryContainer = DeepGold,
    background = BlushBackground,
    onBackground = DarkPlum,
    surface = BlushSurface,
    onSurface = DarkPlum,
    surfaceVariant = BlushSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    surfaceContainer = BlushCard,
    outline = TextSecondary,
    outlineVariant = BlushBorder,
    inverseSurface = DarkBlushSurface,
    inverseOnSurface = PaleMauve,
    inversePrimary = LightRose,
)

private val DarkColorScheme = darkColorScheme(
    primary = LightRose,
    onPrimary = DeepRose,
    primaryContainer = DeepRose,
    onPrimaryContainer = LightRose,
    secondary = SoftMauve,
    onSecondary = DarkPlum,
    secondaryContainer = DarkMauveContainer,
    onSecondaryContainer = PaleMauve,
    tertiary = ChampagneGold,
    onTertiary = DarkPlum,
    tertiaryContainer = DeepGold,
    onTertiaryContainer = PaleGold,
    background = DarkBlushBackground,
    onBackground = PaleMauve,
    surface = DarkBlushSurface,
    onSurface = PaleMauve,
    surfaceVariant = DarkBlushSurfaceVariant,
    onSurfaceVariant = LightRose,
    surfaceContainer = DarkBlushSurfaceVariant,
    outline = MutedText,
    outlineVariant = TextSecondary,
    inverseSurface = BlushSurface,
    inverseOnSurface = DarkPlum,
    inversePrimary = DustyRose,
)

@Composable
fun KharchaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}

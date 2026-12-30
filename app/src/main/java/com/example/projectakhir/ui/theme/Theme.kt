package com.example.projectakhir.ui.theme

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

private val DarkColorScheme = darkColorScheme(
    primary = BakeryDarkPrimary,
    onPrimary = BakeryDarkOnPrimary,
    primaryContainer = BakeryDarkPrimaryContainer,
    onPrimaryContainer = BakerySoftRose,
    secondary = BakeryDarkSecondary,
    onSecondary = BakeryDarkOnSecondary,
    secondaryContainer = BakeryDarkSurfaceVariant,
    onSecondaryContainer = BakeryCaramelSoft,
    tertiary = BakeryBrickRed,
    onTertiary = Color.White,
    background = BakeryDarkBackground,
    onBackground = BakeryDarkText,
    surface = BakeryDarkSurface,
    onSurface = BakeryDarkText,
    surfaceVariant = BakeryDarkSurfaceVariant,
    onSurfaceVariant = BakeryDarkTextMuted,
    outline = BakeryDarkOutline,
    outlineVariant = BakeryDarkSurfaceVariant,
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF8C1D18),
    onErrorContainer = BakeryErrorSoft
)

private val LightColorScheme = lightColorScheme(
    primary = BakeryMaroon,
    onPrimary = Color.White,
    primaryContainer = BakerySoftRose,
    onPrimaryContainer = BakeryDeepMaroon,
    secondary = BakeryToastedCrust,
    onSecondary = Color.White,
    secondaryContainer = BakeryCaramelSoft,
    onSecondaryContainer = Color(0xFF5A3408),
    tertiary = BakeryBrickRed,
    onTertiary = Color.White,
    tertiaryContainer = BakeryCreamMuted,
    onTertiaryContainer = BakeryEspresso,
    background = BakeryCream,
    onBackground = BakeryEspresso,
    surface = BakeryCream,
    onSurface = BakeryEspresso,
    surfaceVariant = BakeryCreamMuted,
    onSurfaceVariant = BakeryCocoa,
    outline = BakeryBorder,
    outlineVariant = BakeryCreamMuted,
    error = BakeryError,
    onError = Color.White,
    errorContainer = BakeryErrorSoft,
    onErrorContainer = Color(0xFF6D1510)
)

@Composable
fun ProjectAkhirTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dimatikan agar palet maroon & krem DailyBakery selalu tampil di Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
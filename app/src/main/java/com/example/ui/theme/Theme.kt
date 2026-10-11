package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = ChampagneGold,
    onPrimary = NavyDark,
    primaryContainer = NavySurfaceLight,
    onPrimaryContainer = ChampagneGoldLight,
    secondary = ChampagneGoldLight,
    onSecondary = NavyDark,
    secondaryContainer = NavySurface,
    onSecondaryContainer = ChampagneGold,
    tertiary = EmeraldPaid,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldDark,
    onTertiaryContainer = EmeraldLight,
    error = CrimsonUnpaid,
    onError = Color.White,
    errorContainer = CrimsonDark,
    onErrorContainer = CrimsonLight,
    background = DarkBackground,
    onBackground = TextPrimaryDark,
    surface = DarkSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = TextSecondaryDark,
    outline = BorderDark
)

private val LightColorScheme = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = Color.White,
    primaryContainer = NavySurfaceLight,
    onPrimaryContainer = ChampagneGoldLight,
    secondary = ChampagneGold,
    onSecondary = NavyDark,
    secondaryContainer = IvorySurfaceVariant,
    onSecondaryContainer = NavyPrimary,
    tertiary = EmeraldPaid,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldLight,
    onTertiaryContainer = EmeraldDark,
    error = CrimsonUnpaid,
    onError = Color.White,
    errorContainer = CrimsonLight,
    onErrorContainer = CrimsonDark,
    background = IvoryBackground,
    onBackground = TextPrimaryLight,
    surface = IvorySurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = IvorySurfaceVariant,
    onSurfaceVariant = TextSecondaryLight,
    outline = BorderLight
)

@Composable
fun BudgetWiseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

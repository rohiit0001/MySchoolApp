package com.example.myschool.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = IndigoPrimary,
    onPrimary = Color.White,
    primaryContainer = IndigoLightContainer,
    onPrimaryContainer = OnIndigoContainer,
    secondary = IconPurple,
    onSecondary = Color.White,
    tertiary = IconGreen,
    onTertiary = Color.White,
    background = SoftLavenderBg,
    onBackground = TextPrimaryDark,
    surface = PureWhiteCard,
    onSurface = TextPrimaryDark,
    surfaceVariant = Color(0xFFF0ECF9),
    onSurfaceVariant = TextMutedGrey
)

private val DarkColorScheme = darkColorScheme(
    primary = IndigoPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF2D2B6B),
    onPrimaryContainer = IndigoLightContainer,
    secondary = IconPurple,
    onSecondary = Color.White,
    tertiary = IconGreen,
    onTertiary = Color.White,
    background = Color(0xFF13112E),
    onBackground = Color(0xFFF3F0FA),
    surface = Color(0xFF1E1A4D),
    onSurface = Color(0xFFF3F0FA),
    surfaceVariant = Color(0xFF2A2660),
    onSurfaceVariant = Color(0xFFA5A2C5)
)

@Composable
fun MySchoolTheme(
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

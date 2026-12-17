package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.model.SiteLanguage

private val PowerDarkColorScheme = darkColorScheme(
    primary = SolarAmber,
    onPrimary = Color(0xFF071426),
    primaryContainer = SolarAmberContainerDark,
    onPrimaryContainer = Color(0xFFFDE68A),
    secondary = GridCyan,
    onSecondary = Color(0xFF041C2C),
    secondaryContainer = GridCyanContainerDark,
    onSecondaryContainer = Color(0xFFBAE6FD),
    tertiary = CleanEnergyGreen,
    onTertiary = Color(0xFF022C22),
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkOutline,
    outlineVariant = Color(0xFF1A3357)
)

private val PowerLightColorScheme = lightColorScheme(
    primary = SolarAmberDark,
    onPrimary = Color.White,
    primaryContainer = SolarAmberContainer,
    onPrimaryContainer = Color(0xFF451A03),
    secondary = GridCyanDark,
    onSecondary = Color.White,
    secondaryContainer = GridCyanContainer,
    onSecondaryContainer = Color(0xFF0C4A6E),
    tertiary = CleanEnergyGreen,
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    outline = LightOutline,
    outlineVariant = Color(0xFFE2E8F0)
)

val AliWebsiteShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AliAmrollahiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    language: SiteLanguage = SiteLanguage.FA,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> PowerDarkColorScheme
        else -> PowerLightColorScheme
    }

    val direction = if (language == SiteLanguage.EN) LayoutDirection.Ltr else LayoutDirection.Rtl

    CompositionLocalProvider(LocalLayoutDirection provides direction) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AliStoreTypography,
            shapes = AliWebsiteShapes,
            content = content
        )
    }
}

package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.model.SiteLanguage

private val WebsiteDarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = Color(0xFF03132A),
    primaryContainer = Color(0xFF0A2A4A),
    onPrimaryContainer = Color(0xFFCCF4FF),
    secondary = DarkPrimary2,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF0F2B4E),
    onSecondaryContainer = Color(0xFFCCE2FF),
    tertiary = DarkAccent,
    onTertiary = Color(0xFF1F1600),
    background = DarkBg,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkMuted,
    outline = DarkLine,
    outlineVariant = Color(0xFF12365B)
)

private val WebsiteDarkHighContrastScheme = WebsiteDarkColorScheme.copy(
    background = Color(0xFF000711),
    surface = Color(0xFF051326),
    onBackground = Color.White,
    onSurface = Color.White,
    onSurfaceVariant = Color(0xFFD5E6FA),
    outline = Color(0xFF3E8EE0),
    outlineVariant = Color(0xFF28609A)
)

private val WebsiteLightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCCFBF1),
    onPrimaryContainer = Color(0xFF064E3B),
    secondary = LightPrimary2,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDBEAFE),
    onSecondaryContainer = Color(0xFF1E3A8A),
    tertiary = LightAccent,
    onTertiary = Color.White,
    background = LightBg,
    onBackground = LightInk,
    surface = LightSurface,
    onSurface = LightInk,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightMuted,
    outline = LightLine,
    outlineVariant = Color(0xFFE5EDF5)
)

private val WebsiteLightHighContrastScheme = WebsiteLightColorScheme.copy(
    background = Color.White,
    surface = Color.White,
    onBackground = Color(0xFF05101D),
    onSurface = Color(0xFF05101D),
    onSurfaceVariant = Color(0xFF2C425B),
    outline = Color(0xFF0F766E),
    outlineVariant = Color(0xFF94A9BF)
)

val AliWebsiteShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

private fun scaleStyle(style: TextStyle, scale: Float, lineHeightMultiplier: Float): TextStyle {
    val scaledSize = style.fontSize * scale
    return style.copy(
        fontSize = scaledSize,
        lineHeight = scaledSize * lineHeightMultiplier
    )
}

private fun buildScaledTypography(
    fontSizeSp: Int,
    headingScalePercent: Int,
    lineHeightRatio: Float
): Typography {
    val bodyScale = (fontSizeSp / 16f).coerceIn(0.75f, 1.375f)
    val headingScale = (headingScalePercent / 100f).coerceIn(0.85f, 1.25f) * (0.65f + 0.35f * bodyScale)
    val lh = lineHeightRatio.coerceIn(1.4f, 2.4f)
    val base = AliStoreTypography
    return base.copy(
        displaySmall = scaleStyle(base.displaySmall, headingScale, 1.28f),
        headlineMedium = scaleStyle(base.headlineMedium, headingScale, 1.32f),
        headlineSmall = scaleStyle(base.headlineSmall, headingScale, 1.35f),
        titleLarge = scaleStyle(base.titleLarge, headingScale, 1.38f),
        titleMedium = scaleStyle(base.titleMedium, bodyScale, 1.45f),
        titleSmall = scaleStyle(base.titleSmall, bodyScale, 1.45f),
        bodyLarge = scaleStyle(base.bodyLarge, bodyScale, lh),
        bodyMedium = scaleStyle(base.bodyMedium, bodyScale, lh * 0.94f),
        bodySmall = scaleStyle(base.bodySmall, bodyScale, 1.5f),
        labelLarge = scaleStyle(base.labelLarge, bodyScale, 1.35f),
        labelMedium = scaleStyle(base.labelMedium, bodyScale, 1.35f),
        labelSmall = scaleStyle(base.labelSmall, bodyScale.coerceAtMost(1.2f), 1.3f)
    )
}

@Composable
fun AliAmrollahiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    highContrast: Boolean = false,
    fontSizeSp: Int = 16,
    headingScalePercent: Int = 100,
    lineHeightRatio: Float = 1.85f,
    language: SiteLanguage = SiteLanguage.FA,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && !highContrast && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme && highContrast -> WebsiteDarkHighContrastScheme
        darkTheme -> WebsiteDarkColorScheme
        highContrast -> WebsiteLightHighContrastScheme
        else -> WebsiteLightColorScheme
    }

    val typography = remember(fontSizeSp, headingScalePercent, lineHeightRatio) {
        buildScaledTypography(fontSizeSp, headingScalePercent, lineHeightRatio)
    }

    val direction = if (language == SiteLanguage.EN) LayoutDirection.Ltr else LayoutDirection.Rtl

    CompositionLocalProvider(LocalLayoutDirection provides direction) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = AliWebsiteShapes,
            content = content
        )
    }
}

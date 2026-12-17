package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class KokQuestExtendedColors(
    val crimson: Color,
    val crimsonDeep: Color,
    val crimsonSoft: Color,
    val marigold: Color,
    val marigoldDeep: Color,
    val marigoldSoft: Color,
    val emerald: Color,
    val emeraldDeep: Color,
    val emeraldSoft: Color,
    val teal: Color,
    val tealDeep: Color,
    val tealSoft: Color,
    val cardBorder: Color,
    val cardShadowLip: Color,
    val errorDeep: Color,
    val errorSoft: Color
)

private val LightExtendedColors = KokQuestExtendedColors(
    crimson = RisaCrimson,
    crimsonDeep = RisaCrimsonDeep,
    crimsonSoft = RisaCrimsonSoft,
    marigold = RisaMarigold,
    marigoldDeep = RisaMarigoldDeep,
    marigoldSoft = RisaMarigoldSoft,
    emerald = RisaEmerald,
    emeraldDeep = RisaEmeraldDeep,
    emeraldSoft = RisaEmeraldSoft,
    teal = RisaTeal,
    tealDeep = RisaTealDeep,
    tealSoft = RisaTealSoft,
    cardBorder = RisaBorderSand,
    cardShadowLip = RisaBorderStrong,
    errorDeep = RisaErrorDeep,
    errorSoft = RisaErrorSoft
)

private val DarkExtendedColors = KokQuestExtendedColors(
    crimson = RisaCrimsonLight,
    crimsonDeep = RisaCrimson,
    crimsonSoft = Color(0xFF3E1920),
    marigold = RisaMarigoldLight,
    marigoldDeep = RisaMarigoldDeep,
    marigoldSoft = Color(0xFF3B2B0E),
    emerald = RisaEmeraldLight,
    emeraldDeep = RisaEmeraldDeep,
    emeraldSoft = Color(0xFF123020),
    teal = Color(0xFF2DD4BF),
    tealDeep = RisaTeal,
    tealSoft = Color(0xFF132E2C),
    cardBorder = RisaDarkBorder,
    cardShadowLip = Color(0xFF120D0B),
    errorDeep = RisaErrorDeep,
    errorSoft = Color(0xFF3B1518)
)

val LocalKokQuestColors = staticCompositionLocalOf { LightExtendedColors }

private val LightColorScheme = lightColorScheme(
    primary = RisaCrimson,
    onPrimary = Color.White,
    primaryContainer = RisaCrimsonSoft,
    onPrimaryContainer = RisaCrimsonDeep,
    secondary = RisaMarigold,
    onSecondary = RisaInk,
    secondaryContainer = RisaMarigoldSoft,
    onSecondaryContainer = RisaMarigoldDeep,
    tertiary = RisaEmerald,
    onTertiary = Color.White,
    tertiaryContainer = RisaEmeraldSoft,
    onTertiaryContainer = RisaEmeraldDeep,
    background = RisaCottonBg,
    onBackground = RisaInk,
    surface = RisaCardWhite,
    onSurface = RisaInk,
    surfaceVariant = RisaSurfaceVariant,
    onSurfaceVariant = RisaInkMuted,
    outline = RisaBorderSand,
    error = RisaError,
    onError = Color.White,
    errorContainer = RisaErrorSoft,
    onErrorContainer = RisaErrorDeep
)

private val DarkColorScheme = darkColorScheme(
    primary = RisaCrimsonLight,
    onPrimary = RisaInk,
    primaryContainer = Color(0xFF4A1822),
    onPrimaryContainer = RisaCrimsonSoft,
    secondary = RisaMarigoldLight,
    onSecondary = RisaInk,
    secondaryContainer = Color(0xFF3D2A0D),
    onSecondaryContainer = RisaMarigoldSoft,
    tertiary = RisaEmeraldLight,
    onTertiary = RisaInk,
    tertiaryContainer = Color(0xFF143523),
    onTertiaryContainer = RisaEmeraldSoft,
    background = RisaDarkBg,
    onBackground = RisaDarkInk,
    surface = RisaDarkSurface,
    onSurface = RisaDarkInk,
    surfaceVariant = RisaDarkSurfaceVariant,
    onSurfaceVariant = RisaDarkInkMuted,
    outline = RisaDarkBorder,
    error = Color(0xFFF87171),
    onError = RisaInk,
    errorContainer = Color(0xFF3F1619),
    onErrorContainer = Color(0xFFFECACA)
)

@Composable
fun KokQuestTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalKokQuestColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}

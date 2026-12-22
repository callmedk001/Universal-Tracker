package com.universaltracker.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

enum class AppThemeMode(val label: String) {
    LIGHT("Light / Normal"),
    DARK("Dark"),
    AMOLED("AMOLED Black"),
    SYSTEM("System default"),
}

enum class AppAccentColor(val label: String, val primary: Color, val primaryDark: Color, val softBg: Color) {
    PURPLE("Purple", Color(0xFF5E4AE3), Color(0xFF4B39BE), Color(0xFFEEEBFC)),
    EMERALD("Emerald", Color(0xFF1E9B6C), Color(0xFF147451), Color(0xFFE5F6EE)),
    BLUE("Blue", Color(0xFF3B7CE2), Color(0xFF285DB4), Color(0xFFE7F0FC)),
    AMBER("Amber", Color(0xFFE08535), Color(0xFFB8631B), Color(0xFFFDEFE4)),
    ORCHID("Orchid", Color(0xFFB456C6), Color(0xFF8C399D), Color(0xFFF5E8FA)),
}

enum class AppTextSize(val label: String, val scale: Float) {
    SMALL("Small", 0.90f),
    NORMAL("Normal", 1.00f),
    LARGE("Large", 1.12f),
}

@Immutable
data class UniversalTrackerColors(
    val accent: Color,
    val accentDark: Color,
    val accentSoft: Color,
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val border: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val iconButtonBg: Color,
    val infoBannerBg: Color,
    val infoBannerText: Color,
    val navBarBg: Color,
    val navInactive: Color,
    val successBg: Color,
    val successFg: Color,
    val habitBg: Color,
    val habitFg: Color,
    val goalBg: Color,
    val goalFg: Color,
    val noteBg: Color,
    val noteFg: Color,
    val dangerBg: Color,
    val dangerFg: Color,
    val blueBg: Color,
    val blueFg: Color,
    val noteCardYellow: Color,
    val noteCardLavender: Color,
    val noteCardMint: Color,
    val noteCardBlush: Color,
    val isDark: Boolean,
)

private fun lightTrackerColors(accent: AppAccentColor) = UniversalTrackerColors(
    accent = accent.primary,
    accentDark = accent.primaryDark,
    accentSoft = accent.softBg,
    background = Color(0xFFFAF9FC),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFF4F3F9),
    border = Color(0xFFECEAF5),
    textPrimary = Color(0xFF141624),
    textSecondary = Color(0xFF6B6F84),
    textTertiary = Color(0xFF9699AD),
    iconButtonBg = Color(0xFFECECF4),
    infoBannerBg = Color(0xFFF1EEFC),
    infoBannerText = Color(0xFF4A4E68),
    navBarBg = Color(0xFFFFFFFF),
    navInactive = Color(0xFF6F7388),
    successBg = Color(0xFFE5F6EE),
    successFg = Color(0xFF1E8E5A),
    habitBg = Color(0xFFFDEFE4),
    habitFg = Color(0xFFD96B27),
    goalBg = Color(0xFFF5E8FA),
    goalFg = Color(0xFF9A42C4),
    noteBg = Color(0xFFFDF6DC),
    noteFg = Color(0xFFB38818),
    dangerBg = Color(0xFFFCEAEA),
    dangerFg = Color(0xFFC94A4A),
    blueBg = Color(0xFFE7F0FC),
    blueFg = Color(0xFF316AC5),
    noteCardYellow = Color(0xFFFEF3C7),
    noteCardLavender = Color(0xFFEDE9FE),
    noteCardMint = Color(0xFFE2F4E9),
    noteCardBlush = Color(0xFFFCE7E7),
    isDark = false,
)

private fun darkTrackerColors(accent: AppAccentColor, amoled: Boolean) = UniversalTrackerColors(
    accent = accent.primary,
    accentDark = accent.primaryDark,
    accentSoft = accent.primary.copy(alpha = 0.22f),
    background = if (amoled) Color(0xFF000000) else Color(0xFF10121B),
    surface = if (amoled) Color(0xFF0D0E12) else Color(0xFF1B1E2B),
    surfaceVariant = if (amoled) Color(0xFF161820) else Color(0xFF25293A),
    border = if (amoled) Color(0xFF1F222C) else Color(0xFF2B2F42),
    textPrimary = Color(0xFFF4F5FA),
    textSecondary = Color(0xFFA0A4BA),
    textTertiary = Color(0xFF6E728A),
    iconButtonBg = if (amoled) Color(0xFF1A1C24) else Color(0xFF262A3C),
    infoBannerBg = accent.primary.copy(alpha = 0.16f),
    infoBannerText = Color(0xFFD6D8EC),
    navBarBg = if (amoled) Color(0xFF08090C) else Color(0xFF161925),
    navInactive = Color(0xFF8B90A8),
    successBg = Color(0xFF15382B),
    successFg = Color(0xFF4ADE98),
    habitBg = Color(0xFF3B2618),
    habitFg = Color(0xFFFA9F5C),
    goalBg = Color(0xFF301C3D),
    goalFg = Color(0xFFD68BF7),
    noteBg = Color(0xFF3A3013),
    noteFg = Color(0xFFF0C95A),
    dangerBg = Color(0xFF3B1D20),
    dangerFg = Color(0xFFF87C7C),
    blueBg = Color(0xFF192B47),
    blueFg = Color(0xFF7CB2FA),
    noteCardYellow = Color(0xFF3A3219),
    noteCardLavender = Color(0xFF2B2544),
    noteCardMint = Color(0xFF193326),
    noteCardBlush = Color(0xFF3B2123),
    isDark = true,
)

val LocalTrackerColors = staticCompositionLocalOf {
    lightTrackerColors(AppAccentColor.PURPLE)
}

object UniversalTrackerTokens {
    val colors: UniversalTrackerColors
        @Composable
        get() = LocalTrackerColors.current

    // Hero banner gradients from PDF
    val purpleHeroGradient = listOf(Color(0xFF5642D6), Color(0xFF7B65F0))
    val deepPurpleHeroGradient = listOf(Color(0xFF3D2EA8), Color(0xFF5F4AE0))
    val expenseHeroGradient = listOf(Color(0xFF198D68), Color(0xFF0F6B4E))
    val habitHeroGradient = listOf(Color(0xFFE07D34), Color(0xFFC25C1D))
    val goalHeroGradient = listOf(Color(0xFF9356E0), Color(0xFF6342CC))
}

private fun buildTypography(scale: Float): Typography {
    fun spScaled(value: Float) = (value * scale).sp
    return Typography(
        displaySmall = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Bold,
            fontSize = spScaled(32f),
            lineHeight = spScaled(38f),
            letterSpacing = (-0.5).sp,
        ),
        headlineLarge = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Bold,
            fontSize = spScaled(28f),
            lineHeight = spScaled(34f),
            letterSpacing = (-0.4).sp,
        ),
        headlineMedium = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Bold,
            fontSize = spScaled(24f),
            lineHeight = spScaled(30f),
            letterSpacing = (-0.3).sp,
        ),
        titleLarge = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Bold,
            fontSize = spScaled(20f),
            lineHeight = spScaled(26f),
        ),
        titleMedium = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.SemiBold,
            fontSize = spScaled(16f),
            lineHeight = spScaled(22f),
        ),
        titleSmall = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.SemiBold,
            fontSize = spScaled(14f),
            lineHeight = spScaled(20f),
        ),
        bodyLarge = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Normal,
            fontSize = spScaled(15f),
            lineHeight = spScaled(22f),
        ),
        bodyMedium = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Normal,
            fontSize = spScaled(13.5f),
            lineHeight = spScaled(19f),
        ),
        bodySmall = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Normal,
            fontSize = spScaled(12f),
            lineHeight = spScaled(16f),
        ),
        labelLarge = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.SemiBold,
            fontSize = spScaled(15f),
            lineHeight = spScaled(20f),
        ),
        labelMedium = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Medium,
            fontSize = spScaled(12f),
            lineHeight = spScaled(16f),
        ),
        labelSmall = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.SemiBold,
            fontSize = spScaled(11f),
            lineHeight = spScaled(14f),
            letterSpacing = 0.5.sp,
        ),
    )
}

@Composable
fun UniversalTrackerTheme(
    themeMode: AppThemeMode = AppThemeMode.LIGHT,
    accentColor: AppAccentColor = AppAccentColor.PURPLE,
    textSize: AppTextSize = AppTextSize.NORMAL,
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
        AppThemeMode.AMOLED -> true
        AppThemeMode.SYSTEM -> systemDark
    }
    val useAmoled = themeMode == AppThemeMode.AMOLED
    val trackerColors = if (useDark) {
        darkTrackerColors(accentColor, amoled = useAmoled)
    } else {
        lightTrackerColors(accentColor)
    }

    val colorScheme: ColorScheme = if (useDark) {
        darkColorScheme(
            primary = trackerColors.accent,
            onPrimary = Color.White,
            primaryContainer = trackerColors.accentSoft,
            onPrimaryContainer = Color.White,
            background = trackerColors.background,
            onBackground = trackerColors.textPrimary,
            surface = trackerColors.surface,
            onSurface = trackerColors.textPrimary,
            surfaceVariant = trackerColors.surfaceVariant,
            onSurfaceVariant = trackerColors.textSecondary,
            outline = trackerColors.border,
            error = trackerColors.dangerFg,
        )
    } else {
        lightColorScheme(
            primary = trackerColors.accent,
            onPrimary = Color.White,
            primaryContainer = trackerColors.accentSoft,
            onPrimaryContainer = trackerColors.accentDark,
            background = trackerColors.background,
            onBackground = trackerColors.textPrimary,
            surface = trackerColors.surface,
            onSurface = trackerColors.textPrimary,
            surfaceVariant = trackerColors.surfaceVariant,
            onSurfaceVariant = trackerColors.textSecondary,
            outline = trackerColors.border,
            error = trackerColors.dangerFg,
        )
    }

    CompositionLocalProvider(LocalTrackerColors provides trackerColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildTypography(textSize.scale),
            content = content,
        )
    }
}

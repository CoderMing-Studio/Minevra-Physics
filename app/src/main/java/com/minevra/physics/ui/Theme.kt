package com.minevra.physics.ui

import androidx.compose.foundation.isSystemInDarkTheme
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
import com.minevra.physics.model.AccentChoice
import com.minevra.physics.model.CanvasPalette
import com.minevra.physics.model.ThemeMode

@Immutable
data class AppColors(
    val bg: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val border: Color,
    val text: Color,
    val textMuted: Color,
    val accent: Color,
    val accentSecondary: Color,
    val accentSubtle: Color,
    val amber: Color,
    val red: Color,
    val isDark: Boolean
) {
    fun toCanvasPalette(illustrated: Boolean = true): CanvasPalette = CanvasPalette(
        bg = if (isDark) Color(0xFF101010) else Color(0xFFFAFAFA),
        surface = surface,
        grid = if (isDark) Color(0xFF222222) else Color(0xFFE6E6E6),
        axis = if (isDark) Color(0xFF525252) else Color(0xFF9E9E9E),
        text = text,
        muted = textMuted,
        primary = accent,
        secondary = accentSecondary,
        amber = amber,
        red = red,
        isDark = isDark,
        illustrated = illustrated
    )
}

val LocalAppColors = staticCompositionLocalOf {
    buildAppColors(isDark = true, accent = AccentChoice.GREEN)
}

val LocalRenderStyle = staticCompositionLocalOf {
    com.minevra.physics.model.RenderStyle.ILLUSTRATED
}

fun buildAppColors(isDark: Boolean, accent: AccentChoice): AppColors {
    val green = if (isDark) Color(0xFF22C55E) else Color(0xFF16A34A)
    val purple = if (isDark) Color(0xFFA855F7) else Color(0xFF7C3AED)
    val primary = if (accent == AccentChoice.GREEN) green else purple
    val secondary = if (accent == AccentChoice.GREEN) purple else green

    return if (isDark) {
        AppColors(
            bg = Color(0xFF121212),
            surface = Color(0xFF1A1A1A),
            surfaceElevated = Color(0xFF242424),
            border = Color(0xFF2C2C2C),
            text = Color(0xFFF2F2F2),
            textMuted = Color(0xFF9A9A9A),
            accent = primary,
            accentSecondary = secondary,
            accentSubtle = primary.copy(alpha = 0.14f),
            amber = Color(0xFFF59E0B),
            red = Color(0xFFEF4444),
            isDark = true
        )
    } else {
        AppColors(
            bg = Color(0xFFFFFFFF),
            surface = Color(0xFFF6F6F6),
            surfaceElevated = Color(0xFFEDEDED),
            border = Color(0xFFE2E2E2),
            text = Color(0xFF141414),
            textMuted = Color(0xFF666666),
            accent = primary,
            accentSecondary = secondary,
            accentSubtle = primary.copy(alpha = 0.10f),
            amber = Color(0xFFD97706),
            red = Color(0xFFDC2626),
            isDark = false
        )
    }
}

private val AppTypography = Typography(
    titleLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 20.sp, letterSpacing = (-0.3).sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp, letterSpacing = (-0.2).sp),
    bodyLarge = TextStyle(fontWeight = FontWeight.Normal, fontSize = 15.sp),
    bodyMedium = TextStyle(fontWeight = FontWeight.Normal, fontSize = 13.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.Medium, fontSize = 12.sp),
    labelSmall = TextStyle(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Medium, fontSize = 11.sp)
)

@Composable
fun MinevraPhysicsTheme(
    themeMode: ThemeMode,
    accentChoice: AccentChoice,
    renderStyle: com.minevra.physics.model.RenderStyle = com.minevra.physics.model.RenderStyle.ILLUSTRATED,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val colors = buildAppColors(isDark, accentChoice)

    val m3Scheme = if (isDark) {
        darkColorScheme(
            primary = colors.accent,
            onPrimary = Color(0xFF0A0A0A),
            secondary = colors.accentSecondary,
            onSecondary = Color(0xFF0A0A0A),
            background = colors.bg,
            onBackground = colors.text,
            surface = colors.surface,
            onSurface = colors.text,
            surfaceVariant = colors.surfaceElevated,
            onSurfaceVariant = colors.textMuted,
            outline = colors.border
        )
    } else {
        lightColorScheme(
            primary = colors.accent,
            onPrimary = Color.White,
            secondary = colors.accentSecondary,
            onSecondary = Color.White,
            background = colors.bg,
            onBackground = colors.text,
            surface = colors.surface,
            onSurface = colors.text,
            surfaceVariant = colors.surfaceElevated,
            onSurfaceVariant = colors.textMuted,
            outline = colors.border
        )
    }

    CompositionLocalProvider(
        LocalAppColors provides colors,
        LocalRenderStyle provides renderStyle
    ) {
        MaterialTheme(
            colorScheme = m3Scheme,
            typography = AppTypography,
            content = content
        )
    }
}

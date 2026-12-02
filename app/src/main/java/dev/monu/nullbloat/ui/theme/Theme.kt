package dev.monu.nullbloat.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

enum class AppThemeMode(val shortLabel: String, val menuLabel: String) {
    AUTO("AUTO", "Auto (System)"),
    LIGHT("LIGHT", "Light"),
    DARK("DARK", "Dark")
}

@Immutable
data class AppColors(
    val bg: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val border: Color,
    val dotGrid: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val accentPrimary: Color,
    val onAccentPrimary: Color,
    val accentSubtle: Color,
    val signalRed: Color,
    val signalRedText: Color,
    val signalRedSubtle: Color,
    val safeText: Color,
    val safeSubtle: Color,
    val cautionText: Color,
    val cautionSubtle: Color,
    val infoText: Color,
    val isDark: Boolean
)

val LocalAppColors = staticCompositionLocalOf {
    darkAppColors()
}

private fun darkAppColors() = AppColors(
    bg = BgDark,
    surface = SurfaceDark,
    surfaceElevated = SurfaceElevatedDark,
    border = BorderDark,
    dotGrid = DotGridDark,
    textPrimary = TextPrimaryDark,
    textSecondary = TextSecondaryDark,
    textMuted = TextMutedDark,
    accentPrimary = AccentMonoDark,
    onAccentPrimary = OnAccentMonoDark,
    accentSubtle = AccentMonoSubtleDark,
    signalRed = NothingRed,
    signalRedText = NothingRedTextDark,
    signalRedSubtle = NothingRedSubtleDark,
    safeText = AccentSafeDark,
    safeSubtle = AccentSafeSubtleDark,
    cautionText = AccentCautionDark,
    cautionSubtle = AccentCautionSubtleDark,
    infoText = AccentNeutralInfoDark,
    isDark = true
)

private fun lightAppColors() = AppColors(
    bg = BgLight,
    surface = SurfaceLight,
    surfaceElevated = SurfaceElevatedLight,
    border = BorderLight,
    dotGrid = DotGridLight,
    textPrimary = TextPrimaryLight,
    textSecondary = TextSecondaryLight,
    textMuted = TextMutedLight,
    accentPrimary = AccentMonoLight,
    onAccentPrimary = OnAccentMonoLight,
    accentSubtle = AccentMonoSubtleLight,
    signalRed = NothingRed,
    signalRedText = NothingRedTextLight,
    signalRedSubtle = NothingRedSubtleLight,
    safeText = AccentSafeLight,
    safeSubtle = AccentSafeSubtleLight,
    cautionText = AccentCautionLight,
    cautionSubtle = AccentCautionSubtleLight,
    infoText = AccentNeutralInfoLight,
    isDark = false
)

private val DarkColorScheme = darkColorScheme(
    primary = AccentMonoDark,
    onPrimary = OnAccentMonoDark,
    primaryContainer = AccentMonoSubtleDark,
    onPrimaryContainer = TextPrimaryDark,
    secondary = NothingRed,
    onSecondary = Color.White,
    background = BgDark,
    onBackground = TextPrimaryDark,
    surface = SurfaceDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = SurfaceElevatedDark,
    onSurfaceVariant = TextSecondaryDark,
    outline = BorderDark,
    error = NothingRed,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = AccentMonoLight,
    onPrimary = OnAccentMonoLight,
    primaryContainer = AccentMonoSubtleLight,
    onPrimaryContainer = TextPrimaryLight,
    secondary = NothingRed,
    onSecondary = Color.White,
    background = BgLight,
    onBackground = TextPrimaryLight,
    surface = SurfaceLight,
    onSurface = TextPrimaryLight,
    surfaceVariant = SurfaceElevatedLight,
    onSurfaceVariant = TextSecondaryLight,
    outline = BorderLight,
    error = NothingRed,
    onError = Color.White
)

@Composable
fun NullBloatTheme(
    themeMode: AppThemeMode = AppThemeMode.AUTO,
    forceDarkSystemBars: Boolean = false,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        AppThemeMode.AUTO -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val appColors = if (darkTheme) darkAppColors() else lightAppColors()

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            val useLightIcons = darkTheme || forceDarkSystemBars
            insetsController.isAppearanceLightStatusBars = !useLightIcons
            insetsController.isAppearanceLightNavigationBars = !useLightIcons
        }
    }

    CompositionLocalProvider(LocalAppColors provides appColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}

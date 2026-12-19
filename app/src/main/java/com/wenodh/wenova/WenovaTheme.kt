package com.wenodh.wenova

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat
import com.wenodh.wenova.data.ThemeMode
import com.wenodh.wenova.data.ThemeStyle

internal val LocalWenovaThemeStyle = compositionLocalOf { ThemeStyle.CLASSIC }

private val ClassicDark = darkColorScheme(
    primary = Color(0xFFA8EE65), onPrimary = Color(0xFF172018),
    background = Color(0xFF0C1115), surface = Color(0xFF151B20),
    onSurface = Color(0xFFF3F6F2), surfaceVariant = Color(0xFF222B32),
    onSurfaceVariant = Color(0xFFB8C3C9), outlineVariant = Color(0xFF354149),
    secondary = Color(0xFF8DBD72)
)
private val ClassicLight = lightColorScheme(
    primary = Color(0xFF426B20), onPrimary = Color.White,
    background = Color(0xFFF6F8F3), surface = Color.White,
    onSurface = Color(0xFF171D17), surfaceVariant = Color(0xFFE9EEE7),
    onSurfaceVariant = Color(0xFF4E5B4D), outlineVariant = Color(0xFFD5DED2),
    secondary = Color(0xFF526D3C)
)
private val GlassDark = darkColorScheme(
    primary = Color(0xFFB9D9FF), onPrimary = Color(0xFF102033),
    background = Color(0xFF0B111B), surface = Color(0xC9273548),
    onSurface = Color(0xFFF3F7FF), surfaceVariant = Color(0xB83A4B61),
    onSurfaceVariant = Color(0xFFC1CDDE), outlineVariant = Color(0x667E9AB9),
    secondary = Color(0xFFB7C8E8), tertiary = Color(0xFFB9E5DF)
)
private val GlassLight = lightColorScheme(
    primary = Color(0xFF315B83), onPrimary = Color.White,
    background = Color(0xFFE9F0F8), surface = Color(0xDFFFFFFF),
    onSurface = Color(0xFF172638), surfaceVariant = Color(0xBFDCE7F3),
    onSurfaceVariant = Color(0xFF42566B), outlineVariant = Color(0x66718DA8),
    secondary = Color(0xFF526F8E), tertiary = Color(0xFF477E7A)
)
private val AmoledDark = darkColorScheme(
    primary = Color(0xFFB6F28B), onPrimary = Color(0xFF14220D),
    background = Color.Black, surface = Color(0xFF080A08),
    onSurface = Color(0xFFF4F7F1), surfaceVariant = Color(0xFF171C17),
    onSurfaceVariant = Color(0xFFB7C2B3), outlineVariant = Color(0xFF303A30),
    secondary = Color(0xFF9BCB77)
)
private val AmoledLight = lightColorScheme(
    primary = Color(0xFF355B1D), onPrimary = Color.White,
    background = Color(0xFFF8FAF6), surface = Color.White,
    onSurface = Color(0xFF10150E), surfaceVariant = Color(0xFFE8EEE4),
    onSurfaceVariant = Color(0xFF46513F), outlineVariant = Color(0xFFD1DCCB),
    secondary = Color(0xFF536F3E)
)
private val PixelDark = darkColorScheme(
    primary = Color(0xFFB8C5FF), onPrimary = Color(0xFF18234A),
    background = Color(0xFF111426), surface = Color(0xFF1C2037),
    onSurface = Color(0xFFF2F0FF), surfaceVariant = Color(0xFF2A2F4B),
    onSurfaceVariant = Color(0xFFC4C5E0), outlineVariant = Color(0xFF414766),
    secondary = Color(0xFFB7D8FF), tertiary = Color(0xFFFFC6E5)
)
private val PixelLight = lightColorScheme(
    primary = Color(0xFF4655A8), onPrimary = Color.White,
    background = Color(0xFFF3F2FF), surface = Color.White,
    onSurface = Color(0xFF1B1B32), surfaceVariant = Color(0xFFE6E5F7),
    onSurfaceVariant = Color(0xFF50516D), outlineVariant = Color(0xFFD2D1EA),
    secondary = Color(0xFF526A9C), tertiary = Color(0xFF925B7B)
)
private val SoftDark = darkColorScheme(
    primary = Color(0xFFE8B9C9), onPrimary = Color(0xFF39232D),
    background = Color(0xFF191519), surface = Color(0xFF252027),
    onSurface = Color(0xFFF8F0F4), surfaceVariant = Color(0xFF342D36),
    onSurfaceVariant = Color(0xFFD1C2CC), outlineVariant = Color(0xFF51444F),
    secondary = Color(0xFFC5B5E4), tertiary = Color(0xFFB9D8CE)
)
private val SoftLight = lightColorScheme(
    primary = Color(0xFF805365), onPrimary = Color.White,
    background = Color(0xFFF8F1F4), surface = Color(0xFFFFFBFD),
    onSurface = Color(0xFF2D2229), surfaceVariant = Color(0xFFF0E5EB),
    onSurfaceVariant = Color(0xFF65535E), outlineVariant = Color(0xFFE2D2DC),
    secondary = Color(0xFF685B89), tertiary = Color(0xFF4F756A)
)

@Composable
fun WenovaTheme(
    themeMode: ThemeMode,
    themeStyle: ThemeStyle = ThemeStyle.CLASSIC,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val systemDark = isSystemInDarkTheme()
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val colorScheme = when {
        themeStyle == ThemeStyle.CLASSIC && themeMode == ThemeMode.SYSTEM &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        else -> when (themeStyle) {
            ThemeStyle.CLASSIC -> if (darkTheme) ClassicDark else ClassicLight
            ThemeStyle.LIQUID_GLASS -> if (darkTheme) GlassDark else GlassLight
            ThemeStyle.AMOLED -> if (darkTheme) AmoledDark else AmoledLight
            ThemeStyle.CLASSIC_PIXEL -> if (darkTheme) PixelDark else PixelLight
            ThemeStyle.SOFT -> if (darkTheme) SoftDark else SoftLight
        }
    }
    val animatedBackground by animateColorAsState(colorScheme.background, tween(260), label = "theme-background")
    val animatedSurface by animateColorAsState(colorScheme.surface, tween(260), label = "theme-surface")
    val animatedSurfaceVariant by animateColorAsState(colorScheme.surfaceVariant, tween(260), label = "theme-surface-variant")
    val animatedPrimary by animateColorAsState(colorScheme.primary, tween(260), label = "theme-primary")
    val animatedOnPrimary by animateColorAsState(colorScheme.onPrimary, tween(260), label = "theme-on-primary")
    val animatedPrimaryContainer by animateColorAsState(colorScheme.primaryContainer, tween(260), label = "theme-primary-container")
    val animatedOnPrimaryContainer by animateColorAsState(colorScheme.onPrimaryContainer, tween(260), label = "theme-on-primary-container")
    val animatedOnSurface by animateColorAsState(colorScheme.onSurface, tween(260), label = "theme-on-surface")
    val animatedOnSurfaceVariant by animateColorAsState(colorScheme.onSurfaceVariant, tween(260), label = "theme-on-surface-variant")
    val animatedSecondary by animateColorAsState(colorScheme.secondary, tween(260), label = "theme-secondary")
    val animatedTertiary by animateColorAsState(colorScheme.tertiary, tween(260), label = "theme-tertiary")
    val animatedOutlineVariant by animateColorAsState(colorScheme.outlineVariant, tween(260), label = "theme-outline")
    val animatedColorScheme = colorScheme.copy(
        background = animatedBackground,
        surface = animatedSurface,
        surfaceVariant = animatedSurfaceVariant,
        primary = animatedPrimary,
        onPrimary = animatedOnPrimary,
        primaryContainer = animatedPrimaryContainer,
        onPrimaryContainer = animatedOnPrimaryContainer,
        onSurface = animatedOnSurface,
        onSurfaceVariant = animatedOnSurfaceVariant,
        secondary = animatedSecondary,
        tertiary = animatedTertiary,
        outlineVariant = animatedOutlineVariant
    )

    SideEffect {
        val activity = context as? Activity
        val window = activity?.window
        if (window != null) {
            window.statusBarColor = animatedBackground.toArgb()
            window.navigationBarColor = animatedBackground.toArgb()
            val controller = WindowCompat.getInsetsController(window, window.decorView)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalWenovaThemeStyle provides themeStyle) {
        MaterialTheme(colorScheme = animatedColorScheme, content = content)
    }
}

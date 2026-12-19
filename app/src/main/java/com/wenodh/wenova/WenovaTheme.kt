package com.wenodh.wenova

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat
import com.wenodh.wenova.data.ThemeMode

private val WenovaDarkColors = darkColorScheme(
    primary = Color(0xFFA8EE65),
    onPrimary = Color(0xFF172018),
    background = Color(0xFF0C1115),
    surface = Color(0xFF151B20),
    onSurface = Color(0xFFF3F6F2),
    surfaceVariant = Color(0xFF222B32),
    onSurfaceVariant = Color(0xFFB8C3C9),
    outlineVariant = Color(0xFF354149),
    secondary = Color(0xFF8DBD72)
)

private val WenovaLightColors = lightColorScheme(
    primary = Color(0xFF426B20),
    onPrimary = Color.White,
    background = Color(0xFFF6F8F3),
    surface = Color.White,
    onSurface = Color(0xFF171D17),
    surfaceVariant = Color(0xFFE9EEE7),
    onSurfaceVariant = Color(0xFF4E5B4D),
    outlineVariant = Color(0xFFD5DED2),
    secondary = Color(0xFF526D3C)
)

@Composable
fun WenovaTheme(themeMode: ThemeMode, content: @Composable () -> Unit) {
    val context = LocalContext.current
    val systemDark = isSystemInDarkTheme()
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val colorScheme = when {
        themeMode == ThemeMode.SYSTEM && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        darkTheme -> WenovaDarkColors
        else -> WenovaLightColors
    }

    SideEffect {
        val activity = context as? Activity
        val window = activity?.window
        if (window != null) {
            window.statusBarColor = colorScheme.background.toArgb()
            window.navigationBarColor = colorScheme.background.toArgb()
            val controller = WindowCompat.getInsetsController(window, window.decorView)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(colorScheme = colorScheme, content = content)
}

package com.wenodh.wenova

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.wenodh.wenova.data.LauncherPreferences
import com.wenodh.wenova.data.ThemeMode

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: android.os.Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val preferences = remember { LauncherPreferences(applicationContext) }
            val themeMode by preferences.themeMode.collectAsState(initial = ThemeMode.SYSTEM)
            val themeStyle by preferences.themeStyle.collectAsState(initial = com.wenodh.wenova.data.ThemeStyle.CLASSIC)
            WenovaTheme(themeMode = themeMode, themeStyle = themeStyle) {
                HomeScreen()
            }
        }
    }
}

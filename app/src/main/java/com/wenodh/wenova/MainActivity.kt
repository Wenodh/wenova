package com.wenodh.wenova

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Color(0xFFA8EE65),
                    onPrimary = Color(0xFF172018),
                    background = Color(0xFF0C1115),
                    surface = Color(0xFF172128),
                    onSurface = Color(0xFFF3F6F2),
                    secondary = Color(0xFF8DBD72)
                )
            ) { HomeScreen() }
        }
    }
}

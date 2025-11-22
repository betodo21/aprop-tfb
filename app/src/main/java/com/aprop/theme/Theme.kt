package com.aprop.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF39A9DB),       // primary_blue
    secondary = Color(0xFF40C9A2),     // accent_green
    tertiary = Color(0xFFE53935),      // button_red
    background = Color(0xFFF7F7F7),    // background_gray
    onPrimary = Color(0xFFFFFFFF),     // white
    onSecondary = Color(0xFF222831),   // text_black
    error = Color(0xFFE53935),         // button_red
    onError = Color(0xFFFFFFFF)        // white
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF39A9DB),
    secondary = Color(0xFF40C9A2),
    tertiary = Color(0xFFE53935),
    background = Color(0xFFF7F7F7),
    onPrimary = Color(0xFFFFFFFF),
    onSecondary = Color(0xFF222831),
    error = Color(0xFFE53935),
    onError = Color(0xFFFFFFFF)
)


@Composable
fun ApropTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
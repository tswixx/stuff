package com.things3.android.ui.theme

import android.view.View
import android.view.Window
import android.view.WindowManager
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb

// Light Colors
val LightColorScheme = lightColorScheme(
    primary = Color(0xFF0A84FF),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE5F2FF),
    onPrimaryContainer = Color(0xFF0A84FF),
    secondary = Color(0xFF0A84FF),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE5F2FF),
    onSecondaryContainer = Color(0xFF0A84FF),
    tertiary = Color(0xFF0A84FF),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFE5F2FF),
    onTertiaryContainer = Color(0xFF0A84FF),
    error = Color(0xFFFF3B30),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF630000),
    background = Color(0xFFF2F2F7),
    onBackground = Color(0xFF000000),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF000000),
    surfaceVariant = Color(0xFFE5E5EA),
    onSurfaceVariant = Color(0xFF49494E),
    outline = Color(0xFF79797E),
    outlineVariant = Color(0xFFC6C6CA),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFF000000),
    inverseOnSurface = Color(0xFFF2F2F7),
    inversePrimary = Color(0xFF4D96FF),
    surfaceBright = Color(0xFFFFFFFF)
)

// Dark Colors
val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF0A84FF),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF1C4E8C),
    onPrimaryContainer = Color(0xFF0A84FF),
    secondary = Color(0xFF0A84FF),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFF1C4E8C),
    onSecondaryContainer = Color(0xFF0A84FF),
    tertiary = Color(0xFF0A84FF),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFF1C4E8C),
    onTertiaryContainer = Color(0xFF0A84FF),
    error = Color(0xFFFF453A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFF3A1D1B),
    onErrorContainer = Color(0xFFFFB4AB),
    background = Color(0xFF000000),
    onBackground = Color(0xFFFFFFFF),
    surface = Color(0xFF1C1C1E),
    onSurface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFF2C2C2E),
    onSurfaceVariant = Color(0xFFE3E3E8),
    outline = Color(0xFF8E8E93),
    outlineVariant = Color(0xFF444449),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFFFFFFFF),
    inverseOnSurface = Color(0xFF000000),
    inversePrimary = Color(0xFF4D96FF),
    surfaceBright = Color(0xFF2C2C2E)
)

@Composable
fun ThingsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

@Suppress("DEPRECATION")
@Composable
fun setWindowTheme(window: Window?, darkTheme: Boolean) {
    if (window == null) return
    SideEffect {
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS)
        window.statusBarColor = if (darkTheme) Color(0xFF000000).toArgb() else Color(0xFFF2F2F7).toArgb()
        window.navigationBarColor = if (darkTheme) Color(0xFF000000).toArgb() else Color(0xFFF2F2F7).toArgb()
        window.decorView.systemUiVisibility = if (darkTheme) 0 else View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
    }
}

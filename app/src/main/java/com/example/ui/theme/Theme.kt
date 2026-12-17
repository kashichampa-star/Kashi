package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val RealmeCameraColorScheme = darkColorScheme(
    primary = RealmeGold,
    onPrimary = Color.Black,
    primaryContainer = SubmarineNavy,
    onPrimaryContainer = RealmeGoldLight,
    secondary = RealmeGoldMetallic,
    onSecondary = Color.Black,
    tertiary = SubmarineBlue,
    background = CameraDarkBg,
    onBackground = TextPrimary,
    surface = CameraSurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = SubmarineNavy,
    onSurfaceVariant = TextSecondary,
    outline = RealmeGoldDark
)

@Composable
fun RealmeCameraTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = false
            controller.isAppearanceLightNavigationBars = false
        }
    }

    MaterialTheme(
        colorScheme = RealmeCameraColorScheme,
        typography = Typography,
        content = content
    )
}

package com.cogniapp.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightQuizColorScheme = lightColorScheme(
    primary = EditorialAccent,
    onPrimary = EditorialSurface,
    primaryContainer = EditorialAccentTint,
    onPrimaryContainer = EditorialInk,
    secondary = EditorialCompletedInk,
    onSecondary = EditorialSurface,
    secondaryContainer = EditorialCompletedBg,
    onSecondaryContainer = EditorialInk,
    tertiary = EditorialBestInk,
    onTertiary = EditorialSurface,
    background = EditorialCanvas,
    onBackground = EditorialInk,
    surface = EditorialSurface,
    onSurface = EditorialInk,
    surfaceVariant = EditorialSubtle,
    onSurfaceVariant = EditorialInkSecondary,
    outline = EditorialInk
)

private val DarkQuizColorScheme = darkColorScheme(
    primary = EditorialDarkAccent,
    onPrimary = EditorialDarkCanvas,
    primaryContainer = EditorialDarkAccentTint,
    onPrimaryContainer = EditorialDarkInk,
    secondary = EditorialDarkCompletedInk,
    onSecondary = EditorialDarkCanvas,
    secondaryContainer = EditorialDarkCompletedBg,
    onSecondaryContainer = EditorialDarkInk,
    tertiary = EditorialDarkBestInk,
    onTertiary = EditorialDarkCanvas,
    background = EditorialDarkCanvas,
    onBackground = EditorialDarkInk,
    surface = EditorialDarkSurface,
    onSurface = EditorialDarkInk,
    surfaceVariant = EditorialDarkSubtle,
    onSurfaceVariant = EditorialDarkInkSecondary,
    outline = EditorialDarkInk
)

/**
 * Access the CogniApp custom accessible colors and typography.
 */
object CogniTheme {
    val colors: CogniColors
        @Composable
        @ReadOnlyComposable
        get() = LocalCogniColors.current

    val typography: androidx.compose.material3.Typography
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.typography
}

@Composable
fun CogniAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val cogniColors = if (darkTheme) darkCogniColors() else lightCogniColors()
    val colorScheme = if (darkTheme) DarkQuizColorScheme else LightQuizColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM) {
                    val barColor = if (darkTheme) CharcoalSlateCanvas.toArgb() else WarmCanvas.toArgb()
                    @Suppress("DEPRECATION")
                    window.statusBarColor = barColor
                    @Suppress("DEPRECATION")
                    window.navigationBarColor = barColor
                }
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalCogniColors provides cogniColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = CogniTypography,
            content = content
        )
    }
}

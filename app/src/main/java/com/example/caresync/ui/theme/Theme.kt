package com.example.caresync.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryContainerLight,
    onPrimary = OnPrimaryContainerDark,
    primaryContainer = PrimaryMedicalBlue,
    onPrimaryContainer = OnPrimaryWhite,
    secondary = SecondaryContainerLight,
    onSecondary = OnSecondaryContainerDark,
    tertiary = AccentContainer,
    onTertiary = OnAccentContainer,
    background = OnAppBackgroundDark,
    onBackground = AppBackgroundLight,
    surface = OnAppSurfaceDark,
    onSurface = AppSurfaceLight
)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryMedicalBlue,
    onPrimary = OnPrimaryWhite,
    primaryContainer = PrimaryContainerLight,
    onPrimaryContainer = OnPrimaryContainerDark,
    secondary = SecondaryMedicalTeal,
    onSecondary = OnSecondaryWhite,
    secondaryContainer = SecondaryContainerLight,
    onSecondaryContainer = OnSecondaryContainerDark,
    tertiary = AccentCoral,
    onTertiary = OnAccentWhite,
    tertiaryContainer = AccentContainer,
    onTertiaryContainer = OnAccentContainer,
    background = AppBackgroundLight,
    onBackground = OnAppBackgroundDark,
    surface = AppSurfaceLight,
    onSurface = OnAppSurfaceDark,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantDark
)

@Composable
fun CareSyncTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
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
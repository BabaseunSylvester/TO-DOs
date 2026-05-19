package com.example.to_dos.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = SunGlowLight,
    onPrimary = EarthBrown,
    primaryContainer = SunsetOrange,
    onPrimaryContainer = MidnightPlum,

    secondary = SavannahGold,
    onSecondary = MidnightPlum,
    secondaryContainer = EarthBrown,
    onSecondaryContainer = SunGlowLight,

    tertiary = DustyRose,
    onTertiary = MidnightPlum,
    tertiaryContainer = SkyLavender,
    onTertiaryContainer = EarthBrown,

    background = MidnightPlum,
    onBackground = SkyLavender,

    surface = EarthBrown,
    onSurface = SunGlowLight,
    surfaceVariant = DustyRose,
    onSurfaceVariant = MidnightPlum,

    surfaceTint = SunGlowLight,

    inverseSurface = SkyLavender,
    inverseOnSurface = MidnightPlum,
    inversePrimary = SunsetOrange,

    error = Error,
    onError = Color.Black,
    errorContainer = ErrorContainer,
    onErrorContainer = Color.White,

    outline = CloudGray,
    outlineVariant = EarthBrown,

    scrim = Color.Black
)

private val LightColorScheme = lightColorScheme(
    primary = OceanBlue,
    onPrimary = Color.White,
    primaryContainer = SkyBlueSoft,
    onPrimaryContainer = TwilightPurple,

    secondary = CanopyGreen,
    onSecondary = Color.White,
    secondaryContainer = LawnGreen,
    onSecondaryContainer = ShadowGreen,

    tertiary = SunsetOrangeLight,
    onTertiary = Color.White,
    tertiaryContainer = SunGlowYellow,
    onTertiaryContainer = ShadowGreen,

    background = FoamWhite,
    onBackground = TwilightPurple,

    surface = Color.White,
    onSurface = TwilightPurple,
    surfaceVariant = SkyBlueSoft,
    onSurfaceVariant = ShadowGreen,

    surfaceTint = OceanBlue,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = FoamWhite,
    surfaceContainer = SurfaceContainer,
    surfaceContainerHigh = SurfaceContainerHigh,
    surfaceContainerHighest = SkyBlueSoft,
    surfaceBright = Color.White,
    surfaceDim = SurfaceDim,

    inverseSurface = TwilightPurple,
    inverseOnSurface = FoamWhite,
    inversePrimary = SunGlowYellow,

    error = ErrorLight,
    onError = Color.White,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight,

    outline = SunsetOrangeLight,
    outlineVariant = SkyBlueSoft,

    scrim = Color.Black


    /* Other default colors to override

    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    */
)

@Composable
fun TODOsTheme(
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
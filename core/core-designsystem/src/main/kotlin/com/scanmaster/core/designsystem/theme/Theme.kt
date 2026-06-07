package com.scanmaster.core.designsystem.theme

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

private val LightColorScheme = lightColorScheme(
    primary = ScanMasterTeal,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = ScanMasterTealLight,
    secondary = ScanMasterBlueLight,
    tertiary = ScanMasterSuccess,
    error = ScanMasterError,
    background = ScanMasterSurfaceLight,
    surface = ScanMasterCardLight,
    surfaceVariant = Color(0xFFE8E8E8),
)

private val DarkColorScheme = darkColorScheme(
    primary = ScanMasterTealLight,
    onPrimary = Color(0xFF003D32),
    primaryContainer = ScanMasterTealDark,
    secondary = ScanMasterBlue,
    tertiary = ScanMasterSuccess,
    error = ScanMasterError,
    background = ScanMasterSurfaceDark,
    surface = ScanMasterEditorBackground,
)

@Composable
fun ScanMasterTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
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
        typography = ScanMasterTypography,
        content = content,
    )
}

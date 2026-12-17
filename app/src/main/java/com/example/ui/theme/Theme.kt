package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

private val DarkColorScheme = darkColorScheme(
    primary = BluePrimaryLight,
    secondary = BluePrimary,
    tertiary = BluePrimaryDark,
    background = Color(0xFF1E293B),
    surface = Color(0xFF1E293B),
    onPrimary = PureWhite,
    onSecondary = PureWhite,
    onTertiary = PureWhite,
    onBackground = PureWhite,
    onSurface = PureWhite,
)

fun createLightColorScheme(primaryColor: Color) = lightColorScheme(
    primary = primaryColor,
    onPrimary = PureWhite,
    primaryContainer = primaryColor.copy(alpha = 0.12f),
    onPrimaryContainer = primaryColor,
    secondary = primaryColor,
    onSecondary = PureWhite,
    secondaryContainer = primaryColor.copy(alpha = 0.12f),
    onSecondaryContainer = primaryColor,
    tertiary = primaryColor,
    onTertiary = PureWhite,
    tertiaryContainer = primaryColor.copy(alpha = 0.12f),
    onTertiaryContainer = primaryColor,
    background = PureWhite,
    onBackground = OnSurfaceLight,
    surface = PureWhite,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceContainerHighest,
    onSurfaceVariant = OnSurfaceVariantLight,
    outline = primaryColor.copy(alpha = 0.35f),
    outlineVariant = Color(0xFFE2E8F0)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    themeColor: Color = BluePrimary,
    content: @Composable () -> Unit
) {
    val colorScheme = createLightColorScheme(themeColor)
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = androidx.compose.runtime.remember {
        com.example.data.preferences.AppPreferencesManager.prefs(
            context,
            com.example.data.preferences.AppPrefStore.MAIN
        )
    }
    var selectedHandleThemeId by androidx.compose.runtime.remember {
        androidx.compose.runtime.mutableStateOf(prefs.getString("selectedHandleThemeId", "handle_0") ?: "handle_0")
    }

    androidx.compose.runtime.DisposableEffect(Unit) {
        val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { sp, key ->
            if (key == "selectedHandleThemeId") {
                selectedHandleThemeId = sp.getString("selectedHandleThemeId", "handle_0") ?: "handle_0"
            }
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        onDispose {
            prefs.unregisterOnSharedPreferenceChangeListener(listener)
        }
    }

    val handleBaseColor = when (selectedHandleThemeId) {
        "handle_0" -> Color(0xFFD4AF37)
        "handle_1" -> com.example.ui.theme.AppThemeColors[0].color
        "handle_2" -> com.example.ui.theme.CoverPalette1Colors[1]
        "handle_3" -> com.example.ui.theme.CoverPalette1Colors[2]
        "handle_4" -> com.example.ui.theme.CoverPalette1Colors[5]
        "handle_5" -> com.example.ui.theme.CoverPalette2Colors[6]
        "handle_6" -> com.example.ui.theme.CoverPalette2Colors[0]
        else -> Color(0xFFD4AF37)
    }
    
    val textSelectionColors = TextSelectionColors(
        handleColor = handleBaseColor,
        backgroundColor = Color(0xFFA0A0A0).copy(alpha = 0.45f)
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = {
            androidx.compose.runtime.CompositionLocalProvider(
                LocalTextSelectionColors provides textSelectionColors
            ) {
                content()
            }
        }
    )
}

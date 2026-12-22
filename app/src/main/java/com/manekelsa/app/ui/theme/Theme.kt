package com.manekelsa.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ManeKelsaColorScheme = darkColorScheme(
    primary = SignalAmber,
    onPrimary = OnAmber,
    primaryContainer = Color(0xFF3B2F00),
    onPrimaryContainer = SignalAmber,
    secondary = SuccessGreenBright,
    onSecondary = CharcoalBackground,
    background = CharcoalBackground,
    onBackground = PureWhite,
    surface = CharcoalSurface,
    onSurface = PureWhite,
    surfaceVariant = CharcoalSurfaceHigh,
    onSurfaceVariant = SoftGray,
    error = AlertRedBright,
    onError = CharcoalBackground,
    outline = CrispBorder
)

@Composable
fun ManeKelsaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ManeKelsaColorScheme,
        typography = Typography,
        content = content
    )
}

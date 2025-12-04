package rosyad.robotar.learning.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Futuristic Dark Color Scheme
private val FuturisticDarkColorScheme = darkColorScheme(
    primary = CyberBlue,
    onPrimary = DarkBackground,
    primaryContainer = DarkCard,
    onPrimaryContainer = CyberBlue,
    secondary = CyberPurple,
    onSecondary = Color.White,
    secondaryContainer = DarkCardGlow,
    onSecondaryContainer = CyberPurple,
    tertiary = CyberPink,
    onTertiary = Color.White,
    tertiaryContainer = DarkCard,
    onTertiaryContainer = CyberPink,
    background = DarkBackground,
    onBackground = TextPrimary,
    surface = DarkSurface,
    onSurface = TextPrimary,
    surfaceVariant = DarkCard,
    onSurfaceVariant = TextSecondary,
    error = ErrorRed,
    onError = Color.White,
    outline = TextMuted
)

// Light scheme for compatibility (but we'll use dark by default)
private val FuturisticLightColorScheme = lightColorScheme(
    primary = CyberBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0F7FF),
    onPrimaryContainer = CyberBlue,
    secondary = CyberPurple,
    onSecondary = Color.White,
    tertiary = CyberPink,
    onTertiary = Color.White,
    background = Color(0xFFF8FAFC),
    onBackground = DarkBackground,
    surface = Color.White,
    onSurface = DarkBackground
)

@Composable
fun RobotArLearningTheme(
    darkTheme: Boolean = true, // Always dark for futuristic look
    dynamicColor: Boolean = false, // Disable dynamic color for consistent branding
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        FuturisticDarkColorScheme
    } else {
        FuturisticLightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = DarkBackground.toArgb()
            window.navigationBarColor = DarkBackground.toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = false
                isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
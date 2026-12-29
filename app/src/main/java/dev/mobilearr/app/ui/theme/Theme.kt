package dev.mobilearr.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val MobileArrDarkColors = darkColorScheme(
    primary = Color(0xFF67E8F9),
    onPrimary = Color(0xFF00363D),
    primaryContainer = Color(0xFF004F5A),
    onPrimaryContainer = Color(0xFFBDF7FF),
    secondary = Color(0xFFA5B4FC),
    onSecondary = Color(0xFF1E2659),
    secondaryContainer = Color(0xFF333D75),
    onSecondaryContainer = Color(0xFFE0E7FF),
    tertiary = Color(0xFFFCD34D),
    onTertiary = Color(0xFF3E2E00),
    tertiaryContainer = Color(0xFF5A4300),
    onTertiaryContainer = Color(0xFFFFEBA8),
    background = Color(0xFF0B1117),
    onBackground = Color(0xFFE6EDF3),
    surface = Color(0xFF0B1117),
    onSurface = Color(0xFFE6EDF3),
    surfaceVariant = Color(0xFF1E293B),
    onSurfaceVariant = Color(0xFF9FB0C3),
    surfaceContainerLowest = Color(0xFF070B10),
    surfaceContainerLow = Color(0xFF111822),
    surfaceContainer = Color(0xFF161F2C),
    surfaceContainerHigh = Color(0xFF1C2736),
    surfaceContainerHighest = Color(0xFF233042),
    outline = Color(0xFF425468),
    outlineVariant = Color(0xFF263344),
    error = Color(0xFFFF897D),
    onError = Color(0xFF5C0E0A),
    errorContainer = Color(0xFF7D1D17),
    onErrorContainer = Color(0xFFFFDAD6),
)

private val MobileArrLightColors = lightColorScheme(
    primary = Color(0xFF006875),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFA6EEFF),
    onPrimaryContainer = Color(0xFF001F24),
    secondary = Color(0xFF4355B9),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDEE1FF),
    onSecondaryContainer = Color(0xFF00105C),
    tertiary = Color(0xFF8C5A00),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFDEA8),
    onTertiaryContainer = Color(0xFF2C1900),
    background = Color(0xFFF4F7FA),
    onBackground = Color(0xFF111822),
    surface = Color(0xFFF4F7FA),
    onSurface = Color(0xFF111822),
    surfaceVariant = Color(0xFFDDE5EC),
    onSurfaceVariant = Color(0xFF425260),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFEEF3F7),
    surfaceContainer = Color(0xFFE7EEF4),
    surfaceContainerHigh = Color(0xFFE0E8F0),
    surfaceContainerHighest = Color(0xFFD8E2EC),
    outline = Color(0xFF6B7C8C),
    outlineVariant = Color(0xFFC3D0DB),
)

private val ExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MobileArrTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> MobileArrDarkColors
        else -> MobileArrLightColors
    }

    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        motionScheme = MotionScheme.expressive(),
        shapes = ExpressiveShapes,
        content = content,
    )
}

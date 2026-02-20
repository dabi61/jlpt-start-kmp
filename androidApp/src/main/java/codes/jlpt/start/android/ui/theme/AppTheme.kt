package codes.jlpt.start.android.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import codes.jlpt.start.android.R
import codes.jlpt.start.core.designtoken.ColorTokens

private val Sora = FontFamily(
    Font(R.font.sora_wght, weight = FontWeight.Normal),
    Font(R.font.sora_wght, weight = FontWeight.SemiBold),
    Font(R.font.sora_wght, weight = FontWeight.Bold),
)

private val Manrope = FontFamily(
    Font(R.font.manrope_wght, weight = FontWeight.Normal),
    Font(R.font.manrope_wght, weight = FontWeight.Medium),
    Font(R.font.manrope_wght, weight = FontWeight.SemiBold),
)

private val LightColors = lightColorScheme(
    primary = Color(ColorTokens.accent),
    onPrimary = Color.White,
    secondary = Color(ColorTokens.accentStrong),
    background = Color(ColorTokens.bg),
    onBackground = Color(ColorTokens.ink),
    surface = Color(ColorTokens.surface),
    onSurface = Color(ColorTokens.ink),
    outline = Color(ColorTokens.line),
    error = Color(ColorTokens.error),
)

private val DarkColors = darkColorScheme(
    primary = Color(ColorTokens.accent),
    secondary = Color(ColorTokens.accentStrong),
)

private val AppTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = Sora,
        fontWeight = FontWeight.SemiBold,
        fontSize = 36.sp,
        lineHeight = 44.sp,
    ),
    headlineLarge = TextStyle(
        fontFamily = Sora,
        fontWeight = FontWeight.SemiBold,
        fontSize = 30.sp,
        lineHeight = 38.sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = Sora,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 32.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = Manrope,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = Manrope,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 22.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = Manrope,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
    ),
)

@Composable
fun StartJlptTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        typography = AppTypography,
        content = content,
    )
}

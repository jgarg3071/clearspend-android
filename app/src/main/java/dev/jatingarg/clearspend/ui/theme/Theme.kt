package dev.jatingarg.clearspend.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val ClearGreen = Color(0xFF157A5E)
val ClearLime = Color(0xFFB6F36B)
val ClearInk = Color(0xFF101815)
val ClearCanvas = Color(0xFFF4F7F5)
val ClearSurface = Color(0xFFFFFFFF)
val ClearMuted = Color(0xFF5F6D67)
val ClearLine = Color(0xFFDDE5E0)
val ClearCoral = Color(0xFFE06A52)
val ClearBlue = Color(0xFF5476E8)
val ClearGold = Color(0xFFE0A940)

private val LightColors = lightColorScheme(
    primary = ClearGreen,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD9F4E9),
    onPrimaryContainer = Color(0xFF063B2C),
    secondary = Color(0xFF52665D),
    tertiary = ClearLime,
    background = ClearCanvas,
    onBackground = ClearInk,
    surface = ClearSurface,
    onSurface = ClearInk,
    surfaceVariant = Color(0xFFECF1EE),
    onSurfaceVariant = ClearMuted,
    outline = Color(0xFFAAB8B1),
    outlineVariant = ClearLine,
    error = ClearCoral,
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF68DDB7),
    onPrimary = Color(0xFF003829),
    primaryContainer = Color(0xFF0D503C),
    onPrimaryContainer = Color(0xFFB8F4DF),
    secondary = Color(0xFFB8CCC2),
    tertiary = ClearLime,
    background = Color(0xFF0D1512),
    onBackground = Color(0xFFE7EFEA),
    surface = Color(0xFF15201B),
    onSurface = Color(0xFFE7EFEA),
    surfaceVariant = Color(0xFF1D2B25),
    onSurfaceVariant = Color(0xFFACBBB4),
    outline = Color(0xFF75857D),
    outlineVariant = Color(0xFF273A31),
    error = Color(0xFFFFB4A5),
)

private val ClearSpendTypography = Typography(
    displaySmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 42.sp, letterSpacing = (-1.6).sp),
    headlineLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 32.sp, letterSpacing = (-0.8).sp),
    headlineMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 26.sp, letterSpacing = (-0.45).sp),
    headlineSmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, letterSpacing = (-0.2).sp),
    titleLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 20.sp),
    titleMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
    bodyLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 23.sp),
    bodyMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    labelLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
    labelMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 12.sp),
    labelSmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium, fontSize = 11.sp),
)

@Composable
fun ClearSpendTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = ClearSpendTypography,
        content = content,
    )
}

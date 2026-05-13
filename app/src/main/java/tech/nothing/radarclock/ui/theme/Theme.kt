package tech.nothing.radarclock.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val RadarGreen = Color(0xFF7FFFB2)
val RadarGreenDim = Color(0xFF2A8A55)
val RadarGrid = Color(0x3300FF6E)
val RadarRed = Color(0xFFD64545)
val RadarBg = Color(0xFF000000)

private val RadarColorScheme = darkColorScheme(
    primary = RadarGreen,
    onPrimary = RadarBg,
    background = RadarBg,
    onBackground = RadarGreen,
    surface = RadarBg,
    onSurface = RadarGreen,
)

private val RadarTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        fontSize = 64.sp,
        letterSpacing = 4.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        letterSpacing = 2.sp,
    ),
)

@Composable
fun RadarClockTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = RadarColorScheme,
        typography = RadarTypography,
        content = content,
    )
}

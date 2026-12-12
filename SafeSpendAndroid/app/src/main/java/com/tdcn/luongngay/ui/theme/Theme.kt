package com.tdcn.luongngay.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val SafeGreen = Color(0xFF16A34A)
val SafeGreenBg = Color(0xFFDCFCE7)
val CautionAmber = Color(0xFFD97706)
val CautionAmberBg = Color(0xFFFEF3C7)
val SoftAlertOrange = Color(0xFFEA580C)
val SoftAlertOrangeBg = Color(0xFFFFEDD5)
val PrimaryBlue = Color(0xFF1D4ED8)
val SurfaceSlate = Color(0xFFF8FAFC)
val TextDark = Color(0xFF0F172A)
val TextMuted = Color(0xFF64748B)

private val LightColorScheme = lightColorScheme(
    primary = SafeGreen,
    onPrimary = Color.White,
    secondary = PrimaryBlue,
    onSecondary = Color.White,
    background = SurfaceSlate,
    surface = Color.White,
    onBackground = TextDark,
    onSurface = TextDark
)

@Composable
fun LuongNgayTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        content = content
    )
}

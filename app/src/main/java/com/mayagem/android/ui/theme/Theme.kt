package com.mayagem.android.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object MayaColors {
    val NeuBg = Color(0xFFE8EEF5)
    val NeuCard = Color(0xFFEDF2F8)
    val NeuInset = Color(0xFFDDE5F0)
    val NeuShadowLight = Color(0xFFFFFFFF)
    val NeuShadowDark = Color(0xFFC5D0E0)

    val TextPrimary = Color(0xFF1A2338)
    val TextSecondary = Color(0xFF5D6C84)

    val BlueStart = Color(0xFF539DF3)
    val BlueEnd = Color(0xFF2563EB)
    val GreenDot = Color(0xFF34D399)
    val RedDot = Color(0xFFF43F5E)
    val AmberDot = Color(0xFFF59E0B)

    val CosmicBgTop = Color(0xFF060A17)
    val CosmicBgBottom = Color(0xFF0E1730)
    val CosmicCyan = Color(0xFF38BDF8)
    val CosmicGold = Color(0xFFFBBF24)
}

private val LightColors = lightColorScheme(
    primary = MayaColors.BlueEnd,
    background = MayaColors.NeuBg,
    surface = MayaColors.NeuCard,
    onPrimary = Color.White,
    onBackground = MayaColors.TextPrimary,
    onSurface = MayaColors.TextPrimary
)

private val DarkColors = darkColorScheme(
    primary = MayaColors.CosmicCyan,
    background = MayaColors.CosmicBgTop,
    surface = Color(0xFF141E38),
    onPrimary = Color.Black,
    onBackground = Color.White,
    onSurface = Color.White
)

@Composable
fun MayaGemTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}

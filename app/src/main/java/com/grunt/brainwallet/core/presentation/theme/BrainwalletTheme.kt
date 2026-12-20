package com.grunt.brainwallet.core.presentation.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import com.brainwallet.R

val nearBlack = Color(0xFF151515)
val lavender = Color(0xFFDDD5FA)
val chili = Color(0xFFCE3025)

val ibmPlexSansFamily = FontFamily(
    Font(R.font.ibm_plex_sans_regular, FontWeight.Normal),
    Font(R.font.ibm_plex_sans_medium, FontWeight.Medium),
    Font(R.font.ibm_plex_sans_semi_bold, FontWeight.SemiBold),
    Font(R.font.ibm_plex_sans_bold, FontWeight.Bold),
    Font(R.font.ibm_plex_sans_extra_light, FontWeight.ExtraLight),
    Font(R.font.ibm_plex_sans_light, FontWeight.Light),
    Font(R.font.ibm_plex_sans_thin, FontWeight.Thin),
    Font(R.font.ibm_plex_sans_italic, FontWeight.Normal, FontStyle.Italic),
)

@Immutable
data class BrainwalletColors(
    val surface: Color = Color(0xFF161B26),
    val background: Color = Color(0xFF0E1117),
    val content: Color = Color.White,
    val border: Color = Color(0xFF2B3245),
    val info: Color = Color(0xFF2968F2),
    val affirm: Color = Color(0xFF2EE58A),
    val warn: Color = Color(0xFFFFAE00),
    val error: Color = chili,
)

val LocalBrainwalletColors = staticCompositionLocalOf { BrainwalletColors() }
val LocalDarkModeFlag = staticCompositionLocalOf { true }

object BrainwalletTheme {
    val colors: BrainwalletColors
        @Composable
        get() = LocalBrainwalletColors.current
}

@Composable
fun BrainwalletTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) {
        BrainwalletColors()
    } else {
        BrainwalletColors(
            surface = Color.White,
            background = Color(0xFFF3F6FA),
            content = Color(0xFF0E1117),
            border = Color(0xFFD5DCE6),
        )
    }
    CompositionLocalProvider(
        LocalBrainwalletColors provides colors,
        LocalDarkModeFlag provides darkTheme,
        content = content
    )
}

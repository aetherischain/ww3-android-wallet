package com.brainwallet.ui.theme
import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode

val colorWhite = Color(0xFFFFFFFF)
val colorBlue = Color(0xFF114CD4)
val color80PercentMidnite = Color(0xFF0F0853).copy(alpha = 0.8f)
val colorMidnite = Color(0xFF0F0853)
val colorSemiWhite = Color(0xFFFFFFFF).copy(alpha = 0.8f)
val colorLightWhite = Color(0x08FFFFFF)

// / Main Screen Background Colors
val colorMainScreenBackground1 = Color(0xFF0E1117)
val colorMainScreenBackground2 = Color(0xFF111620)
val colorMainScreenBackground3 = Color(0xFF0E1117)
val colorMainScreenBackground4 = Color(0xFF0B0E14)
val colorMainScreenBackground5 = Color(0xFF090C10)

val colorMainScreenBackground6 = Color(0xFF8B5CF6)

/**
 * A reusable vertical gradient brush for text and backgrounds.33
 */
val gameTitleGradient: Brush
    @Composable
    get() = Brush.verticalGradient(
        colors = listOf(
            colorWhite,
            colorWhite,
            colorBlue,
        )
    )
val gameTaglineGradient: Brush
    @Composable
    get() = Brush.verticalGradient(
        colors = listOf(
            colorWhite,
            colorWhite,
            colorWhite,
            colorBlue,
        )
    )
val gameHubBackgroundGradient: Brush

    @Composable
    get() = Brush.radialGradient(
        colors = listOf(
            Color(0x80000000),
            Color(0x4D5827E2)
        ),
        center = Offset(100 / 2.0f, 200 / 2.0f),
        radius = 100 / 2.0f,
        tileMode = TileMode.Clamp
    )

val balanceBackgroundGradientOld: Brush

    @Composable
    get() = Brush.verticalGradient(
        0.0f to colorMainScreenBackground5,
        1.0f to colorMainScreenBackground1,
        startY = 0f,
        endY = Float.POSITIVE_INFINITY,
        tileMode = TileMode.Clamp
    )

val balanceBackgroundGradient: Brush

    @Composable
    get() = Brush.linearGradient(
        colors = listOf(
            Color(0xFF132622),
            Color(0xFF161B26),
            Color(0xFF221A36)
        ),
        start = Offset.Zero,
        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
        tileMode = TileMode.Clamp
    )
val bentoDarkSurfaceGradient: Brush
    @Composable
    get() = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF161B26),
            Color(0xFF141923)
        ),
        startY = 0f,
        endY = 300f
    )

val bentoLightSurfaceGradient: Brush
    @Composable
    get() = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFFFFFFF),
            Color(0xFFF8FAFC)
        ),
        startY = 0f,
        endY = 100f
    )
val mainScreenDarkSurfaceGradient: Brush
    @Composable
    get() = Brush.verticalGradient(
        0.0f to colorMainScreenBackground1,
        0.5f to colorMainScreenBackground2,
        1.0f to colorMainScreenBackground5,
        startY = 0f,
        endY = Float.POSITIVE_INFINITY
    )

val mainScreenLightSurfaceGradient: Brush
    @Composable
    get() = Brush.verticalGradient(
        colors = listOf(
            ww3BgLight,
            ww3BgLight
        ),
        startY = 0f,
        endY = 100f
    )
val bentoLightBorderGradient: Brush

    @Composable
    get() = Brush.linearGradient(
        colors = listOf(
            ww3BorderLight,
            ww3BorderLight,
        ),
        start = Offset.Zero,
        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
    )
val bentoClearGradient: Brush

    @Composable
    get() = Brush.linearGradient(
        colors = listOf(
            Color(0xFFFFFFFF).copy(alpha = 0.0f),
            Color(0xFFFFFFFF).copy(alpha = 0.0f)
        ),
        start = Offset(Float.MIN_VALUE, Float.POSITIVE_INFINITY),
        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
    )

val bentoSemiWhiteGradient: Brush

    @Composable
    get() = Brush.linearGradient(
        colors = listOf(
            Color(0xFFFFFFFF).copy(alpha = 0.2f),
            Color(0xFFFFFFFF).copy(alpha = 0.2f)
        ),
        start = Offset(Float.MIN_VALUE, Float.POSITIVE_INFINITY),
        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
    )
val bentoBalanceGameDarkBorderGradient: Brush

    @Composable
    get() = Brush.linearGradient(
        colors = listOf(
            Color(0xFF2EE58A).copy(alpha = 0.9f),
            Color(0xFF38BDF8).copy(alpha = 0.55f),
            Color(0xFF8B5CF6).copy(alpha = 0.9f)
        ),
        start = Offset.Zero,
        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
    )

val bentoDarkBorderGradient: Brush

    @Composable
    get() = Brush.linearGradient(
        colors = listOf(
            Color(0xFF273043),
            Color(0xFF273043)
        ),
        start = Offset.Zero,
        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
    )

val bentoModalDarkGradient: Brush

    @Composable
    get() = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF161B26),
            Color(0xFF0E1117)
        ),
        startY = 0f,
        endY = Float.POSITIVE_INFINITY,
    )

fun giftCardGradient1(size: androidx.compose.ui.geometry.Size): Brush {
    return Brush.radialGradient(
        colors = listOf(
            Color(0xFF475A96).copy(alpha = 1f),
            Color(0xFF1F263F).copy(alpha = 1f)
        ),
        center = Offset(size.width / 2.2f, size.height / 2.2f),
        radius = 500 / 2.0f,
        tileMode = TileMode.Clamp
    )
}

fun giftCardGradient2(size: androidx.compose.ui.geometry.Size): Brush {
    return Brush.radialGradient(
        colors = listOf(
            Color(0xFF575971).copy(alpha = 1f),
            Color(0xFF1E202D).copy(alpha = 1f)
        ),
        Offset(size.width / 2.5f, size.height / 2.5f),
        radius = 300 / 2.0f,
        tileMode = TileMode.Clamp
    )
}

fun giftCardGradient3(size: androidx.compose.ui.geometry.Size): Brush {
    return Brush.radialGradient(
        colors = listOf(
            Color(0xFFFB6E36).copy(alpha = 1f),
            Color(0xFFD43603).copy(alpha = 1f)
        ),
        Offset(size.width / 1.5f, size.height / 1.5f),
        radius = 200 / 2.0f,
        tileMode = TileMode.Clamp
    )
}

val bentoEmojiSectionGradient: Brush

    @Composable
    get() = Brush.linearGradient(
        colors = listOf(
            Color(0xFF14134c).copy(alpha = 0.8f),
            Color(0xFF5827e2).copy(alpha = 0.1f)
        ),
        start = Offset(Float.MIN_VALUE, Float.POSITIVE_INFINITY),
        end = Offset(Float.MIN_VALUE, Float.POSITIVE_INFINITY),
    )

val bentoHowToSectionGradient: Brush

    @Composable
    get() = Brush.linearGradient(
        colors = listOf(
            Color(0xFF14134c).copy(alpha = 0.9f),
            Color(0xFF5827e2).copy(alpha = 0.25f)
        ),
        start = Offset(Float.MIN_VALUE, Float.POSITIVE_INFINITY),
        end = Offset(Float.MIN_VALUE, Float.POSITIVE_INFINITY),
    )

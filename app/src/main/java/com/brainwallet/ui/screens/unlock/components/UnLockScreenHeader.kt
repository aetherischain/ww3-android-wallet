package com.brainwallet.ui.screens.unlock.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brainwallet.data.model.AppSetting
import com.brainwallet.ui.theme.BrainwalletAppTheme
import com.brainwallet.ui.theme.DesignTheme
import com.brainwallet.R.drawable
import com.brainwallet.ui.theme.IBMPlexSans
import com.brainwallet.ui.theme.LocalIsDarkModeFlag

@Composable
fun UnLockScreenHeader(
    formattedLtcPrice: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val iconLogo = if (LocalIsDarkModeFlag.current) {
            com.brainwallet.R.drawable.brainwallet_logotype_white
        } else {
            com.brainwallet.R.drawable.brainwallet_logotype_color
        }

        Text(
            modifier = Modifier
                .padding(
                    top = 36.dp,
                    bottom = 14.dp
                )
                .fillMaxWidth(),
            text = formattedLtcPrice,
            style = TextStyle(
                fontFamily = IBMPlexSans,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp
            ),
            textAlign = TextAlign.End,
            color = DesignTheme.colors.affirm
        )
        Image(
            painter = painterResource(drawable.ww3_logo),
            contentDescription = "WW3 Logo",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .border(1.5.dp, DesignTheme.colors.affirm.copy(alpha = 0.7f), CircleShape)
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = buildAnnotatedString {
                withStyle(
                    SpanStyle(
                        color = DesignTheme.colors.content,
                        fontWeight = FontWeight.Bold
                    )
                ) { append("WALLET ") }
                withStyle(
                    SpanStyle(
                        color = DesignTheme.colors.affirm,
                        fontWeight = FontWeight.Bold
                    )
                ) { append("WW3") }
            },
            fontFamily = IBMPlexSans,
            fontSize = 30.sp,
            letterSpacing = 1.4.sp
        )
        Text(
            modifier = Modifier.padding(top = 6.dp),
            text = "WAYA WOLF COIN V3 SPV",
            fontFamily = IBMPlexSans,
            fontSize = 11.sp,
            letterSpacing = 1.5.sp,
            color = DesignTheme.colors.content.copy(alpha = 0.65f)
        )
    }
}

@PreviewLightDark
@Composable
private fun UnLockScreenHeaderPreview() {
    BrainwalletAppTheme(appSetting = AppSetting(isDarkMode = isSystemInDarkTheme())) {
        Box(modifier = Modifier.background(DesignTheme.colors.background)) {
            UnLockScreenHeader(formattedLtcPrice = "100")
        }
    }
}

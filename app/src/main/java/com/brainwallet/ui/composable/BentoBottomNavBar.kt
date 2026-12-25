package com.brainwallet.ui.composable

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brainwallet.ui.screens.ww3.Wwc3Tab
import com.brainwallet.ui.theme.IBMPlexSans
import com.brainwallet.ui.theme.ww3BorderDark
import com.brainwallet.ui.theme.ww3BorderLight
import com.brainwallet.ui.theme.ww3Emerald
import com.brainwallet.ui.theme.ww3EmeraldDark
import com.brainwallet.ui.theme.ww3TextMuted

@Composable
fun BentoBottomNavBar(
    isDarkMode: Boolean,
    selectedTab: Wwc3Tab,
    onTabSelected: (Wwc3Tab) -> Unit,
    modifier: Modifier = Modifier
) {
    val barBg = if (isDarkMode) Color(0xFF10141D) else Color.White
    val borderColor = if (isDarkMode) ww3BorderDark else ww3BorderLight
    val activeColor = if (isDarkMode) ww3Emerald else ww3EmeraldDark
    val inactiveColor = if (isDarkMode) ww3TextMuted else Color(0xFF64748B)

    val items: List<Triple<Wwc3Tab, String, ImageVector>> = listOf(
        Triple(Wwc3Tab.HOME, "Acasă", Icons.Rounded.Home),
        Triple(Wwc3Tab.WALLET, "Portofel", Icons.Outlined.AccountBalanceWallet),
        Triple(Wwc3Tab.STAKE, "Stake", Icons.Rounded.Layers),
        Triple(Wwc3Tab.MARKET, "Piață", Icons.Outlined.ShoppingCart),
        Triple(Wwc3Tab.SETTINGS, "Setări", Icons.Rounded.Settings)
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(barBg)
            .navigationBarsPadding()
    ) {
        HorizontalDivider(thickness = 1.dp, color = borderColor)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp)
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { (tab, label, icon) ->
                val isSelected = selectedTab == tab
                val tint = if (isSelected) activeColor else inactiveColor
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onTabSelected(tab) }
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = tint,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = label,
                        fontFamily = IBMPlexSans,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        fontSize = 11.sp,
                        color = tint,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

package com.brainwallet.ui.screens.send

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brainwallet.constants.BWConstants
import com.brainwallet.tools.manager.FeeManager
import com.brainwallet.tools.util.BRExchange.ONE_LITECOIN_OF_LITOSHIS
import com.brainwallet.ui.screens.main.MainViewModel
import com.brainwallet.ui.screens.settings.SettingsEvent
import com.brainwallet.ui.screens.settings.SettingsViewModel
import com.brainwallet.ui.screens.ww3.formatWwc3Coins
import com.brainwallet.ui.theme.IBMPlexSans
import com.brainwallet.ui.theme.ww3BorderDark
import com.brainwallet.ui.theme.ww3BorderLight
import com.brainwallet.ui.theme.ww3Emerald
import com.brainwallet.ui.theme.ww3EmeraldDark
import com.brainwallet.ui.theme.ww3Red
import com.brainwallet.ui.theme.ww3SurfaceDark
import com.brainwallet.ui.theme.ww3SurfaceLight
import com.brainwallet.ui.theme.ww3TextMuted
import com.brainwallet.ui.theme.ww3TextPrimary
import com.brainwallet.wallet.BRWalletManager
import org.koin.compose.viewmodel.koinViewModel
import java.math.BigDecimal

@Composable
fun PreSend(
    modifier: Modifier = Modifier,
    viewModel: SendViewModel = koinViewModel(),
    mainViewModel: MainViewModel = koinViewModel(),
    settingsViewModel: SettingsViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()
    val mainState by mainViewModel.state.collectAsState()
    val settingsState by settingsViewModel.state.collectAsState()
    val onEvent = viewModel::onEvent

    // Keep amount entry strictly in WW3 coins on this screen so Estimated Fiat stays below it.
    LaunchedEffect(state.userViewsFiat) {
        if (state.userViewsFiat) {
            onEvent(SendEvent.OnToggleFiatOrLTC)
        }
    }

    val isDark = state.darkMode
    val surface = if (isDark) ww3SurfaceDark else ww3SurfaceLight
    val border = if (isDark) ww3BorderDark else ww3BorderLight
    val primaryText = if (isDark) ww3TextPrimary else Color(0xFF0E1117)
    val secondaryText = if (isDark) ww3TextMuted else Color(0xFF64748B)
    val accent = if (isDark) ww3Emerald else ww3EmeraldDark

    var feeDropdownExpanded by remember { mutableStateOf(false) }

    val amountCoins = state.amountInLitoshi
        .divide(BigDecimal(ONE_LITECOIN_OF_LITOSHIS), 8, BWConstants.ROUNDING_MODE)
    val estimatedFiat = amountCoins.multiply(BigDecimal(state.selectedCurrency.rate.toDouble()))
    val estimatedFiatFormatted = if (state.selectedCurrency.rate > 0f) {
        "%.2f".format(estimatedFiat)
    } else {
        "0.00"
    }

    val networkFeeCoins = state.networkFees
        .divide(BigDecimal(ONE_LITECOIN_OF_LITOSHIS), 6, BWConstants.ROUNDING_MODE)
    val currentFeeLabel = when (settingsState.selectedFeeType) {
        FeeManager.ECONOMY -> "Taxă Rețea · Mică"
        FeeManager.REGULAR -> "Taxă Rețea · Medie"
        else -> "Taxă Rețea · Rapidă"
    }

    val addressBorder = when {
        state.recipientLTCAddress.isEmpty() -> accent.copy(alpha = 0.65f)
        state.isLTCAddressValid -> accent
        else -> ww3Red
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = surface,
        unfocusedContainerColor = surface,
        focusedBorderColor = accent,
        unfocusedBorderColor = border,
        focusedTextColor = primaryText,
        unfocusedTextColor = primaryText,
        cursorColor = accent
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. RECIPIENT ADDRESS (OR SCAN QR)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "RECIPIENT ADDRESS (OR SCAN QR)",
                fontFamily = IBMPlexSans,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                letterSpacing = 0.8.sp,
                color = secondaryText
            )
            OutlinedTextField(
                value = state.recipientLTCAddress,
                onValueChange = { onEvent(SendEvent.OnRecipientAddressChanged(it.trim())) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("W... (adresă WW3)", color = secondaryText, fontSize = 13.sp) },
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { onEvent(SendEvent.OnTapPasteLTCAddress) }) {
                            Icon(
                                imageVector = Icons.Default.ContentPaste,
                                contentDescription = "Lipește adresa",
                                tint = secondaryText,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        IconButton(onClick = { onEvent(SendEvent.OnTapShowCameraForQRLTCAddress) }) {
                            Icon(
                                imageVector = Icons.Default.QrCode,
                                contentDescription = "Scanează QR",
                                tint = accent,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = surface,
                    unfocusedContainerColor = surface,
                    focusedBorderColor = addressBorder,
                    unfocusedBorderColor = addressBorder,
                    focusedTextColor = primaryText,
                    unfocusedTextColor = primaryText,
                    cursorColor = accent
                )
            )
        }

        // 2. WW3 AMOUNT
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "WW3 AMOUNT",
                    fontFamily = IBMPlexSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    letterSpacing = 0.8.sp,
                    color = secondaryText
                )
                Text(
                    text = "MAX (${formatWwc3Coins(mainState.litoshiBalance)} WW3)",
                    fontFamily = IBMPlexSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    color = accent,
                    modifier = Modifier.clickable {
                        val feeCoins = networkFeeCoins.max(BigDecimal("0.001"))
                        val maxSpendable = (mainState.litoshiBalance - feeCoins).coerceAtLeast(BigDecimal.ZERO)
                        onEvent(SendEvent.OnAmountChanged(maxSpendable.stripTrailingZeros().toPlainString()))
                    }
                )
            }
            OutlinedTextField(
                value = state.amountString,
                onValueChange = { onEvent(SendEvent.OnAmountChanged(it)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                placeholder = { Text("0.00", color = secondaryText, fontSize = 14.sp) },
                suffix = {
                    Text(
                        text = "WW3",
                        fontFamily = IBMPlexSans,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = secondaryText
                    )
                },
                shape = RoundedCornerShape(12.dp),
                colors = fieldColors
            )
        }

        // 3. ESTIMATED AMOUNT IN USD
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "ESTIMATED AMOUNT IN ${state.selectedCurrency.code}",
                fontFamily = IBMPlexSans,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                letterSpacing = 0.8.sp,
                color = secondaryText
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(surface)
                    .border(1.dp, border, RoundedCornerShape(12.dp))
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = estimatedFiatFormatted,
                    fontFamily = IBMPlexSans,
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp,
                    color = primaryText
                )
                Text(
                    text = state.selectedCurrency.code,
                    fontFamily = IBMPlexSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = secondaryText
                )
            }
        }

        // 4. NETWORK FEE Dropdown
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "NETWORK FEE",
                    fontFamily = IBMPlexSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    letterSpacing = 0.8.sp,
                    color = secondaryText
                )
                if (networkFeeCoins > BigDecimal.ZERO) {
                    Text(
                        text = "~${networkFeeCoins.toPlainString()} WW3",
                        fontFamily = IBMPlexSans,
                        fontSize = 11.sp,
                        color = accent
                    )
                }
            }
            Box(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(surface)
                        .border(1.dp, border, RoundedCornerShape(12.dp))
                        .clickable { feeDropdownExpanded = true }
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = currentFeeLabel,
                        fontFamily = IBMPlexSans,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                        color = primaryText
                    )
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = null,
                        tint = secondaryText
                    )
                }
                DropdownMenu(
                    expanded = feeDropdownExpanded,
                    onDismissRequest = { feeDropdownExpanded = false }
                ) {
                    listOf(
                        Triple(FeeManager.ECONOMY, "Mică (Economy)", 10000L),
                        Triple(FeeManager.REGULAR, "Medie (Regular)", 100000L),
                        Triple(FeeManager.LUXURY, "Rapidă (High)", 200000L)
                    ).forEach { (feeType, title, feePerKb) ->
                        DropdownMenuItem(
                            text = { Text(title, fontFamily = IBMPlexSans) },
                            onClick = {
                                feeDropdownExpanded = false
                                settingsViewModel.onEvent(SettingsEvent.OnFeeTypeChange(feeType))
                                runCatching { BRWalletManager.getInstance().setFeePerKb(feePerKb) }
                                onEvent(SendEvent.OnAmountChanged(state.amountString))
                            }
                        )
                    }
                }
            }
        }

        // Optional memo field (discreet)
        OutlinedTextField(
            value = state.userMemorandum,
            onValueChange = { onEvent(SendEvent.OnUserMemorandumChanged(it)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text("Notă / Memo (opțional)", color = secondaryText, fontSize = 13.sp) },
            shape = RoundedCornerShape(12.dp),
            colors = fieldColors
        )
    }
}

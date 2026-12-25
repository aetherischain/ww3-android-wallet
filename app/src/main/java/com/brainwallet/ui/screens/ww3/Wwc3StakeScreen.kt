package com.brainwallet.ui.screens.ww3

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brainwallet.constants.BWConstants
import com.brainwallet.data.repository.ExternalStakingNodeConfig
import com.brainwallet.data.repository.ExternalStakingNodeStatus
import com.brainwallet.data.repository.Wwc3ExplorerNetworkStats
import com.brainwallet.data.repository.Wwc3StakingNodeClient
import com.brainwallet.presenter.entities.TransactionItem
import com.brainwallet.tools.manager.BRClipboardManager
import com.brainwallet.tools.manager.BRSharedPrefs
import com.brainwallet.tools.security.BRKeyStore
import com.brainwallet.tools.security.BiometricAuthHelper
import com.brainwallet.tools.security.PostAuth
import com.brainwallet.tools.util.BRExchange.ONE_LITECOIN_OF_LITOSHIS
import com.brainwallet.tools.util.Wwc3StakeUtxo
import com.brainwallet.tools.util.Wwc3StakingCalculator
import com.brainwallet.tools.util.Wwc3StakingSummary
import com.brainwallet.ui.bentosections.balancebento.BalanceBentoState
import com.brainwallet.ui.composable.passcode.PasscodeIndicator
import com.brainwallet.ui.composable.passcode.PasscodeKeypad
import com.brainwallet.ui.composable.passcode.PasscodeKeypadEvent
import com.brainwallet.ui.screens.main.MainScreenState
import com.brainwallet.ui.theme.IBMPlexSans
import com.brainwallet.ui.theme.ww3Amber
import com.brainwallet.ui.theme.ww3Emerald
import com.brainwallet.ui.theme.ww3EmeraldDark
import com.brainwallet.ui.theme.ww3Purple
import com.brainwallet.ui.theme.ww3Red
import com.brainwallet.ui.theme.ww3SurfaceDarkAlt
import com.brainwallet.wallet.BRWalletManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.math.BigDecimal

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Wwc3StakeScreen(
    mainState: MainScreenState,
    balanceState: BalanceBentoState,
    receiveAddress: String,
    isDarkMode: Boolean,
    onBack: () -> Unit,
    onRefreshWallet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val primaryText = wwc3PrimaryText(isDarkMode)
    val secondaryText = wwc3SecondaryText(isDarkMode)
    val accent = if (isDarkMode) ww3Emerald else ww3EmeraldDark

    var explorerStats by remember { mutableStateOf<Wwc3ExplorerNetworkStats?>(null) }
    var stakingSummary by remember { mutableStateOf(Wwc3StakingSummary()) }
    var maxSpendableSat by remember { mutableStateOf(0L) }
    var minOutputSat by remember { mutableStateOf(100_000L) }
    var isLoading by remember { mutableStateOf(false) }

    var splitCount by remember { mutableIntStateOf(4) }
    var splitAmountText by remember { mutableStateOf("") }
    var splitError by remember { mutableStateOf<String?>(null) }
    var isPreparingSplit by remember { mutableStateOf(false) }
    var pendingSplitPayload by remember { mutableStateOf<Pair<Long, ByteArray>?>(null) }

    var nodeConfig by remember { mutableStateOf(Wwc3StakingNodeClient.loadConfig(context)) }
    var expandNodeConfig by remember { mutableStateOf(nodeConfig.enabled) }
    var nodeStatus by remember { mutableStateOf<ExternalStakingNodeStatus?>(null) }
    var isCheckingNode by remember { mutableStateOf(false) }

    val refreshAll: () -> Unit = {
        scope.launch {
            isLoading = true
            val fetchedStats = Wwc3StakingNodeClient.fetchExplorerSummary()
            if (fetchedStats != null) explorerStats = fetchedStats

            val height = maxOf(
                balanceState.currentBlockHeight.toLong(),
                mainState.ltcStats.currentBlockHeight.toLong(),
                fetchedStats?.blockCount ?: 0L
            )
            val nowSec = System.currentTimeMillis() / 1000L
            val (summary, maxSat, minSat) = withContext(Dispatchers.IO) {
                val wm = BRWalletManager.getInstance()
                if (!wm.isCreated()) {
                    Triple(Wwc3StakingCalculator.parseNativeUtxosAndSummarize("", height, nowSec), 0L, 100_000L)
                } else {
                    val raw = runCatching { wm.getStakingUtxos() }.getOrDefault("")
                    val s = Wwc3StakingCalculator.parseNativeUtxosAndSummarize(raw, height, nowSec)
                    val maxOut = runCatching { wm.getMaxOutputAmount() }.getOrDefault(0L)
                    val minOut = runCatching { wm.getMinOutputAmount() }.getOrDefault(100_000L)
                    Triple(s, maxOut, minOut)
                }
            }
            stakingSummary = summary
            maxSpendableSat = maxSat
            minOutputSat = minSat
            if (splitAmountText.isBlank() && maxSat > 0L) {
                val safeMax = (maxSat - maxOf(50_000L, splitCount * 40_000L)).coerceAtLeast(0L)
                if (safeMax > 0L) {
                    splitAmountText = formatWwc3Coins(
                        BigDecimal(safeMax).divide(BigDecimal(ONE_LITECOIN_OF_LITOSHIS), 8, BWConstants.ROUNDING_MODE)
                    ).replace(",", "")
                }
            }
            if (nodeConfig.enabled && nodeConfig.url.isNotBlank()) {
                isCheckingNode = true
                nodeStatus = Wwc3StakingNodeClient.queryExternalNode(nodeConfig)
                isCheckingNode = false
            }
            isLoading = false
        }
    }

    LaunchedEffect(balanceState.currentBlockHeight, mainState.ltcBalance, mainState.transactionItems.size) {
        refreshAll()
    }

    val effectiveHeight = maxOf(
        balanceState.currentBlockHeight.toLong(),
        mainState.ltcStats.currentBlockHeight.toLong(),
        explorerStats?.blockCount ?: 0L
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Wwc3HeaderBar(
            title = "STAKE",
            highlightedWord = "WW3",
            isDarkMode = isDarkMode,
            onBack = onBack,
            trailing = {
                IconButton(onClick = refreshAll) {
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = accent, strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Actualizează UTXO", tint = accent)
                    }
                }
            }
        )

        // Hero Staking Balance Card
        val heroBg = if (isDarkMode) {
            Brush.linearGradient(
                colors = listOf(Color(0xFF142824), Color(0xFF161B26), Color(0xFF241B3B)),
                start = Offset.Zero,
                end = Offset(900f, 550f)
            )
        } else {
            Brush.linearGradient(
                colors = listOf(Color(0xFFECFDF5), Color(0xFFFFFFFF), Color(0xFFF3E8FF))
            )
        }
        val heroBorder = Brush.linearGradient(colors = listOf(accent, Color(0xFF38BDF8), ww3Purple))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(heroBg)
                .border(1.5.dp, heroBorder, RoundedCornerShape(20.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "BALANȚĂ ELIGIBILĂ STAKE",
                    fontFamily = IBMPlexSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    letterSpacing = 1.sp,
                    color = secondaryText
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(accent.copy(alpha = 0.16f))
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Rounded.Bolt, contentDescription = null, tint = accent, modifier = Modifier.size(13.dp))
                    Text(
                        text = "${stakingSummary.eligibleCount} UTXO mature",
                        fontFamily = IBMPlexSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = accent
                    )
                }
            }

            val eligibleCoins = BigDecimal(stakingSummary.eligibleSat)
                .divide(BigDecimal(ONE_LITECOIN_OF_LITOSHIS), 8, BWConstants.ROUNDING_MODE)
            Text(
                text = "${formatWwc3Coins(eligibleCoins)} WW3",
                fontFamily = IBMPlexSans,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                color = primaryText
            )

            HorizontalDivider(color = ww3Border(isDarkMode))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                val maturingCoins = BigDecimal(stakingSummary.maturingSat + stakingSummary.unconfirmedSat)
                    .divide(BigDecimal(ONE_LITECOIN_OF_LITOSHIS), 8, BWConstants.ROUNDING_MODE)
                Column(modifier = Modifier.weight(1f)) {
                    Text("ÎN MATURARE", fontFamily = IBMPlexSans, fontSize = 10.sp, color = secondaryText)
                    Text(
                        text = "${formatWwc3Coins(maturingCoins)} WW3",
                        fontFamily = IBMPlexSans,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = if (stakingSummary.maturingSat + stakingSummary.unconfirmedSat > 0L) ww3Amber else primaryText
                    )
                    if (stakingSummary.shortestRemainingSec > 0L) {
                        Text(
                            text = "Deblocare în ~${Wwc3StakingCalculator.formatDurationCompact(stakingSummary.shortestRemainingSec)}",
                            fontFamily = IBMPlexSans,
                            fontSize = 10.sp,
                            color = secondaryText
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                    val rewardCoins = BigDecimal(stakingSummary.blockRewardSat)
                        .divide(BigDecimal(ONE_LITECOIN_OF_LITOSHIS), 8, BWConstants.ROUNDING_MODE)
                    Text("RECOMPENSĂ PoS / BLOC", fontFamily = IBMPlexSans, fontSize = 10.sp, color = secondaryText)
                    Text(
                        text = "${formatWwc3Coins(rewardCoins)} WW3",
                        fontFamily = IBMPlexSans,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = accent
                    )
                    val diffLabel = explorerStats?.posDifficulty?.takeIf { it.isNotBlank() }?.let { "PoS Diff: $it" }
                        ?: if (effectiveHeight > 0L) "Bloc #$effectiveHeight" else "Sincronizare SPV"
                    Text(diffLabel, fontFamily = IBMPlexSans, fontSize = 10.sp, color = secondaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        // Honest Protocol Info Pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(ww3Surface(isDarkMode))
                .border(1.dp, ww3Border(isDarkMode), RoundedCornerShape(14.dp))
                .padding(12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(18.dp))
            Text(
                text = "WWC3 PoS cere minimum 1440 confirmări (72h) per UTXO. Poți pregăti loturi UTXO on-chain aici sau monitoriza nodul tău full wayawolfcoind.",
                fontFamily = IBMPlexSans,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = secondaryText
            )
        }

        // UTXO Stake Split / Preparation Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(ww3Surface(isDarkMode))
                .border(1.dp, ww3Border(isDarkMode), RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Layers, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                Text(
                    text = "Pregătire loturi UTXO pentru Staking",
                    fontFamily = IBMPlexSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = primaryText
                )
            }

            Text(
                text = "Împarte sau consolidează monedele în portofelul tău propriu (își resetează vechimea UTXO la confirmare).",
                fontFamily = IBMPlexSans,
                fontSize = 11.sp,
                color = secondaryText
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    1 to "1 (Consolidare)",
                    2 to "2 loturi",
                    4 to "4 loturi",
                    8 to "8 loturi"
                ).forEach { (countOption, label) ->
                    val selected = splitCount == countOption
                    FilterChip(
                        selected = selected,
                        onClick = {
                            splitCount = countOption
                            splitError = null
                        },
                        label = { Text(label, fontFamily = IBMPlexSans, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = accent.copy(alpha = 0.2f),
                            selectedLabelColor = accent,
                            containerColor = if (isDarkMode) ww3SurfaceDarkAlt else Color(0xFFF1F5F9),
                            labelColor = secondaryText
                        )
                    )
                }
            }

            OutlinedTextField(
                value = splitAmountText,
                onValueChange = {
                    splitAmountText = it
                    splitError = null
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Sumă totală (WW3)", fontSize = 12.sp) },
                placeholder = { Text("ex. 100", fontSize = 12.sp) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                trailingIcon = {
                    Text(
                        text = "MAX",
                        fontFamily = IBMPlexSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = accent,
                        modifier = Modifier
                            .clickable {
                                val safeMax = (maxSpendableSat - maxOf(50_000L, splitCount * 40_000L)).coerceAtLeast(0L)
                                splitAmountText = formatWwc3Coins(
                                    BigDecimal(safeMax).divide(BigDecimal(ONE_LITECOIN_OF_LITOSHIS), 8, BWConstants.ROUNDING_MODE)
                                ).replace(",", "")
                                splitError = null
                            }
                            .padding(horizontal = 10.dp)
                    )
                },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accent,
                    unfocusedBorderColor = ww3Border(isDarkMode),
                    focusedTextColor = primaryText,
                    unfocusedTextColor = primaryText
                )
            )

            val parsedInputSat = runCatching {
                splitAmountText.trim().replace(",", ".")
                    .toBigDecimalOrNull()
                    ?.multiply(BigDecimal(ONE_LITECOIN_OF_LITOSHIS))
                    ?.toLong() ?: 0L
            }.getOrDefault(0L)

            val previewAmounts = Wwc3StakingCalculator.buildSplitAmounts(parsedInputSat, splitCount, minOutputSat)
            if (previewAmounts != null) {
                val perChunkCoins = BigDecimal(previewAmounts.last())
                    .divide(BigDecimal(ONE_LITECOIN_OF_LITOSHIS), 6, BWConstants.ROUNDING_MODE)
                Text(
                    text = "Rezultat: $splitCount × ~${formatWwc3Coins(perChunkCoins)} WW3 către adresele tale din portofel.",
                    fontFamily = IBMPlexSans,
                    fontSize = 11.sp,
                    color = accent
                )
            }

            if (!splitError.isNullOrBlank()) {
                Text(
                    text = splitError.orEmpty(),
                    fontFamily = IBMPlexSans,
                    fontSize = 12.sp,
                    color = ww3Red
                )
            }

            Button(
                onClick = {
                    splitError = null
                    if (parsedInputSat <= 0L) {
                        splitError = "Introdu o sumă validă în WW3."
                        return@Button
                    }
                    val amounts = Wwc3StakingCalculator.buildSplitAmounts(parsedInputSat, splitCount, minOutputSat)
                    if (amounts == null) {
                        splitError = "Suma este prea mică pentru a fi împărțită în $splitCount loturi."
                        return@Button
                    }
                    scope.launch {
                        isPreparingSplit = true
                        val serialized = withContext(Dispatchers.IO) {
                            val wm = BRWalletManager.getInstance()
                            val pool = wm.walletAddresses?.filter { it.isNotBlank() }.orEmpty()
                            val fallbackAddr = receiveAddress.ifBlank { BRWalletManager.getReceiveAddress().orEmpty() }
                            if (fallbackAddr.isBlank() && pool.isEmpty()) return@withContext null
                            val outAddresses = Array(splitCount) { idx ->
                                pool.getOrNull(idx) ?: fallbackAddr
                            }
                            wm.tryStakeSplitTransaction(outAddresses, amounts)
                        }
                        isPreparingSplit = false
                        if (serialized == null) {
                            splitError = "Fonduri insuficiente sau rețeaua necesită sincronizare pentru taxa tranzacției."
                        } else {
                            pendingSplitPayload = parsedInputSat to serialized
                        }
                    }
                },
                enabled = !isPreparingSplit && maxSpendableSat > 0L,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color(0xFF0A140F)),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (isPreparingSplit) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color(0xFF0A140F), strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = if (splitCount == 1) "Consolidează UTXO (On-Chain)" else "Împarte în $splitCount loturi Stake",
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Optional Full Node / Staking Pool RPC Connector
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(ww3Surface(isDarkMode))
                .border(1.dp, ww3Border(isDarkMode), RoundedCornerShape(16.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expandNodeConfig = !expandNodeConfig },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Hub, contentDescription = null, tint = ww3Purple, modifier = Modifier.size(18.dp))
                    Column {
                        Text(
                            text = "Monitor Nod Full (wayawolfcoind) / Pool",
                            fontFamily = IBMPlexSans,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = primaryText
                        )
                        Text(
                            text = nodeStatus?.statusMessage?.takeIf { it.isNotBlank() }
                                ?: if (nodeConfig.enabled) nodeConfig.url else "Opțional: conectare RPC getstakinginfo",
                            fontFamily = IBMPlexSans,
                            fontSize = 11.sp,
                            color = secondaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Switch(
                    checked = nodeConfig.enabled,
                    onCheckedChange = { enabled ->
                        nodeConfig = nodeConfig.copy(enabled = enabled)
                        Wwc3StakingNodeClient.saveConfig(context, nodeConfig)
                        if (enabled) expandNodeConfig = true
                    },
                    colors = SwitchDefaults.colors(checkedTrackColor = accent, checkedThumbColor = Color(0xFF0A140F))
                )
            }

            AnimatedVisibility(visible = expandNodeConfig) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = nodeConfig.url,
                        onValueChange = { nodeConfig = nodeConfig.copy(url = it) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("URL Nod RPC / API (ex. http://192.168.1.10:9951)", fontSize = 11.sp) },
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = accent,
                            unfocusedBorderColor = ww3Border(isDarkMode),
                            focusedTextColor = primaryText,
                            unfocusedTextColor = primaryText
                        )
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = nodeConfig.rpcUser,
                            onValueChange = { nodeConfig = nodeConfig.copy(rpcUser = it) },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            label = { Text("RPC User", fontSize = 11.sp) },
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = accent,
                                unfocusedBorderColor = ww3Border(isDarkMode),
                                focusedTextColor = primaryText,
                                unfocusedTextColor = primaryText
                            )
                        )
                        OutlinedTextField(
                            value = nodeConfig.rpcPassword,
                            onValueChange = { nodeConfig = nodeConfig.copy(rpcPassword = it) },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            label = { Text("RPC Parolă", fontSize = 11.sp) },
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = accent,
                                unfocusedBorderColor = ww3Border(isDarkMode),
                                focusedTextColor = primaryText,
                                unfocusedTextColor = primaryText
                            )
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            Wwc3StakingNodeClient.saveConfig(context, nodeConfig.copy(enabled = true))
                            nodeConfig = nodeConfig.copy(enabled = true)
                            scope.launch {
                                isCheckingNode = true
                                nodeStatus = Wwc3StakingNodeClient.queryExternalNode(nodeConfig)
                                isCheckingNode = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (isCheckingNode) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = accent, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        Text("Salvează & Verifică nodul (`getstakinginfo`)", color = accent, fontSize = 12.sp)
                    }
                    nodeStatus?.let { st ->
                        if (st.connected) {
                            Text(
                                text = "Staking: ${if (st.stakingActive) "ACTIV" else "AȘTEPTARE"} · Weight: ${st.weight} · NetWeight: ${st.netStakeWeight}",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                color = if (st.stakingActive) accent else ww3Amber
                            )
                        }
                    }
                }
            }
        }

        // UTXO List Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "POZIȚII UTXO (${stakingSummary.utxos.size})",
                fontFamily = IBMPlexSans,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                letterSpacing = 0.8.sp,
                color = secondaryText
            )
            Text(
                text = "Prag PoS: ≥1440 conf și 72h",
                fontFamily = IBMPlexSans,
                fontSize = 11.sp,
                color = secondaryText
            )
        }

        if (stakingSummary.utxos.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(ww3Surface(isDarkMode))
                    .border(1.dp, ww3Border(isDarkMode), RoundedCornerShape(16.dp))
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Nu există încă UTXO-uri disponibile",
                    fontFamily = IBMPlexSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = primaryText
                )
                Text(
                    text = "Primește WW3 pe adresa ta pentru a monitoriza maturitatea de staking.",
                    fontFamily = IBMPlexSans,
                    fontSize = 12.sp,
                    color = secondaryText
                )
            }
        } else {
            stakingSummary.utxos.forEach { utxo ->
                Wwc3UtxoStakeCard(
                    utxo = utxo,
                    isDarkMode = isDarkMode,
                    onCopyTx = {
                        BRClipboardManager.putClipboard(context, utxo.txId)
                        Toast.makeText(context, "TXID copiat", Toast.LENGTH_SHORT).show()
                    },
                    onOpenExplorer = {
                        openExternalUrl(context, "$WWC3_EXPLORER_URL/tx/${utxo.txId}")
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
    }

    // PIN / Biometric Authorization Modal before signing & broadcasting split UTXO transaction
    pendingSplitPayload?.let { (totalSat, serializedTx) ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val enteredDigits = remember { mutableStateListOf<Int>() }
        var authError by remember { mutableStateOf<String?>(null) }
        val expectedPin = remember { BRKeyStore.getPinCode(context) }
        val targetPinLen = remember(expectedPin) {
            expectedPin.length.takeIf { it == 4 || it == 6 } ?: BWConstants.BW_PIN_LENGTH
        }
        val canBiometric = remember {
            BiometricAuthHelper.isBiometricAvailable(context) && BRSharedPrefs.getUseFingerprint(context)
        }

        val executePublish: () -> Unit = {
            scope.launch {
                val ok = withContext(Dispatchers.IO) {
                    runCatching {
                        val targetAddr = receiveAddress.ifBlank { BRWalletManager.getReceiveAddress().orEmpty() }
                        val txItem = TransactionItem(
                            targetAddr,
                            null,
                            serializedTx,
                            totalSat,
                            0L,
                            null,
                            false,
                            "WW3 Stake UTXO ($splitCount)"
                        )
                        PostAuth.getInstance().setTransactionItem(txItem)
                        PostAuth.getInstance().onPublishTxAuth(context, false)
                        true
                    }.getOrDefault(false)
                }
                pendingSplitPayload = null
                if (ok) {
                    SpvTerminalLogBridge.appendAppLog("STAKE", "Tranzacție pregătire $splitCount loturi UTXO trimisă.")
                    Toast.makeText(context, "Tranzacție UTXO Stake trimisă!", Toast.LENGTH_LONG).show()
                    onRefreshWallet()
                    refreshAll()
                } else {
                    splitError = "Autentificarea sau trimiterea a eșuat. Reîncearcă."
                }
            }
        }

        ModalBottomSheet(
            onDismissRequest = { pendingSplitPayload = null },
            sheetState = sheetState,
            containerColor = ww3Surface(isDarkMode)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(Icons.Rounded.Lock, contentDescription = null, tint = accent, modifier = Modifier.size(28.dp))
                Text(
                    text = "Confirmă pregătirea UTXO Stake",
                    fontFamily = IBMPlexSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = primaryText
                )
                Text(
                    text = "Introdu codul PIN ($targetPinLen cifre) sau confirmă cu amprenta.",
                    fontFamily = IBMPlexSans,
                    fontSize = 12.sp,
                    color = secondaryText
                )
                if (!authError.isNullOrBlank()) {
                    Text(authError.orEmpty(), fontFamily = IBMPlexSans, fontSize = 12.sp, color = ww3Red)
                }
                PasscodeIndicator(
                    passcode = List(targetPinLen) { idx -> enteredDigits.getOrNull(idx) ?: -1 },
                    modifier = Modifier.padding(vertical = 8.dp)
                )
                PasscodeKeypad(showBiometric = canBiometric) { keypadEvent ->
                    when (keypadEvent) {
                        PasscodeKeypadEvent.OnDelete -> {
                            if (enteredDigits.isNotEmpty()) enteredDigits.removeAt(enteredDigits.lastIndex)
                            authError = null
                        }
                        PasscodeKeypadEvent.OnBiometric -> {
                            BiometricAuthHelper.authenticate(
                                context = context,
                                title = "Confirmă UTXO Stake WW3",
                                subtitle = "Scanează amprenta pentru a semna tranzacția",
                                onSuccess = executePublish,
                                onError = { msg -> if (msg.isNotBlank()) authError = msg }
                            )
                        }
                        is PasscodeKeypadEvent.OnPressed -> {
                            if (enteredDigits.size < targetPinLen) {
                                enteredDigits.add(keypadEvent.digit)
                            }
                            if (enteredDigits.size >= targetPinLen) {
                                val entered = enteredDigits.joinToString("")
                                if (entered == expectedPin) {
                                    executePublish()
                                } else {
                                    enteredDigits.clear()
                                    authError = "Cod PIN incorect"
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun Wwc3UtxoStakeCard(
    utxo: Wwc3StakeUtxo,
    isDarkMode: Boolean,
    onCopyTx: () -> Unit,
    onOpenExplorer: () -> Unit
) {
    val primaryText = wwc3PrimaryText(isDarkMode)
    val secondaryText = wwc3SecondaryText(isDarkMode)
    val accent = if (isDarkMode) ww3Emerald else ww3EmeraldDark
    val statusColor = when {
        utxo.isEligible -> accent
        utxo.isConfirmed -> ww3Amber
        else -> Color(0xFF38BDF8)
    }
    val statusLabel = when {
        utxo.isEligible -> "MATUR · ELIGIBIL"
        utxo.isConfirmed -> "MATURARE · ~${Wwc3StakingCalculator.formatDurationCompact(utxo.remainingSeconds)}"
        else -> "NECONFIRMAT"
    }

    val coins = BigDecimal(utxo.amountSat)
        .divide(BigDecimal(ONE_LITECOIN_OF_LITOSHIS), 8, BWConstants.ROUNDING_MODE)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(ww3Surface(isDarkMode))
            .border(1.dp, ww3Border(isDarkMode), RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${formatWwc3Coins(coins)} WW3",
                fontFamily = IBMPlexSans,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = primaryText
            )
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(statusColor.copy(alpha = 0.14f))
                    .padding(horizontal = 8.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (utxo.isEligible) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = statusColor, modifier = Modifier.size(12.dp))
                }
                Text(
                    text = statusLabel,
                    fontFamily = IBMPlexSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = statusColor
                )
            }
        }

        LinearProgressIndicator(
            progress = { utxo.progressFraction },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(CircleShape),
            color = statusColor,
            trackColor = ww3Border(isDarkMode)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val ageText = when {
                utxo.isEligible -> "≥72h"
                utxo.isConfirmed && utxo.ageSeconds > 0L ->
                    "${Wwc3StakingCalculator.formatDurationCompact(utxo.ageSeconds)}/72h"
                else -> "0m/72h"
            }
            Text(
                text = "${shortWwc3Address(utxo.address)} · ${utxo.confirmations} conf · $ageText",
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                color = secondaryText,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(onClick = onCopyTx, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = "Copiază TXID", tint = secondaryText, modifier = Modifier.size(15.dp))
                }
                IconButton(onClick = onOpenExplorer, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = "Explorer", tint = accent, modifier = Modifier.size(15.dp))
                }
            }
        }
    }
}

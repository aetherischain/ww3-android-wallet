package com.brainwallet.ui.screens.ww3

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.CallMade
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brainwallet.BuildConfig
import com.brainwallet.R
import com.brainwallet.constants.BWConstants
import com.brainwallet.data.model.CurrencyEntity
import com.brainwallet.data.model.GlobalCurrency
import com.brainwallet.data.model.Language
import com.brainwallet.presenter.entities.TxItem
import com.brainwallet.tools.manager.BRClipboardManager
import com.brainwallet.tools.manager.BRSharedPrefs
import com.brainwallet.tools.manager.FeeManager
import com.brainwallet.tools.manager.GitHubUpdateManager
import com.brainwallet.tools.manager.GitHubUpdateState
import com.brainwallet.tools.util.BRExchange.ONE_LITECOIN_OF_LITOSHIS
import com.brainwallet.tools.util.TrustedNode
import com.brainwallet.tools.util.Wwc3StakingCalculator
import com.brainwallet.ui.bentosections.balancebento.BalanceBentoState
import com.brainwallet.ui.bentosections.transactionbento.subscreens.TransactionDetail
import com.brainwallet.ui.screens.main.MainScreenState
import com.brainwallet.ui.screens.settings.SettingsEvent
import com.brainwallet.ui.screens.settings.SettingsState
import com.brainwallet.ui.screens.settings.settingsrows.SetTrustedNodeSheet
import com.brainwallet.ui.theme.IBMPlexSans
import com.brainwallet.ui.theme.ww3Amber
import com.brainwallet.ui.theme.ww3BgDark
import com.brainwallet.ui.theme.ww3BgLight
import com.brainwallet.ui.theme.ww3BorderDark
import com.brainwallet.ui.theme.ww3BorderLight
import com.brainwallet.ui.theme.ww3Emerald
import com.brainwallet.ui.theme.ww3EmeraldDark
import com.brainwallet.ui.theme.ww3Purple
import com.brainwallet.ui.theme.ww3Red
import com.brainwallet.ui.theme.ww3SurfaceDark
import com.brainwallet.ui.theme.ww3SurfaceDarkAlt
import com.brainwallet.ui.theme.ww3SurfaceLight
import com.brainwallet.ui.theme.ww3TextMuted
import com.brainwallet.ui.theme.ww3TextPrimary
import com.brainwallet.wallet.BRWalletManager
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class Wwc3Tab {
    HOME,
    WALLET,
    STAKE,
    MARKET,
    SETTINGS
}

private enum class HistoryDirectionFilter {
    ALL,
    RECEIVED,
    SENT
}

internal const val WWC3_EXPLORER_URL = "http://5.189.147.158:3030"
private const val WWC3_GITHUB_RELEASES_URL = GitHubUpdateManager.REPO_WEB_URL
private const val WWC3_QUTRADE_URL = "https://qutrade.io"
private const val WWC3_CRATEX_URL = "https://cratex.io"

@Composable
internal fun ww3Surface(isDarkMode: Boolean): Color =
    if (isDarkMode) ww3SurfaceDark else ww3SurfaceLight

@Composable
internal fun ww3Border(isDarkMode: Boolean): Color =
    if (isDarkMode) ww3BorderDark else ww3BorderLight

@Composable
internal fun wwc3PrimaryText(isDarkMode: Boolean): Color =
    if (isDarkMode) ww3TextPrimary else Color(0xFF0E1117)

@Composable
internal fun wwc3SecondaryText(isDarkMode: Boolean): Color =
    if (isDarkMode) ww3TextMuted else Color(0xFF64748B)

fun formatWwc3Coins(coins: BigDecimal): String {
    val symbols = DecimalFormatSymbols(Locale.US)
    val df = DecimalFormat("#,##0.00######", symbols)
    return df.format(coins)
}

fun shortWwc3Address(address: String?): String {
    val clean = address.orEmpty().trim()
    return when {
        clean.isBlank() -> "Se generează adresa..."
        clean.length <= 16 -> clean
        else -> "${clean.take(8)}...${clean.takeLast(6)}"
    }
}

internal fun openExternalUrl(context: Context, url: String) {
    runCatching {
        CustomTabsIntent.Builder().build().launchUrl(context, Uri.parse(url))
    }.onFailure {
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }.onFailure {
            Toast.makeText(context, url, Toast.LENGTH_SHORT).show()
        }
    }
}

@Composable
fun Wwc3HomeDashboard(
    mainState: MainScreenState,
    balanceState: BalanceBentoState,
    isDarkMode: Boolean,
    receiveAddress: String,
    onMenuClick: () -> Unit,
    onSendClick: () -> Unit,
    onReceiveClick: () -> Unit,
    onBuyClick: () -> Unit,
    onSwapClick: () -> Unit,
    onViewAllHistoryClick: () -> Unit,
    onOpenNodesClick: () -> Unit,
    onOpenTerminalClick: () -> Unit = onOpenNodesClick,
    onOpenStakeClick: () -> Unit = {},
    onTxClick: (TxItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    var hideBalance by remember { mutableStateOf(false) }
    val primaryText = wwc3PrimaryText(isDarkMode)
    val secondaryText = wwc3SecondaryText(isDarkMode)
    val accent = if (isDarkMode) ww3Emerald else ww3EmeraldDark
    val latestHeight = maxOf(balanceState.currentBlockHeight, mainState.ltcStats.currentBlockHeight)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Header: Menu | WALLET WW3 | Wallet Icon
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onMenuClick) {
                Icon(
                    imageVector = Icons.Rounded.Menu,
                    contentDescription = "Menu",
                    tint = primaryText
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.ww3_logo),
                    contentDescription = "WW3 Logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .border(1.dp, accent.copy(alpha = 0.7f), CircleShape)
                )
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = primaryText, fontWeight = FontWeight.Bold)) {
                            append("WALLET ")
                        }
                        withStyle(SpanStyle(color = accent, fontWeight = FontWeight.Bold)) {
                            append("WW3")
                        }
                    },
                    fontFamily = IBMPlexSans,
                    fontSize = 18.sp,
                    letterSpacing = 1.sp
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(ww3Surface(isDarkMode))
                        .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenTerminalClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Terminal,
                        contentDescription = "Terminal SPV",
                        tint = Color(0xFF38BDF8),
                        modifier = Modifier.size(19.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(ww3Surface(isDarkMode))
                        .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                        .clickable(onClick = onReceiveClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AccountBalanceWallet,
                        contentDescription = "Primește WW3",
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // TOTAL BALANCE Hero Card (Green -> Purple Gradient Border & Glow)
        val heroBackground = if (isDarkMode) {
            Brush.linearGradient(
                colors = listOf(
                    Color(0xFF132823),
                    Color(0xFF161B26),
                    Color(0xFF231A38)
                ),
                start = Offset.Zero,
                end = Offset(900f, 600f)
            )
        } else {
            Brush.linearGradient(
                colors = listOf(
                    Color(0xFFECFDF5),
                    Color(0xFFFFFFFF),
                    Color(0xFFF3E8FF)
                )
            )
        }

        val heroBorder = Brush.linearGradient(
            colors = listOf(accent, Color(0xFF38BDF8), ww3Purple),
            start = Offset.Zero,
            end = Offset(900f, 500f)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(heroBackground)
                .border(1.5.dp, heroBorder, RoundedCornerShape(20.dp))
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.size(24.dp))
                    Text(
                        text = "TOTAL BALANCE",
                        fontFamily = IBMPlexSans,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        letterSpacing = 1.4.sp,
                        color = secondaryText
                    )
                    Icon(
                        imageVector = if (hideBalance) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                        contentDescription = "Ascunde / Afișează sold",
                        tint = secondaryText,
                        modifier = Modifier
                            .size(20.dp)
                            .clickable { hideBalance = !hideBalance }
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = if (hideBalance) "••••••" else formatWwc3Coins(mainState.litoshiBalance),
                    fontFamily = IBMPlexSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 36.sp,
                    color = primaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "WW3" + if (mainState.selectedCurrency.rate > 0f && !hideBalance) {
                        "  ·  ≈ ${mainState.selectedCurrency.symbol}${mainState.fiatBalanceFormatted} ${mainState.selectedCurrency.code}"
                    } else {
                        ""
                    },
                    fontFamily = IBMPlexSans,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = secondaryText
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Real SPV Status Pill
                val syncPercent = (balanceState.syncProgress * 100f).coerceIn(0f, 100f).toInt()
                val statusText = when {
                    !mainState.isInternetReachable -> "Offline · Lipsă conexiune internet"
                    balanceState.brainwalletIsSyncing && balanceState.currentBlockHeight > 0 ->
                        "Sincronizare SPV $syncPercent% · Bloc #${balanceState.currentBlockHeight}"
                    balanceState.brainwalletIsSyncing && latestHeight > 0 ->
                        "Conectare SPV (9952) · Explorer Bloc #$latestHeight"
                    balanceState.brainwalletIsSyncing ->
                        "Conectare SPV WWC3 (9952)..."
                    else -> "SPV Sincronizat · Bloc #$latestHeight"
                }
                val dotColor = when {
                    !mainState.isInternetReachable -> ww3Red
                    balanceState.brainwalletIsSyncing -> ww3Amber
                    else -> accent
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isDarkMode) Color.Black.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.7f)
                        )
                        .clickable(onClick = onOpenNodesClick)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                        Text(
                            text = statusText,
                            fontFamily = IBMPlexSans,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.sp,
                            color = primaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (balanceState.brainwalletIsSyncing && balanceState.syncProgress > 0f && balanceState.syncProgress < 1f) {
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { balanceState.syncProgress.coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp)
                                .clip(CircleShape),
                            color = accent,
                            trackColor = ww3Border(isDarkMode),
                        )
                    }
                }
            }
        }

        // LAST 24H PERFORMANCE Sparkline
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "LAST 24H PERFORMANCE",
                    fontFamily = IBMPlexSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    letterSpacing = 0.8.sp,
                    color = secondaryText
                )
                Text(
                    text = if (latestHeight > 0) "Bloc #$latestHeight" else "WWC3 Mainnet",
                    fontFamily = IBMPlexSans,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp,
                    color = accent
                )
            }

            Wwc3SparklineChart(
                transactions = mainState.transactionItems,
                isDarkMode = isDarkMode,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(78.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(ww3Surface(isDarkMode).copy(alpha = 0.55f))
                    .border(1.dp, ww3Border(isDarkMode).copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 8.dp, vertical = 10.dp)
            )
        }

        // QUICK ACTIONS
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "QUICK ACTIONS",
                fontFamily = IBMPlexSans,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                letterSpacing = 0.8.sp,
                color = secondaryText
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionTile(
                    label = "Trimite",
                    icon = Icons.AutoMirrored.Rounded.CallMade,
                    tint = accent,
                    isDarkMode = isDarkMode,
                    onClick = onSendClick,
                    modifier = Modifier.weight(1f)
                )
                QuickActionTile(
                    label = "Primește",
                    icon = Icons.Rounded.ArrowDownward,
                    tint = accent,
                    isDarkMode = isDarkMode,
                    onClick = onReceiveClick,
                    modifier = Modifier.weight(1f)
                )
                QuickActionTile(
                    label = "Cumpără",
                    icon = Icons.Outlined.ShoppingCart,
                    tint = secondaryText,
                    isDarkMode = isDarkMode,
                    onClick = onBuyClick,
                    modifier = Modifier.weight(1f)
                )
                QuickActionTile(
                    label = "Schimbă",
                    icon = Icons.Rounded.SwapHoriz,
                    tint = accent,
                    isDarkMode = isDarkMode,
                    onClick = onSwapClick,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Compact Staking Banner
        val rewardPreview = remember(latestHeight) {
            val sat = Wwc3StakingCalculator.posBlockRewardSatoshis(maxOf(latestHeight.toLong() + 1L, 1L))
            formatWwc3Coins(BigDecimal(sat).divide(BigDecimal(ONE_LITECOIN_OF_LITOSHIS), 6, BWConstants.ROUNDING_MODE))
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(ww3Surface(isDarkMode))
                .border(1.dp, ww3Purple.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                .clickable(onClick = onOpenStakeClick)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(ww3Purple.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Bolt, contentDescription = null, tint = ww3Purple, modifier = Modifier.size(20.dp))
                }
                Column {
                    Text(
                        text = "Stake WW3 (PoS 1440 blocuri)",
                        fontFamily = IBMPlexSans,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = primaryText
                    )
                    Text(
                        text = "Recompensă bloc: $rewardPreview WW3 · Loturi UTXO",
                        fontFamily = IBMPlexSans,
                        fontSize = 11.sp,
                        color = secondaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Text(
                text = "Deschide →",
                fontFamily = IBMPlexSans,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = accent
            )
        }

        // RECENT TRANSACTIONS
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "RECENT TRANSACTIONS",
                    fontFamily = IBMPlexSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    letterSpacing = 0.8.sp,
                    color = secondaryText
                )
                Text(
                    text = "Vezi tot",
                    fontFamily = IBMPlexSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = accent,
                    modifier = Modifier.clickable(onClick = onViewAllHistoryClick)
                )
            }

            if (mainState.transactionItems.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(ww3Surface(isDarkMode))
                        .border(1.dp, ww3Border(isDarkMode), RoundedCornerShape(16.dp))
                        .clickable(onClick = onReceiveClick)
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Nicio tranzacție încă",
                        fontFamily = IBMPlexSans,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = primaryText
                    )
                    Text(
                        text = "Adresa ta: ${shortWwc3Address(receiveAddress)}",
                        fontFamily = IBMPlexSans,
                        fontSize = 12.sp,
                        color = secondaryText
                    )
                }
            } else {
                mainState.transactionItems.take(4).forEach { tx ->
                    Wwc3TransactionCard(
                        txItem = tx,
                        currentBlockHeight = latestHeight,
                        isDarkMode = isDarkMode,
                        onClick = { onTxClick(tx) }
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    label: String,
    icon: ImageVector,
    tint: Color,
    isDarkMode: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(ww3Surface(isDarkMode))
                .border(1.dp, ww3Border(isDarkMode), RoundedCornerShape(16.dp))
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(24.dp)
            )
        }
        Text(
            text = label,
            fontFamily = IBMPlexSans,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            color = wwc3PrimaryText(isDarkMode),
            maxLines = 1
        )
    }
}

@Composable
private fun Wwc3SparklineChart(
    transactions: List<TxItem>,
    isDarkMode: Boolean,
    modifier: Modifier = Modifier
) {
    val points = remember(transactions) {
        if (transactions.size >= 3) {
            transactions.take(12).reversed().map { tx ->
                (tx.balanceAfterTx.toFloat() / ONE_LITECOIN_OF_LITOSHIS.toFloat()).coerceAtLeast(0f)
            }
        } else {
            listOf(0.32f, 0.28f, 0.44f, 0.36f, 0.54f, 0.58f, 0.48f, 0.78f, 0.65f, 0.85f, 0.72f)
        }
    }

    Canvas(modifier = modifier) {
        if (points.size < 2) return@Canvas
        val minVal = points.minOrNull() ?: 0f
        val maxVal = points.maxOrNull() ?: 1f
        val span = (maxVal - minVal).takeIf { it > 0.0001f } ?: 1f

        val stepX = size.width / (points.size - 1)
        val coords = points.mapIndexed { idx, v ->
            val norm = (v - minVal) / span
            Offset(
                x = idx * stepX,
                y = size.height - (norm * size.height * 0.78f) - size.height * 0.12f
            )
        }

        val linePath = Path().apply {
            moveTo(coords.first().x, coords.first().y)
            for (i in 0 until coords.lastIndex) {
                val p0 = coords[i]
                val p1 = coords[i + 1]
                val cx = (p0.x + p1.x) / 2f
                cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
            }
        }

        val fillPath = Path().apply {
            addPath(linePath)
            lineTo(coords.last().x, size.height)
            lineTo(coords.first().x, size.height)
            close()
        }

        val accent = if (isDarkMode) ww3Emerald else ww3EmeraldDark
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    accent.copy(alpha = 0.22f),
                    ww3Purple.copy(alpha = 0.08f),
                    Color.Transparent
                )
            )
        )

        drawPath(
            path = linePath,
            brush = Brush.horizontalGradient(
                colors = listOf(ww3Purple, Color(0xFF38BDF8), accent)
            ),
            style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
fun Wwc3TransactionCard(
    txItem: TxItem,
    currentBlockHeight: Int,
    isDarkMode: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val wasSent = (txItem.received - txItem.sent) < 0
    val deltaSats = BigDecimal(txItem.received - txItem.sent).abs()
    val deltaCoins = deltaSats.divide(BigDecimal(ONE_LITECOIN_OF_LITOSHIS), 8, BWConstants.ROUNDING_MODE)
    val amountLabel = (if (wasSent) "-" else "+") + formatWwc3Coins(deltaCoins) + " WW3"

    val isConfirmed = txItem.blockHeight in 1 until Int.MAX_VALUE &&
        (currentBlockHeight <= 0 || (currentBlockHeight - txItem.blockHeight + 1) >= 2)

    val formattedDate = remember(txItem.timeStamp) {
        if (txItem.timeStamp <= 0L) "Neconfirmată"
        else SimpleDateFormat("dd MMM · HH:mm", Locale.getDefault()).format(Date(txItem.timeStamp * 1000L))
    }

    val rawAddress = if (wasSent) txItem.to?.firstOrNull() else txItem.from?.firstOrNull() ?: txItem.to?.firstOrNull()
    val directionTitle = if (wasSent) "Trimis" else "Primit"
    val primaryText = wwc3PrimaryText(isDarkMode)
    val secondaryText = wwc3SecondaryText(isDarkMode)
    val accent = if (isDarkMode) ww3Emerald else ww3EmeraldDark

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(ww3Surface(isDarkMode))
            .border(1.dp, ww3Border(isDarkMode), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val iconColor = if (wasSent) ww3Red else accent
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(iconColor.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (wasSent) Icons.Rounded.ArrowUpward else Icons.Rounded.ArrowDownward,
                contentDescription = directionTitle,
                tint = iconColor,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = directionTitle,
                fontFamily = IBMPlexSans,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = primaryText
            )
            Text(
                text = "$formattedDate · ${shortWwc3Address(rawAddress)}",
                fontFamily = IBMPlexSans,
                fontSize = 12.sp,
                color = secondaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = amountLabel,
                fontFamily = IBMPlexSans,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = if (wasSent) primaryText else accent
            )
            Text(
                text = if (isConfirmed) "Finalizat" else "În așteptare",
                fontFamily = IBMPlexSans,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                color = if (isConfirmed) accent else ww3Amber
            )
        }
    }
}

@Composable
fun Wwc3HeaderBar(
    title: String,
    highlightedWord: String? = null,
    isDarkMode: Boolean,
    onBack: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    val primaryText = wwc3PrimaryText(isDarkMode)
    val accent = if (isDarkMode) ww3Emerald else ww3EmeraldDark

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Înapoi",
                    tint = primaryText
                )
            }
        } else {
            Spacer(modifier = Modifier.size(48.dp))
        }

        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = primaryText, fontWeight = FontWeight.Bold)) {
                        append(title)
                    }
                    if (!highlightedWord.isNullOrBlank()) {
                        withStyle(SpanStyle(color = accent, fontWeight = FontWeight.Bold)) {
                            append(" $highlightedWord")
                        }
                    }
                },
                fontFamily = IBMPlexSans,
                fontSize = 17.sp,
                letterSpacing = 0.8.sp
            )
        }

        if (trailing != null) {
            trailing()
        } else {
            Spacer(modifier = Modifier.size(48.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Wwc3HistoryScreen(
    mainState: MainScreenState,
    currentBlockHeight: Int,
    isDarkMode: Boolean,
    onBack: () -> Unit,
    onExportClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(HistoryDirectionFilter.ALL) }
    var selectedTx by remember { mutableStateOf<TxItem?>(null) }
    val primaryText = wwc3PrimaryText(isDarkMode)
    val secondaryText = wwc3SecondaryText(isDarkMode)
    val accent = if (isDarkMode) ww3Emerald else ww3EmeraldDark

    val filtered = remember(mainState.transactionItems, query, filter) {
        val q = query.trim().lowercase(Locale.ROOT)
        mainState.transactionItems.filter { tx ->
            val wasSent = (tx.received - tx.sent) < 0
            val matchesFilter = when (filter) {
                HistoryDirectionFilter.ALL -> true
                HistoryDirectionFilter.RECEIVED -> !wasSent
                HistoryDirectionFilter.SENT -> wasSent
            }
            val matchesQuery = q.isEmpty() ||
                tx.txHashHexReversed.orEmpty().lowercase(Locale.ROOT).contains(q) ||
                tx.to?.any { it.lowercase(Locale.ROOT).contains(q) } == true ||
                tx.from?.any { it.lowercase(Locale.ROOT).contains(q) } == true
            matchesFilter && matchesQuery
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Wwc3HeaderBar(
            title = "TRANSACTION HISTORY",
            isDarkMode = isDarkMode,
            onBack = onBack,
            trailing = {
                if (mainState.transactionItems.isNotEmpty()) {
                    IconButton(onClick = onExportClick) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "Export CSV",
                            tint = accent
                        )
                    }
                }
            }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.weight(1f),
                singleLine = true,
                placeholder = { Text("Caută adresă, sumă sau TXID", fontSize = 13.sp, color = secondaryText) },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = secondaryText)
                },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = ww3Surface(isDarkMode),
                    unfocusedContainerColor = ww3Surface(isDarkMode),
                    focusedBorderColor = accent,
                    unfocusedBorderColor = ww3Border(isDarkMode),
                    focusedTextColor = primaryText,
                    unfocusedTextColor = primaryText,
                )
            )
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(ww3Surface(isDarkMode))
                    .border(1.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                    .clickable {
                        filter = when (filter) {
                            HistoryDirectionFilter.ALL -> HistoryDirectionFilter.RECEIVED
                            HistoryDirectionFilter.RECEIVED -> HistoryDirectionFilter.SENT
                            HistoryDirectionFilter.SENT -> HistoryDirectionFilter.ALL
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.DateRange, contentDescription = "Filtru", tint = accent)
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                HistoryDirectionFilter.ALL to "Toate",
                HistoryDirectionFilter.RECEIVED to "Primit",
                HistoryDirectionFilter.SENT to "Trimis"
            ).forEach { (option, title) ->
                FilterChip(
                    selected = filter == option,
                    onClick = { filter = option },
                    label = { Text(title, fontFamily = IBMPlexSans, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = accent.copy(alpha = 0.18f),
                        selectedLabelColor = accent,
                        containerColor = ww3Surface(isDarkMode),
                        labelColor = secondaryText
                    )
                )
            }
        }

        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Nu există tranzacții care corespund filtrului.",
                    fontFamily = IBMPlexSans,
                    fontSize = 14.sp,
                    color = secondaryText
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(filtered, key = { it.id }) { tx ->
                    Wwc3TransactionCard(
                        txItem = tx,
                        currentBlockHeight = currentBlockHeight,
                        isDarkMode = isDarkMode,
                        onClick = { selectedTx = tx }
                    )
                }
            }
        }
    }

    selectedTx?.let { tx ->
        val context = LocalContext.current
        ModalBottomSheet(
            onDismissRequest = { selectedTx = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = ww3Surface(isDarkMode)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TransactionDetail(
                    isDarkMode = isDarkMode,
                    currentTransaction = tx
                )
                Button(
                    onClick = {
                        openExternalUrl(context, "$WWC3_EXPLORER_URL/tx/${tx.txHashHexReversed}")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color(0xFF0A140F)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Vezi tranzacția în Explorer WWC3", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun Wwc3MarketScreen(
    mainState: MainScreenState,
    balanceState: BalanceBentoState,
    receiveAddress: String,
    isDarkMode: Boolean,
    onBack: () -> Unit,
    onCopyAddress: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val primaryText = wwc3PrimaryText(isDarkMode)
    val secondaryText = wwc3SecondaryText(isDarkMode)
    val accent = if (isDarkMode) ww3Emerald else ww3EmeraldDark
    val latestHeight = maxOf(balanceState.currentBlockHeight, mainState.ltcStats.currentBlockHeight)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Wwc3HeaderBar(
            title = "PIAȚĂ",
            highlightedWord = "WW3",
            isDarkMode = isDarkMode,
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(ww3Surface(isDarkMode))
                .border(1.dp, ww3Border(isDarkMode), RoundedCornerShape(18.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Waya Wolf Coin V3 (WW3)",
                fontFamily = IBMPlexSans,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = primaryText
            )
            Wwc3MarketMetricRow("Bloc curent (Explorer)", if (latestHeight > 0) "#$latestHeight" else "Conectare...", primaryText, secondaryText)
            Wwc3MarketMetricRow("Algoritm", "HMQ1725 (PoW + PoS)", primaryText, secondaryText)
            Wwc3MarketMetricRow("Port P2P / Adrese", "9952 / Prefixe W...", primaryText, secondaryText)
            Wwc3MarketMetricRow(
                "Preț estimat (${mainState.selectedCurrency.code})",
                if (mainState.selectedCurrency.rate > 0f) {
                    "${mainState.selectedCurrency.symbol}%.6f".format(mainState.selectedCurrency.rate)
                } else {
                    "Listat pe Qutrade / Cratex"
                },
                accent,
                secondaryText
            )
        }

        Wwc3ActionBannerCard(
            title = "Cumpără / Tranzacționează pe Qutrade",
            subtitle = "Deschide perechile WW3 pe Qutrade Exchange",
            accent = accent,
            isDarkMode = isDarkMode,
            onClick = { openExternalUrl(context, WWC3_QUTRADE_URL) }
        )

        Wwc3ActionBannerCard(
            title = "Cratex Exchange",
            subtitle = "Piață externă Waya Wolf Coin V3",
            accent = ww3Purple,
            isDarkMode = isDarkMode,
            onClick = { openExternalUrl(context, WWC3_CRATEX_URL) }
        )

        Wwc3ActionBannerCard(
            title = "WWC3 Block Explorer Live",
            subtitle = "$WWC3_EXPLORER_URL",
            accent = accent,
            isDarkMode = isDarkMode,
            onClick = { openExternalUrl(context, WWC3_EXPLORER_URL) }
        )

        OutlinedButton(
            onClick = onCopyAddress,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Copiază adresa mea: ${shortWwc3Address(receiveAddress)}",
                color = primaryText
            )
        }
    }
}

@Composable
private fun Wwc3MarketMetricRow(
    label: String,
    value: String,
    valueColor: Color,
    labelColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontFamily = IBMPlexSans, fontSize = 13.sp, color = labelColor)
        Text(text = value, fontFamily = IBMPlexSans, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = valueColor)
    }
}

@Composable
private fun Wwc3ActionBannerCard(
    title: String,
    subtitle: String,
    accent: Color,
    isDarkMode: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(ww3Surface(isDarkMode))
            .border(1.dp, ww3Border(isDarkMode), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, fontFamily = IBMPlexSans, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = wwc3PrimaryText(isDarkMode))
            Text(subtitle, fontFamily = IBMPlexSans, fontSize = 12.sp, color = wwc3SecondaryText(isDarkMode))
        }
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = accent)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Wwc3SettingsScreen(
    settingsState: SettingsState,
    balanceState: BalanceBentoState,
    receiveAddress: String,
    onEvent: (SettingsEvent) -> Unit,
    onOpenTerminalClick: () -> Unit = {},
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val primaryText = wwc3PrimaryText(settingsState.darkMode)
    val secondaryText = wwc3SecondaryText(settingsState.darkMode)
    val accent = if (settingsState.darkMode) ww3Emerald else ww3EmeraldDark

    var expandSecurity by remember { mutableStateOf(false) }
    var expandNetworks by remember { mutableStateOf(false) }
    var expandUpdates by remember { mutableStateOf(false) }
    var expandHelp by remember { mutableStateOf(false) }
    var showNodeSheet by remember { mutableStateOf(false) }
    var showLanguageSheet by remember { mutableStateOf(false) }
    var showCurrencySheet by remember { mutableStateOf(false) }
    val updaterScope = rememberCoroutineScope()
    val updateState by GitHubUpdateManager.state.collectAsState()
    var autoCheckUpdates by remember { mutableStateOf(GitHubUpdateManager.isAutoCheckEnabled(context)) }
    var autoDownloadUpdates by remember { mutableStateOf(GitHubUpdateManager.isAutoDownloadEnabled(context)) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Wwc3HeaderBar(
            title = "ACCOUNT SETTINGS",
            isDarkMode = settingsState.darkMode,
            onBack = onBack
        )

        // Profile Row matching Mockup
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(R.drawable.ww3_logo),
                contentDescription = "WW3 Logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .border(1.5.dp, accent.copy(alpha = 0.6f), CircleShape)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Portofel WW3 SPV",
                    fontFamily = IBMPlexSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 17.sp,
                    color = primaryText
                )
                Text(
                    text = "@wwc3 · ${shortWwc3Address(receiveAddress)}",
                    fontFamily = IBMPlexSans,
                    fontSize = 13.sp,
                    color = secondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = {
                if (receiveAddress.isNotBlank()) {
                    BRClipboardManager.putClipboard(context, receiveAddress)
                    Toast.makeText(context, R.string.Receive_copied, Toast.LENGTH_SHORT).show()
                }
            }) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = "Copiază adresa", tint = accent)
            }
        }

        // 1. Securitate (PIN, Amprentă)
        Wwc3SettingRowCard(
            icon = Icons.Rounded.Security,
            title = "Securitate (PIN, Amprentă)",
            isDarkMode = settingsState.darkMode,
            onClick = { expandSecurity = !expandSecurity }
        )
        AnimatedVisibility(visible = expandSecurity) {
            val biometricHardwareAvailable = remember {
                com.brainwallet.tools.security.BiometricAuthHelper.isBiometricAvailable(context)
            }
            var useBiometrics by remember {
                mutableStateOf(BRSharedPrefs.getUseFingerprint(context))
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (settingsState.darkMode) ww3SurfaceDarkAlt else Color(0xFFF1F5F9))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Deblocare & trimitere cu amprentă",
                            fontFamily = IBMPlexSans,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = primaryText
                        )
                        Text(
                            text = if (biometricHardwareAvailable) {
                                "Activă pe dispozitiv"
                            } else {
                                "Nicio amprentă configurată pe telefon"
                            },
                            fontFamily = IBMPlexSans,
                            fontSize = 11.sp,
                            color = secondaryText
                        )
                    }
                    Switch(
                        checked = useBiometrics && biometricHardwareAvailable,
                        enabled = biometricHardwareAvailable,
                        onCheckedChange = { enabled ->
                            useBiometrics = enabled
                            BRSharedPrefs.putUseFingerprint(context, enabled)
                        },
                        colors = SwitchDefaults.colors(checkedTrackColor = accent)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { onEvent(SettingsEvent.OnSecurityUpdatePinClick) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color(0xFF0A140F))
                    ) {
                        Text("Schimbă PIN (6)", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    }
                    OutlinedButton(
                        onClick = { onEvent(SettingsEvent.OnToggleLock) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Blochează", color = primaryText, fontSize = 13.sp)
                    }
                }
            }
        }

        // 2. Salvare frază de recuperare
        Wwc3SettingRowCard(
            icon = Icons.Rounded.Key,
            title = "Salvare frază de recuperare",
            isDarkMode = settingsState.darkMode,
            onClick = { onEvent(SettingsEvent.OnSecuritySeedPhraseClick) }
        )

        // 3. Networks & Nodes
        val nodeSummary = if (settingsState.userPrefersTrustedNode) {
            TrustedNode.withPort(
                settingsState.trustedNodeAddress ?: "Nedefinit",
                settingsState.trustedNodePort?.toIntOrNull() ?: TrustedNode.STANDARD_PORT
            )
        } else {
            "WWC3 SPV (:9952)"
        }
        Wwc3SettingRowCard(
            icon = Icons.Rounded.Hub,
            title = "Networks & Nodes",
            trailingText = nodeSummary,
            isDarkMode = settingsState.darkMode,
            onClick = { expandNetworks = !expandNetworks }
        )
        AnimatedVisibility(visible = expandNetworks) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (settingsState.darkMode) ww3SurfaceDarkAlt else Color(0xFFF1F5F9))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Folosește nod dedicat (Trusted Peer)",
                            fontFamily = IBMPlexSans,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = primaryText
                        )
                        Text(
                            text = "Bloc curent: #${balanceState.currentBlockHeight}",
                            fontFamily = IBMPlexSans,
                            fontSize = 12.sp,
                            color = secondaryText
                        )
                    }
                    Switch(
                        checked = settingsState.userPrefersTrustedNode,
                        onCheckedChange = { onEvent(SettingsEvent.OnTrustedNodeToggle(it)) },
                        colors = SwitchDefaults.colors(checkedTrackColor = accent)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { showNodeSheet = true },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color(0xFF0A140F))
                    ) {
                        Text("IP / Host (:9952)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { onEvent(SettingsEvent.OnBlockchainSyncClick) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp), tint = accent)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Rescan SPV", fontSize = 12.sp, color = primaryText)
                    }
                }

                OutlinedButton(
                    onClick = onOpenTerminalClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Terminal, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color(0xFF38BDF8))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Terminal SPV Live (Sincronizare & Conexiuni)", fontSize = 12.sp, color = primaryText)
                }

                HorizontalDivider(color = ww3Border(settingsState.darkMode))

                Text(
                    text = "Taxă Rețea implicită",
                    fontFamily = IBMPlexSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = secondaryText
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        FeeManager.ECONOMY to "Mică",
                        FeeManager.REGULAR to "Medie",
                        FeeManager.LUXURY to "Rapidă"
                    ).forEach { (feeType, feeName) ->
                        FilterChip(
                            selected = settingsState.selectedFeeType == feeType,
                            onClick = {
                                onEvent(SettingsEvent.OnFeeTypeChange(feeType))
                                val targetFee = when (feeType) {
                                    FeeManager.ECONOMY -> 10000L
                                    FeeManager.REGULAR -> 100000L
                                    else -> 200000L
                                }
                                runCatching { BRWalletManager.getInstance().setFeePerKb(targetFee) }
                            },
                            label = { Text(feeName, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = accent.copy(alpha = 0.2f),
                                selectedLabelColor = accent
                            )
                        )
                    }
                }
            }
        }

        // 4. Terminal SPV Live
        Wwc3SettingRowCard(
            icon = Icons.Rounded.Terminal,
            title = "Terminal SPV (Sync & Conexiuni)",
            trailingText = "Bloc #${balanceState.currentBlockHeight}",
            isDarkMode = settingsState.darkMode,
            onClick = onOpenTerminalClick
        )

        // 5. GitHub Auto-Updates
        val updateTrailing = when (val st = updateState) {
            is GitHubUpdateState.ReadyToInstall -> "Gata: ${st.release.versionName}"
            is GitHubUpdateState.UpdateAvailable -> "Nou: ${st.release.versionName}"
            is GitHubUpdateState.Downloading -> "${st.progressPercent}%"
            is GitHubUpdateState.Checking -> "Verifică..."
            else -> BuildConfig.VERSION_NAME
        }
        Wwc3SettingRowCard(
            icon = Icons.Rounded.SystemUpdate,
            title = "Actualizări GitHub (Auto-Update)",
            trailingText = updateTrailing,
            isDarkMode = settingsState.darkMode,
            onClick = { expandUpdates = !expandUpdates }
        )
        AnimatedVisibility(visible = expandUpdates) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (settingsState.darkMode) ww3SurfaceDarkAlt else Color(0xFFF1F5F9))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Versiune curentă: ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                    fontFamily = IBMPlexSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = primaryText
                )
                Text(
                    text = "Sursă: ${GitHubUpdateManager.REPO_OWNER}/${GitHubUpdateManager.REPO_NAME}",
                    fontFamily = IBMPlexSans,
                    fontSize = 11.sp,
                    color = secondaryText
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Verificare automată la pornire",
                        fontFamily = IBMPlexSans,
                        fontSize = 12.sp,
                        color = primaryText,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = autoCheckUpdates,
                        onCheckedChange = { enabled ->
                            autoCheckUpdates = enabled
                            GitHubUpdateManager.setAutoCheckEnabled(context, enabled)
                        },
                        colors = SwitchDefaults.colors(checkedTrackColor = accent, checkedThumbColor = Color(0xFF0A140F))
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Descărcare automată APK nou",
                        fontFamily = IBMPlexSans,
                        fontSize = 12.sp,
                        color = primaryText,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = autoDownloadUpdates,
                        onCheckedChange = { enabled ->
                            autoDownloadUpdates = enabled
                            GitHubUpdateManager.setAutoDownloadEnabled(context, enabled)
                        },
                        colors = SwitchDefaults.colors(checkedTrackColor = accent, checkedThumbColor = Color(0xFF0A140F))
                    )
                }
                when (val st = updateState) {
                    is GitHubUpdateState.Downloading -> {
                        LinearProgressIndicator(
                            progress = { (st.progressPercent / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape),
                            color = accent,
                            trackColor = ww3Border(settingsState.darkMode)
                        )
                        Text(
                            text = "Se descarcă ${st.release.versionName}: ${st.progressPercent}%",
                            fontFamily = IBMPlexSans,
                            fontSize = 11.sp,
                            color = accent
                        )
                    }
                    is GitHubUpdateState.ReadyToInstall -> {
                        Button(
                            onClick = { GitHubUpdateManager.launchApkInstaller(context, st.apkFile) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color(0xFF0A140F))
                        ) {
                            Text("Instalează ${st.release.versionName}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                    is GitHubUpdateState.UpdateAvailable -> {
                        Button(
                            onClick = {
                                updaterScope.launch { GitHubUpdateManager.downloadUpdate(context, st.release) }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color(0xFF0A140F))
                        ) {
                            Text("Descarcă ${st.release.versionName}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                    is GitHubUpdateState.UpToDate -> {
                        Text(
                            text = "Ai deja cea mai nouă versiune (${st.currentVersionName}).",
                            fontFamily = IBMPlexSans,
                            fontSize = 12.sp,
                            color = accent
                        )
                    }
                    is GitHubUpdateState.Error -> {
                        Text(
                            text = st.message,
                            fontFamily = IBMPlexSans,
                            fontSize = 12.sp,
                            color = ww3Red
                        )
                    }
                    GitHubUpdateState.Checking -> {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CircularProgressIndicator(modifier = Modifier.size(14.dp), color = accent, strokeWidth = 2.dp)
                            Text("Se verifică GitHub Releases...", fontFamily = IBMPlexSans, fontSize = 12.sp, color = secondaryText)
                        }
                    }
                    GitHubUpdateState.Idle -> Unit
                }
                OutlinedButton(
                    onClick = {
                        updaterScope.launch { GitHubUpdateManager.checkForUpdates(context, force = true) }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp), tint = accent)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Verifică actualizări acum", fontSize = 12.sp, color = primaryText)
                }
            }
        }

        // 6. Language (+ Currency selector)
        Wwc3SettingRowCard(
            icon = Icons.Rounded.Language,
            title = "Language",
            trailingText = "${settingsState.selectedLanguage.title} · ${settingsState.selectedCurrency.code}",
            isDarkMode = settingsState.darkMode,
            onClick = { showLanguageSheet = true }
        )

        // 5. Theme (Întunecat/Luminos)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(ww3Surface(settingsState.darkMode))
                .border(1.dp, ww3Border(settingsState.darkMode), RoundedCornerShape(14.dp))
                .clickable { onEvent(SettingsEvent.OnToggleDarkMode) }
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.Contrast, contentDescription = null, tint = secondaryText, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Theme (Întunecat/Luminos)",
                fontFamily = IBMPlexSans,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                color = primaryText,
                modifier = Modifier.weight(1f)
            )
            Switch(
                checked = settingsState.darkMode,
                onCheckedChange = { onEvent(SettingsEvent.OnToggleDarkMode) },
                colors = SwitchDefaults.colors(checkedTrackColor = accent, checkedThumbColor = Color(0xFF0A140F))
            )
        }

        // 6. Help & Support
        Wwc3SettingRowCard(
            icon = Icons.AutoMirrored.Rounded.HelpOutline,
            title = "Help & Support",
            isDarkMode = settingsState.darkMode,
            onClick = { expandHelp = !expandHelp }
        )
        AnimatedVisibility(visible = expandHelp) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (settingsState.darkMode) ww3SurfaceDarkAlt else Color(0xFFF1F5F9))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "WW3 SPV Android Wallet · ${BWConstants.APP_VERSION_NAME_CODE}",
                    fontFamily = IBMPlexSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = primaryText
                )
                Text(
                    text = "Protocol: WWC3 Mainnet · Port 9952 · HMQ1725 PoW/PoS",
                    fontFamily = IBMPlexSans,
                    fontSize = 12.sp,
                    color = secondaryText
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { openExternalUrl(context, WWC3_EXPLORER_URL) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Explorer WWC3", fontSize = 12.sp, color = accent)
                    }
                    OutlinedButton(
                        onClick = { openExternalUrl(context, WWC3_GITHUB_RELEASES_URL) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("GitHub WWC3", fontSize = 12.sp, color = primaryText)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }

    if (showNodeSheet) {
        ModalBottomSheet(
            onDismissRequest = { showNodeSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = ww3Surface(settingsState.darkMode)
        ) {
            SetTrustedNodeSheet(
                currentHost = settingsState.trustedNodeAddress,
                currentPort = settingsState.trustedNodePort,
                onSubmit = { addressAndPort ->
                    onEvent(SettingsEvent.OnTrustedNodeToggle(true))
                    onEvent(SettingsEvent.OnTrustedNodeAddressSubmitted(addressAndPort))
                    showNodeSheet = false
                }
            )
        }
    }

    if (showLanguageSheet) {
        ModalBottomSheet(
            onDismissRequest = { showLanguageSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = ww3Surface(settingsState.darkMode)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Limbă / Language",
                        fontFamily = IBMPlexSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = primaryText
                    )
                    Text(
                        text = "Monedă: ${settingsState.selectedCurrency.code} →",
                        fontFamily = IBMPlexSans,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = accent,
                        modifier = Modifier.clickable {
                            showLanguageSheet = false
                            showCurrencySheet = true
                        }
                    )
                }
                LazyColumn(modifier = Modifier.height(280.dp)) {
                    items(Language.entries) { lang ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onEvent(SettingsEvent.OnLanguageChange(lang))
                                    showLanguageSheet = false
                                }
                                .padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(lang.title, fontFamily = IBMPlexSans, fontSize = 14.sp, color = primaryText)
                            if (lang.code == settingsState.selectedLanguage.code) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCurrencySheet) {
        ModalBottomSheet(
            onDismissRequest = { showCurrencySheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = ww3Surface(settingsState.darkMode)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Monedă de afișare (Fiat)",
                    fontFamily = IBMPlexSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = primaryText
                )
                LazyColumn(modifier = Modifier.height(280.dp)) {
                    items(GlobalCurrency.entries) { cur ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onEvent(
                                        SettingsEvent.OnFiatChange(
                                            CurrencyEntity(cur.code, cur.fullCurrencyName, 0f, cur.symbol)
                                        )
                                    )
                                    showCurrencySheet = false
                                }
                                .padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${cur.countryFlag}  ${cur.code} (${cur.symbol})", fontFamily = IBMPlexSans, fontSize = 14.sp, color = primaryText)
                            if (cur.code == settingsState.selectedCurrency.code) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Wwc3SettingRowCard(
    icon: ImageVector,
    title: String,
    isDarkMode: Boolean,
    trailingText: String? = null,
    onClick: () -> Unit
) {
    val primaryText = wwc3PrimaryText(isDarkMode)
    val secondaryText = wwc3SecondaryText(isDarkMode)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(ww3Surface(isDarkMode))
            .border(1.dp, ww3Border(isDarkMode), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = secondaryText, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = title,
            fontFamily = IBMPlexSans,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            color = primaryText,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (!trailingText.isNullOrBlank()) {
            Text(
                text = trailingText,
                fontFamily = IBMPlexSans,
                fontSize = 12.sp,
                color = secondaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(end = 4.dp)
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = secondaryText,
            modifier = Modifier.size(18.dp)
        )
    }
}

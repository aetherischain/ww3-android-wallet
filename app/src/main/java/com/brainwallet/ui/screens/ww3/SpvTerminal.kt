package com.brainwallet.ui.screens.ww3

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brainwallet.tools.manager.BRClipboardManager
import com.brainwallet.tools.threads.BRExecutor
import com.brainwallet.ui.bentosections.balancebento.BalanceBentoState
import com.brainwallet.ui.theme.IBMPlexSans
import com.brainwallet.ui.theme.ww3Amber
import com.brainwallet.ui.theme.ww3BgDark
import com.brainwallet.ui.theme.ww3BorderDark
import com.brainwallet.ui.theme.ww3Emerald
import com.brainwallet.ui.theme.ww3Purple
import com.brainwallet.ui.theme.ww3Red
import com.brainwallet.ui.theme.ww3SurfaceDark
import com.brainwallet.ui.theme.ww3SurfaceDarkAlt
import com.brainwallet.ui.theme.ww3TextMuted
import com.brainwallet.ui.theme.ww3TextPrimary
import com.brainwallet.wallet.BRPeerManager
import com.brainwallet.wallet.BRWalletManager
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.atomic.AtomicLong

private enum class SpvLogSeverity {
    INFO,
    SUCCESS,
    SYNC,
    ACCENT,
    ERROR
}

private enum class SpvLogFilter(val label: String) {
    ALL("Toate"),
    P2P("P2P"),
    BLOCKS("Blocuri"),
    WALLET("Explorer/Tx"),
    ERRORS("Erori")
}

private data class SpvLogLine(
    val key: Long,
    val text: String,
    val severity: SpvLogSeverity,
    val isP2P: Boolean,
    val isBlock: Boolean,
    val isWallet: Boolean
)

data class SpvPeerInfo(
    val address: String,
    val port: Int,
    val status: Int,
    val version: Int,
    val lastBlock: Long,
    val pingMs: Int,
    val isDownloadPeer: Boolean,
    val isVerifyPeer: Boolean,
    val services: Long,
    val userAgent: String
)

data class SpvSnapshot(
    val isConnected: Boolean = false,
    val currentHeight: Long = 0L,
    val estimatedHeight: Long = 0L,
    val syncStartHeight: Long = 0L,
    val progress: Float = 0f,
    val lastBlockTimestamp: Long = 0L,
    val knownPeersCount: Int = 0,
    val connectedCount: Int = 0,
    val orphansCount: Int = 0,
    val fixedPeer: String = "",
    val peers: List<SpvPeerInfo> = emptyList()
)

/**
 * Thread-safe ring buffer for Kotlin-side SPV, Explorer, and wallet control events
 * shown alongside native C `BRPeer` / `BRPeerManager` logs in [Wwc3SpvTerminalModal].
 */
object SpvTerminalLogBridge {
    private const val MAX_LINES = 160
    private val seqGen = AtomicLong(1L)
    private val lines = ArrayDeque<Pair<Long, String>>(MAX_LINES)

    fun appendAppLog(tag: String, message: String) {
        val cleanMsg = message.replace('\n', ' ').trim()
        if (cleanMsg.isEmpty()) return
        val ts = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        val formatted = "[$ts] [$tag] $cleanMsg"
        synchronized(lines) {
            if (lines.size >= MAX_LINES) lines.removeFirst()
            lines.addLast(seqGen.getAndIncrement() to formatted)
        }
    }

    fun readSince(lastId: Long): Pair<Long, List<String>> {
        synchronized(lines) {
            var newest = lastId
            val result = ArrayList<String>()
            for ((id, text) in lines) {
                if (id > lastId) {
                    result.add(text)
                    if (id > newest) newest = id
                }
            }
            return newest to result
        }
    }

    fun clear() {
        synchronized(lines) {
            lines.clear()
        }
    }
}

private fun parseSpvSnapshot(raw: String?): SpvSnapshot {
    if (raw.isNullOrBlank()) return SpvSnapshot()
    val lines = raw.lineSequence().filter { it.isNotBlank() }.toList()
    if (lines.isEmpty()) return SpvSnapshot()

    var snapshot = SpvSnapshot()
    val peerList = ArrayList<SpvPeerInfo>()

    for (line in lines) {
        val parts = line.split('|')
        when (parts.firstOrNull()) {
            "STATE" -> {
                snapshot = snapshot.copy(
                    isConnected = (parts.getOrNull(1)?.toIntOrNull() ?: 0) != 0,
                    currentHeight = parts.getOrNull(2)?.toLongOrNull() ?: 0L,
                    estimatedHeight = parts.getOrNull(3)?.toLongOrNull() ?: 0L,
                    syncStartHeight = parts.getOrNull(4)?.toLongOrNull() ?: 0L,
                    progress = parts.getOrNull(5)?.toFloatOrNull() ?: 0f,
                    lastBlockTimestamp = parts.getOrNull(6)?.toLongOrNull() ?: 0L,
                    knownPeersCount = parts.getOrNull(7)?.toIntOrNull() ?: 0,
                    connectedCount = parts.getOrNull(8)?.toIntOrNull() ?: 0,
                    orphansCount = parts.getOrNull(9)?.toIntOrNull() ?: 0,
                    fixedPeer = parts.getOrNull(10).orEmpty()
                )
            }
            "PEER" -> {
                val addr = parts.getOrNull(1).orEmpty()
                if (addr.isNotBlank()) {
                    peerList.add(
                        SpvPeerInfo(
                            address = addr,
                            port = parts.getOrNull(2)?.toIntOrNull() ?: 9952,
                            status = parts.getOrNull(3)?.toIntOrNull() ?: 0,
                            version = parts.getOrNull(4)?.toIntOrNull() ?: 0,
                            lastBlock = parts.getOrNull(5)?.toLongOrNull() ?: 0L,
                            pingMs = parts.getOrNull(6)?.toIntOrNull() ?: -1,
                            isDownloadPeer = (parts.getOrNull(7)?.toIntOrNull() ?: 0) != 0,
                            isVerifyPeer = (parts.getOrNull(8)?.toIntOrNull() ?: 0) != 0,
                            services = parts.getOrNull(9)?.toLongOrNull() ?: 0L,
                            userAgent = parts.getOrNull(10).orEmpty()
                        )
                    )
                }
            }
        }
    }
    return snapshot.copy(peers = peerList)
}

private fun classifySpvLogLine(key: Long, text: String): SpvLogLine {
    val low = text.lowercase(Locale.US)
    val isError = low.contains("error") ||
        low.contains("invalid") ||
        low.contains("failed") ||
        low.contains("disconnect") ||
        low.contains("misbehav") ||
        low.contains("rejected") ||
        low.contains("missing ") ||
        low.contains("[err]")
    val isBlock = low.contains("block") ||
        low.contains("header") ||
        low.contains("getblocks") ||
        low.contains("getheaders") ||
        low.contains("orphan") ||
        low.contains("merkle")
    val isWallet = low.contains("[explorer]") ||
        low.contains("[ctrl]") ||
        low.contains("tx") ||
        low.contains("filter") ||
        low.contains("mempool") ||
        low.contains("balance")
    val isP2P = low.contains(":9952") ||
        low.contains("socket") ||
        low.contains("version") ||
        low.contains("verack") ||
        low.contains("handshake") ||
        low.contains("peer") ||
        low.contains("ping") ||
        low.contains("pong")

    val severity = when {
        isError -> SpvLogSeverity.ERROR
        low.contains("[explorer]") || low.contains("[ctrl]") -> SpvLogSeverity.ACCENT
        low.contains("handshake completed") ||
            low.contains("got verack") ||
            low.contains("adding block") ||
            low.contains("registered") ||
            low.contains("relayed tx") -> SpvLogSeverity.SUCCESS
        isBlock -> SpvLogSeverity.SYNC
        else -> SpvLogSeverity.INFO
    }

    return SpvLogLine(
        key = key,
        text = text,
        severity = severity,
        isP2P = isP2P,
        isBlock = isBlock,
        isWallet = isWallet
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Wwc3SpvTerminalModal(
    balanceState: BalanceBentoState,
    explorerHeight: Int,
    onRefreshExplorer: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ww3BgDark,
        dragHandle = null
    ) {
        Wwc3SpvTerminalContent(
            balanceState = balanceState,
            explorerHeight = explorerHeight,
            onRefreshExplorer = onRefreshExplorer,
            onDismiss = onDismiss,
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.93f)
        )
    }
}

@Composable
private fun Wwc3SpvTerminalContent(
    balanceState: BalanceBentoState,
    explorerHeight: Int,
    onRefreshExplorer: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var snapshot by remember { mutableStateOf(SpvSnapshot()) }
    var activeFilter by remember { mutableStateOf(SpvLogFilter.ALL) }
    var autoScroll by remember { mutableStateOf(true) }
    var walletAddressCount by remember { mutableStateOf(0) }
    var nativeSeq by remember { mutableLongStateOf(0L) }
    var bridgeSeq by remember { mutableLongStateOf(0L) }
    var lineKeySeq by remember { mutableLongStateOf(1L) }
    val logEntries = remember { mutableStateListOf<SpvLogLine>() }
    val listState = rememberLazyListState()

    val appendEntries: (List<String>) -> Unit = { incoming ->
        if (incoming.isNotEmpty()) {
            for (rawLine in incoming) {
                val clean = rawLine.trim()
                if (clean.isEmpty()) continue
                if (logEntries.size >= 360) {
                    logEntries.removeAt(0)
                }
                logEntries.add(classifySpvLogLine(lineKeySeq++, clean))
            }
        }
    }

    LaunchedEffect(Unit) {
        runCatching {
            val addrCount = BRWalletManager.getInstance().walletAddresses?.size ?: 0
            walletAddressCount = addrCount
        }
        SpvTerminalLogBridge.appendAppLog(
            "CTRL",
            "Terminal SPV pornit (peers configurati: 161.97.124.118, 95.146.94.117, 194.103.107.14)"
        )
        while (true) {
            runCatching {
                val rawSnap = BRPeerManager.getInstance().spvStatusSnapshot
                snapshot = parseSpvSnapshot(rawSnap)
            }
            runCatching {
                val polled = BRPeerManager.getInstance().pollSpvLogs(nativeSeq).orEmpty()
                val split = polled.split('\n')
                val parsedSeq = split.firstOrNull()?.toLongOrNull()
                if (parsedSeq != null && parsedSeq > nativeSeq) {
                    nativeSeq = parsedSeq
                }
                if (split.size > 1) {
                    appendEntries(split.drop(1))
                }
            }
            runCatching {
                val (newBridgeSeq, appLines) = SpvTerminalLogBridge.readSince(bridgeSeq)
                if (newBridgeSeq > bridgeSeq) {
                    bridgeSeq = newBridgeSeq
                }
                if (appLines.isNotEmpty()) {
                    appendEntries(appLines)
                }
            }
            delay(380L)
        }
    }

    val filteredLogs = remember(lineKeySeq, logEntries.size, activeFilter) {
        when (activeFilter) {
            SpvLogFilter.ALL -> logEntries.toList()
            SpvLogFilter.P2P -> logEntries.filter { it.isP2P }
            SpvLogFilter.BLOCKS -> logEntries.filter { it.isBlock }
            SpvLogFilter.WALLET -> logEntries.filter { it.isWallet }
            SpvLogFilter.ERRORS -> logEntries.filter { it.severity == SpvLogSeverity.ERROR }
        }
    }

    LaunchedEffect(filteredLogs.size, autoScroll) {
        if (autoScroll && filteredLogs.isNotEmpty()) {
            listState.scrollToItem(filteredLogs.lastIndex)
        }
    }

    val targetHeight = maxOf(
        snapshot.estimatedHeight,
        snapshot.peers.maxOfOrNull { it.lastBlock } ?: 0L,
        explorerHeight.toLong()
    )
    val effectiveCurrent = if (snapshot.currentHeight > 0L) snapshot.currentHeight else balanceState.currentBlockHeight.toLong()
    val effectiveProgress = when {
        snapshot.progress > 0f -> snapshot.progress.coerceIn(0f, 1f)
        balanceState.syncProgress > 0f -> balanceState.syncProgress.coerceIn(0f, 1f)
        else -> 0f
    }
    val isSynced = effectiveProgress >= 0.999f ||
        (snapshot.isConnected && targetHeight > 0L && effectiveCurrent >= targetHeight)
    val connectedPeers = snapshot.peers.count { it.status == 2 }
    val statusColor = when {
        connectedPeers > 0 && isSynced -> ww3Emerald
        connectedPeers > 0 || snapshot.isConnected -> ww3Amber
        snapshot.peers.any { it.status == 1 } -> Color(0xFF38BDF8)
        else -> ww3Red
    }
    val statusLabel = when {
        connectedPeers > 0 && isSynced -> "SINCRONIZAT"
        connectedPeers > 0 -> "SYNC SPV ${(effectiveProgress * 100).toInt()}%"
        snapshot.peers.any { it.status == 1 } -> "CONECTARE..."
        else -> "FĂRĂ PEERI"
    }

    Column(
        modifier = modifier
            .background(ww3BgDark)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Header Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(ww3Emerald.copy(alpha = 0.14f))
                        .border(1.dp, ww3Emerald.copy(alpha = 0.45f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Terminal, contentDescription = null, tint = ww3Emerald, modifier = Modifier.size(18.dp))
                }
                Column {
                    Text(
                        text = "TERMINAL SPV · WWC3",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = ww3TextPrimary
                    )
                    Text(
                        text = "Port 9952 · Peer handshake, blocuri & explorer",
                        fontFamily = IBMPlexSans,
                        fontSize = 11.sp,
                        color = ww3TextMuted
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(statusColor.copy(alpha = 0.14f))
                        .border(1.dp, statusColor.copy(alpha = 0.5f), RoundedCornerShape(999.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(statusColor)
                    )
                    Text(
                        text = statusLabel,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = statusColor
                    )
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Rounded.Close, contentDescription = "Închide", tint = ww3TextMuted, modifier = Modifier.size(20.dp))
                }
            }
        }

        // Sync Telemetry Grid
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(ww3SurfaceDark)
                .border(1.dp, ww3BorderDark, RoundedCornerShape(12.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("BLOC SPV / ȚINTĂ", fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = ww3TextMuted)
                    Text(
                        text = "#$effectiveCurrent / #${if (targetHeight > 0L) targetHeight else "?"}",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = ww3Emerald
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    val lastBlockTimeText = if (snapshot.lastBlockTimestamp > 0L) {
                        SimpleDateFormat("dd.MM HH:mm:ss", Locale.US).format(Date(snapshot.lastBlockTimestamp * 1000L))
                    } else "--:--:--"
                    Text("PROGRES · ULTIMUL BLOC", fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = ww3TextMuted)
                    Text(
                        text = "${(effectiveProgress * 100).toInt()}% · $lastBlockTimeText",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = ww3TextPrimary
                    )
                }
            }
            LinearProgressIndicator(
                progress = { effectiveProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(CircleShape),
                color = if (isSynced) ww3Emerald else Color(0xFF38BDF8),
                trackColor = ww3BorderDark
            )
            val fixedSummary = snapshot.fixedPeer.ifBlank { "Auto Discovery" }
            Text(
                text = "Peeri cunoscuți: ${snapshot.knownPeersCount} · Activi: $connectedPeers/${snapshot.peers.size} · Orphans: ${snapshot.orphansCount} · Adrese: $walletAddressCount · Mod: $fixedSummary",
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
                color = ww3TextMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Active Peers Section
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(ww3SurfaceDark)
                .border(1.dp, ww3BorderDark, RoundedCornerShape(12.dp))
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Rounded.Hub, contentDescription = null, tint = ww3Purple, modifier = Modifier.size(14.dp))
                Text(
                    text = "CONEXIUNI P2P (${snapshot.peers.size})",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = ww3TextPrimary
                )
            }
            if (snapshot.peers.isEmpty()) {
                Text(
                    text = "Se inițiază conexiunile TCP către nodurile WWC3 (161.97.124.118, 95.146.94.117, 194.103.107.14 :9952)...",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = ww3TextMuted
                )
            } else {
                snapshot.peers.take(4).forEach { peer ->
                    val peerDotColor = when (peer.status) {
                        2 -> ww3Emerald
                        1 -> ww3Amber
                        else -> ww3Red
                    }
                    val peerStateLabel = when (peer.status) {
                        2 -> "CONNECTED"
                        1 -> "CONNECTING"
                        else -> "CLOSED"
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(ww3SurfaceDarkAlt)
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(peerDotColor)
                            )
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "${peer.address}:${peer.port}",
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = ww3TextPrimary
                                    )
                                    if (peer.isDownloadPeer) {
                                        Text(
                                            text = "SYNC",
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 9.sp,
                                            color = ww3Emerald,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(ww3Emerald.copy(alpha = 0.16f))
                                                .padding(horizontal = 4.dp, vertical = 1.dp)
                                        )
                                    }
                                    if (peer.isVerifyPeer) {
                                        Text(
                                            text = "VERIFY",
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 9.sp,
                                            color = ww3Purple,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(ww3Purple.copy(alpha = 0.18f))
                                                .padding(horizontal = 4.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                                val ua = peer.userAgent.ifBlank { peerStateLabel }
                                Text(
                                    text = "v${peer.version} · tip #${peer.lastBlock} · $ua",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    color = ww3TextMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Text(
                            text = if (peer.pingMs >= 0) "${peer.pingMs}ms" else peerStateLabel,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp,
                            color = peerDotColor
                        )
                    }
                }
            }
        }

        // Control Actions Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SpvTerminalActionChip(
                icon = Icons.Rounded.Sync,
                label = "Reconectare",
                tint = ww3Emerald,
                onClick = {
                    SpvTerminalLogBridge.appendAppLog("CTRL", "Reconectare manuală SPV inițiată...")
                    BRExecutor.getInstance().forLightWeightBackgroundTasks().execute {
                        runCatching { BRPeerManager.getInstance().wrapConnectV2() }
                            .onFailure { SpvTerminalLogBridge.appendAppLog("ERR", "Reconectare eșuată: ${it.message}") }
                    }
                }
            )
            SpvTerminalActionChip(
                icon = Icons.Rounded.Refresh,
                label = "Rescan",
                tint = Color(0xFF38BDF8),
                onClick = {
                    SpvTerminalLogBridge.appendAppLog("CTRL", "Rescan blockchain SPV inițiat...")
                    BRExecutor.getInstance().forLightWeightBackgroundTasks().execute {
                        runCatching { BRPeerManager.getInstance().rescan() }
                            .onFailure { SpvTerminalLogBridge.appendAppLog("ERR", "Rescan eșuat: ${it.message}") }
                    }
                }
            )
            SpvTerminalActionChip(
                icon = Icons.Rounded.Hub,
                label = "Explorer",
                tint = Color(0xFFA78BFA),
                onClick = {
                    SpvTerminalLogBridge.appendAppLog("EXPLORER", "Verificare manuală tranzacții 5.189.147.158:3030...")
                    onRefreshExplorer()
                }
            )
            SpvTerminalActionChip(
                icon = Icons.Rounded.ContentCopy,
                label = "Copiază",
                tint = ww3TextPrimary,
                onClick = {
                    val exportText = buildString {
                        appendLine("=== WW3 SPV TERMINAL ===")
                        appendLine("Height: $effectiveCurrent / $targetHeight (${(effectiveProgress * 100).toInt()}%)")
                        appendLine("KnownPeers=${snapshot.knownPeersCount} Active=$connectedPeers/${snapshot.peers.size} Orphans=${snapshot.orphansCount}")
                        snapshot.peers.forEach { p ->
                            appendLine("Peer ${p.address}:${p.port} status=${p.status} ver=${p.version} tip=${p.lastBlock} ping=${p.pingMs}ms ua=${p.userAgent}")
                        }
                        appendLine("--- LOGS ---")
                        filteredLogs.forEach { appendLine(it.text) }
                    }
                    BRClipboardManager.putClipboard(context, exportText)
                    Toast.makeText(context, "Log SPV copiat în clipboard", Toast.LENGTH_SHORT).show()
                }
            )
            SpvTerminalActionChip(
                icon = Icons.Rounded.DeleteOutline,
                label = "Curăță",
                tint = ww3Red,
                onClick = {
                    runCatching { BRPeerManager.getInstance().clearSpvLogs() }
                    SpvTerminalLogBridge.clear()
                    logEntries.clear()
                }
            )
        }

        // Log Filters + Auto-scroll
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SpvLogFilter.entries.forEach { filter ->
                    val selected = activeFilter == filter
                    FilterChip(
                        selected = selected,
                        onClick = { activeFilter = filter },
                        label = {
                            Text(
                                text = filter.label,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ww3Emerald.copy(alpha = 0.2f),
                            selectedLabelColor = ww3Emerald,
                            containerColor = ww3SurfaceDark,
                            labelColor = ww3TextMuted
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = ww3BorderDark,
                            selectedBorderColor = ww3Emerald
                        )
                    )
                }
            }
            Spacer(modifier = Modifier.width(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Auto", fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = ww3TextMuted)
                Spacer(modifier = Modifier.width(4.dp))
                Switch(
                    checked = autoScroll,
                    onCheckedChange = { autoScroll = it },
                    colors = SwitchDefaults.colors(checkedTrackColor = ww3Emerald, checkedThumbColor = Color(0xFF0A140F))
                )
            }
        }

        // Monospace Terminal Output
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF06080C))
                .border(1.dp, ww3Emerald.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                .padding(10.dp)
        ) {
            if (filteredLogs.isEmpty()) {
                Text(
                    text = "$ waiting for WWC3 P2P stream on :9952...\n$ peers: 161.97.124.118 | 95.146.94.117 | 194.103.107.14",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    color = ww3TextMuted
                )
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    items(filteredLogs, key = { it.key }) { entry ->
                        val lineColor = when (entry.severity) {
                            SpvLogSeverity.ERROR -> Color(0xFFF87171)
                            SpvLogSeverity.SUCCESS -> ww3Emerald
                            SpvLogSeverity.SYNC -> Color(0xFF38BDF8)
                            SpvLogSeverity.ACCENT -> Color(0xFFA78BFA)
                            SpvLogSeverity.INFO -> Color(0xFFCBD5E1)
                        }
                        Text(
                            text = entry.text,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            color = lineColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SpvTerminalActionChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(ww3SurfaceDarkAlt)
            .border(1.dp, ww3BorderDark, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
        Text(
            text = label,
            fontFamily = IBMPlexSans,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            color = ww3TextPrimary
        )
    }
}

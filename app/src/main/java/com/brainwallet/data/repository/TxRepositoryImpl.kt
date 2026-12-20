package com.brainwallet.data.repository

import android.app.Application
import com.brainwallet.data.source.TransactionSource
import com.brainwallet.presenter.entities.TxItem
import com.brainwallet.tools.manager.BRSharedPrefs
import com.brainwallet.ui.screens.ww3.SpvTerminalLogBridge
import com.brainwallet.wallet.BRPeerManager
import com.brainwallet.wallet.BRWalletManager
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import org.koin.core.annotation.Single
import timber.log.Timber
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong

@Single(binds = [TxRepository::class])
class TxRepositoryImpl(
    private val app: Application,
    private val transactionSource: TransactionSource = BRWalletManager.getInstance(),
) : TxRepository {

    private val _transactionItems = MutableStateFlow<ImmutableList<TxItem>>(persistentListOf())
    override val transactionItems: StateFlow<ImmutableList<TxItem>> = _transactionItems.asStateFlow()

    private val isExplorerSyncing = AtomicBoolean(false)
    private val lastExplorerSyncMs = AtomicLong(0L)

    private val explorerHttp: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(6, TimeUnit.SECONDS)
            .readTimeout(8, TimeUnit.SECONDS)
            .build()
    }

    override suspend fun refresh() = withContext(Dispatchers.IO) {
        val localItems = transactionSource.getTransactions()
            ?.toImmutableList() ?: persistentListOf()
        Timber.d("TxRepositoryImpl refresh: local count=${localItems.size}")
        _transactionItems.update { localItems }

        val now = System.currentTimeMillis()
        if (transactionSource === BRWalletManager.getInstance() &&
            (now - lastExplorerSyncMs.get()) > 10_000L &&
            isExplorerSyncing.compareAndSet(false, true)
        ) {
            try {
                lastExplorerSyncMs.set(now)
                val changed = runCatching { syncFromExplorerFallback(localItems) }.getOrDefault(false)
                if (changed) {
                    val updated = transactionSource.getTransactions()
                        ?.toImmutableList() ?: persistentListOf()
                    _transactionItems.update { updated }
                    BRWalletManager.onBalanceChanged(BRWalletManager.getInstance().nativeBalance())
                }
            } finally {
                isExplorerSyncing.set(false)
            }
        }
    }

    private fun syncFromExplorerFallback(existing: List<TxItem>): Boolean {
        val walletManager = BRWalletManager.getInstance()
        if (!walletManager.isCreated()) return false

        // Only query HTTP explorer fallback while SPV P2P has not synced to tip
        val startHeight = BRSharedPrefs.getStartHeight(app)
        if (BRPeerManager.getInstance().syncProgress(startHeight) >= 0.999) return false

        val confirmedHashes = existing
            .filter { it.blockHeight > 0 && it.blockHeight < Int.MAX_VALUE }
            .mapNotNull { it.txHashHexReversed }
            .toHashSet()

        val addresses = buildSet {
            val receiveAddr = BRSharedPrefs.getReceiveAddress(app)
            if (!receiveAddr.isNullOrBlank()) add(receiveAddr)
            walletManager.walletAddresses?.forEach { if (!it.isNullOrBlank()) add(it) }
        }
        if (addresses.isEmpty()) return false

        var anyRegistered = false
        for (addr in addresses) {
            val listBody = httpGetString("$EXPLORER_BASE/ext/getaddresstxs/$addr/0/50") ?: continue
            val trimmed = listBody.trim()
            if (!trimmed.startsWith("[")) continue
            val txArray = JSONArray(trimmed)
            for (i in 0 until txArray.length()) {
                val item = txArray.optJSONObject(i) ?: continue
                val txid = item.optString("txid").orEmpty()
                if (txid.isBlank() || txid in confirmedHashes) continue

                val rawTxBody = httpGetString("$EXPLORER_BASE/api/getrawtransaction?txid=$txid&decrypt=1") ?: continue
                val rawJson = runCatching { JSONObject(rawTxBody) }.getOrNull() ?: continue
                val rawHex = rawJson.optString("hex")
                val rawBytes = hexToBytes(rawHex) ?: continue

                val confs = rawJson.optInt("confirmations", 0)
                val blockHash = rawJson.optString("blockhash")
                val txTime = rawJson.optLong("time", item.optLong("timestamp", System.currentTimeMillis() / 1000L))
                var blockHeight = 0
                if (confs > 0 && blockHash.isNotBlank()) {
                    val blkBody = httpGetString("$EXPLORER_BASE/api/getblock?hash=$blockHash")
                    if (!blkBody.isNullOrBlank()) {
                        blockHeight = runCatching { JSONObject(blkBody).optInt("height", 0) }.getOrDefault(0)
                    }
                }
                if (walletManager.registerExplorerTransaction(rawBytes, blockHeight, txTime)) {
                    Timber.i("Explorer fallback registered WWC3 tx=%s height=%d", txid, blockHeight)
                    SpvTerminalLogBridge.appendAppLog(
                        "EXPLORER",
                        "Tx confirmată: ${txid.take(12)}... (bloc #$blockHeight)"
                    )
                    anyRegistered = true
                }
            }
        }
        return anyRegistered
    }

    private fun httpGetString(url: String): String? = runCatching {
        val req = Request.Builder().url(url).build()
        explorerHttp.newCall(req).execute().use { resp ->
            if (resp.isSuccessful) resp.body?.string() else null
        }
    }.getOrNull()

    private fun hexToBytes(hex: String?): ByteArray? {
        val clean = hex?.trim().orEmpty()
        if (clean.isEmpty() || clean.length % 2 != 0) return null
        return runCatching {
            ByteArray(clean.length / 2) { idx ->
                clean.substring(idx * 2, idx * 2 + 2).toInt(16).toByte()
            }
        }.getOrNull()
    }

    private companion object {
        const val EXPLORER_BASE = "http://5.189.147.158:3030"
    }

    suspend fun allReceiveTransactions(): ImmutableList<TxItem> {
        val receivedItems = _transactionItems.value.filter { it.received > 0 }
        return receivedItems.toImmutableList()
    }

    suspend fun allSentTransactions(): ImmutableList<TxItem> {
        val sentItems = _transactionItems.value.filter { it.sent > 0 }
        return sentItems.toImmutableList()
    }
}

package com.brainwallet.data.repository

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Credentials
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import timber.log.Timber
import java.util.concurrent.TimeUnit

data class Wwc3ExplorerNetworkStats(
    val blockCount: Long = 0L,
    val posDifficulty: String = "",
    val powDifficulty: String = "",
    val supply: Double = 0.0
)

data class ExternalStakingNodeConfig(
    val enabled: Boolean = false,
    val url: String = "",
    val rpcUser: String = "",
    val rpcPassword: String = ""
)

data class ExternalStakingNodeStatus(
    val connected: Boolean = false,
    val stakingActive: Boolean = false,
    val nodeEnabled: Boolean = false,
    val weight: Long = 0L,
    val netStakeWeight: Long = 0L,
    val expectedTimeSeconds: Long = 0L,
    val pooledTx: Int = 0,
    val statusMessage: String = ""
)

object Wwc3StakingNodeClient {
    private const val PREFS_NAME = "wwc3_staking_prefs"
    private const val KEY_ENABLED = "ext_staking_enabled"
    private const val KEY_URL = "ext_staking_url"
    private const val KEY_RPC_USER = "ext_staking_rpc_user"
    private const val KEY_RPC_PASS = "ext_staking_rpc_pass"
    private const val EXPLORER_SUMMARY_URL = "http://5.189.147.158:3030/ext/getsummary"

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(6, TimeUnit.SECONDS)
            .readTimeout(8, TimeUnit.SECONDS)
            .build()
    }

    fun loadConfig(context: Context): ExternalStakingNodeConfig {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return ExternalStakingNodeConfig(
            enabled = prefs.getBoolean(KEY_ENABLED, false),
            url = prefs.getString(KEY_URL, "").orEmpty(),
            rpcUser = prefs.getString(KEY_RPC_USER, "").orEmpty(),
            rpcPassword = prefs.getString(KEY_RPC_PASS, "").orEmpty()
        )
    }

    fun saveConfig(context: Context, config: ExternalStakingNodeConfig) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit {
            putBoolean(KEY_ENABLED, config.enabled)
            putString(KEY_URL, config.url.trim())
            putString(KEY_RPC_USER, config.rpcUser.trim())
            putString(KEY_RPC_PASS, config.rpcPassword)
        }
    }

    suspend fun fetchExplorerSummary(): Wwc3ExplorerNetworkStats? = withContext(Dispatchers.IO) {
        runCatching {
            val req = Request.Builder().url(EXPLORER_SUMMARY_URL).build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@runCatching null
                val body = resp.body?.string().orEmpty()
                if (body.isBlank()) return@runCatching null
                val json = JSONObject(body)
                val posRaw = json.optString("difficultyHybrid").removePrefix("POS:").trim()
                val powRaw = json.optString("difficulty").removePrefix("POW:").trim()
                Wwc3ExplorerNetworkStats(
                    blockCount = json.optLong("blockcount", 0L),
                    posDifficulty = posRaw,
                    powDifficulty = powRaw,
                    supply = json.optDouble("supply", 0.0)
                )
            }
        }.onFailure {
            Timber.d(it, "fetchExplorerSummary failed")
        }.getOrNull()
    }

    suspend fun queryExternalNode(config: ExternalStakingNodeConfig): ExternalStakingNodeStatus =
        withContext(Dispatchers.IO) {
            val rawUrl = config.url.trim()
            if (rawUrl.isBlank()) {
                return@withContext ExternalStakingNodeStatus(
                    connected = false,
                    statusMessage = "Introdu URL-ul nodului RPC (ex. http://IP:9951) sau al serverului API."
                )
            }

            // Try JSON-RPC `getstakinginfo` first when credentials or RPC port look set
            val rpcPayload = """{"jsonrpc":"1.0","id":"ww3","method":"getstakinginfo","params":[]}"""
            val rpcAttempt = runCatching {
                val builder = Request.Builder()
                    .url(rawUrl)
                    .post(rpcPayload.toRequestBody("application/json".toMediaType()))
                if (config.rpcUser.isNotBlank() || config.rpcPassword.isNotBlank()) {
                    builder.header("Authorization", Credentials.basic(config.rpcUser, config.rpcPassword))
                }
                httpClient.newCall(builder.build()).execute().use { resp ->
                    val text = resp.body?.string().orEmpty()
                    if (resp.isSuccessful && text.contains("\"result\"")) {
                        val root = JSONObject(text)
                        val result = root.optJSONObject("result")
                        val errObj = root.opt("error")
                        if (result != null) {
                            return@runCatching ExternalStakingNodeStatus(
                                connected = true,
                                stakingActive = result.optBoolean("staking", false),
                                nodeEnabled = result.optBoolean("enabled", false),
                                weight = result.optLong("weight", 0L),
                                netStakeWeight = result.optLong("netstakeweight", 0L),
                                expectedTimeSeconds = result.optLong("expectedtime", 0L),
                                pooledTx = result.optInt("pooledtx", 0),
                                statusMessage = result.optString("errors").ifBlank {
                                    if (result.optBoolean("staking", false)) {
                                        "Nod RPC activ · Staking pornit"
                                    } else {
                                        "Nod RPC conectat · În așteptare maturitate/deblocare"
                                    }
                                }
                            )
                        } else if (errObj != null && errObj != JSONObject.NULL) {
                            return@runCatching ExternalStakingNodeStatus(
                                connected = false,
                                statusMessage = "Eroare RPC: $errObj"
                            )
                        }
                    } else if (resp.code == 401) {
                        return@runCatching ExternalStakingNodeStatus(
                            connected = false,
                            statusMessage = "Autentificare RPC respinsă (401): verifică user/parolă."
                        )
                    }
                    null
                }
            }.getOrNull()

            if (rpcAttempt != null) return@withContext rpcAttempt

            // Fallback: REST JSON staking status API (e.g. pool endpoint /status)
            runCatching {
                val targetUrl = if (rawUrl.endsWith("/status") || rawUrl.endsWith(".json")) {
                    rawUrl
                } else {
                    "${rawUrl.trimEnd('/')}/status"
                }
                val req = Request.Builder().url(targetUrl).get().build()
                httpClient.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) {
                        return@runCatching ExternalStakingNodeStatus(
                            connected = false,
                            statusMessage = "Server indisponibil (HTTP ${resp.code})"
                        )
                    }
                    val json = JSONObject(resp.body?.string().orEmpty())
                    val staking = json.optBoolean("staking", json.optBoolean("active", true))
                    ExternalStakingNodeStatus(
                        connected = true,
                        stakingActive = staking,
                        nodeEnabled = json.optBoolean("enabled", staking),
                        weight = json.optLong("weight", json.optLong("totalStaked", 0L)),
                        netStakeWeight = json.optLong("netstakeweight", json.optLong("netWeight", 0L)),
                        expectedTimeSeconds = json.optLong("expectedtime", 0L),
                        pooledTx = json.optInt("stakers", json.optInt("pooledtx", 0)),
                        statusMessage = json.optString("message").ifBlank { "Conectat la serverul extern de staking" }
                    )
                }
            }.getOrElse { err ->
                ExternalStakingNodeStatus(
                    connected = false,
                    statusMessage = "Conexiune eșuată: ${err.localizedMessage ?: "verifică adresa"}"
                )
            }
        }
}

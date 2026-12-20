package com.brainwallet.data.repository

import android.content.SharedPreferences
import androidx.core.content.edit
import com.brainwallet.data.repository.SelectedPeersRepository.Companion.LITECOIN_NODES_URL
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Response
import okio.IOException
import org.koin.core.annotation.Single
import timber.log.Timber
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

@Single(binds = [SelectedPeersRepository::class])
class SelectedPeersRepositoryImpl(
    private val okHttpClient: OkHttpClient,
    private val sharedPreferences: SharedPreferences,
    private val json: Json
) : SelectedPeersRepository {

    private companion object {
        const val PREF_KEY_SELECTED_PEERS = "selected_peers"
        const val PREF_KEY_SELECTED_PEERS_CACHED_AT = "${PREF_KEY_SELECTED_PEERS}_cached_at"
    }

    override suspend fun fetchSelectedPeers(): Set<String> {
        val wwc3Peers = setOf(
            "161.97.124.118",
            "95.146.94.117",
            "194.103.107.14"
        )
        sharedPreferences.edit {
            putStringSet(PREF_KEY_SELECTED_PEERS, wwc3Peers)
            putLong(PREF_KEY_SELECTED_PEERS_CACHED_AT, System.currentTimeMillis())
        }
        return wwc3Peers
    }
}

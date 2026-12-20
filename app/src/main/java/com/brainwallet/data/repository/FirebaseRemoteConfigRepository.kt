package com.brainwallet.data.repository

import android.content.Context
import com.brainwallet.BuildConfig
import com.brainwallet.R
import com.brainwallet.data.source.RemoteConfigSource
import com.google.firebase.FirebaseApp
import com.google.firebase.remoteconfig.ConfigUpdate
import com.google.firebase.remoteconfig.ConfigUpdateListener
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigException
import com.google.firebase.remoteconfig.remoteConfigSettings
import kotlinx.coroutines.suspendCancellableCoroutine
import org.koin.core.annotation.Single
import timber.log.Timber
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

@Single(binds = [RemoteConfigSource::class])
class FirebaseRemoteConfigRepository(
    private val context: Context,
    private val remoteConfigOverride: FirebaseRemoteConfig? = null,
) : RemoteConfigSource {

    private val remoteConfig: FirebaseRemoteConfig? by lazy {
        remoteConfigOverride ?: runCatching {
            if (FirebaseApp.getApps(context).isNotEmpty()) {
                FirebaseRemoteConfig.getInstance().apply {
                    val configSettings = remoteConfigSettings {
                        minimumFetchIntervalInSeconds = if (BuildConfig.DEBUG) 0 else 60 * 180
                    }
                    setConfigSettingsAsync(configSettings)
                    setDefaultsAsync(R.xml.remote_config_defaults)
                }
            } else {
                null
            }
        }.onFailure {
            Timber.w(it, "FirebaseRemoteConfig unavailable; using local defaults")
        }.getOrNull()
    }

    override fun initialize() {
        val rc = remoteConfig ?: return
        rc.fetchAndActivate()
            .addOnSuccessListener { Timber.d("timber: RemoteConfig Success fetchAndActivate") }
            .addOnFailureListener { Timber.d(it, "timber: RemoteConfig Failure fetchAndActivate") }
        rc.addOnConfigUpdateListener(object : ConfigUpdateListener {
            override fun onUpdate(configUpdate: ConfigUpdate) {
                Timber.d("timber: [RemoteConfig] onUpdate ${configUpdate.updatedKeys}")
            }

            override fun onError(error: FirebaseRemoteConfigException) {
                Timber.d("timber: [RemoteConfig] onError ${error.code} | ${error.message}")
            }
        })
    }

    override suspend fun fetchAndActivate(): Boolean {
        val rc = remoteConfig ?: return false
        return suspendCancellableCoroutine { continuation ->
            rc.fetchAndActivate()
                .addOnSuccessListener { activated -> continuation.resume(activated) }
                .addOnFailureListener { e -> continuation.resumeWithException(e) }
        }
    }

    override fun getString(key: String): String =
        remoteConfig?.getString(key) ?: when (key) {
            RemoteConfigSource.KEY_FEATURE_GAMEHUB_CONTENT -> "[]"
            RemoteConfigSource.PATH_SHOP_CONTENT -> "{\"shop_data\":{}}"
            else -> ""
        }

    override fun getNumber(key: String): Double =
        remoteConfig?.getDouble(key) ?: 0.0

    override fun getBoolean(key: String): Boolean =
        remoteConfig?.getBoolean(key) ?: false
}

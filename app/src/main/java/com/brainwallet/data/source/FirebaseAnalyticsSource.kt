package com.brainwallet.data.source

import android.content.Context
import android.os.Bundle
import com.google.firebase.FirebaseApp
import com.google.firebase.analytics.FirebaseAnalytics
import org.koin.core.annotation.Single
import timber.log.Timber

@Single
class FirebaseAnalyticsSource(
    private val context: Context,
    private val analyticsOverride: FirebaseAnalytics? = null,
) : AnalyticsSource {

    private val analytics: FirebaseAnalytics? by lazy {
        analyticsOverride ?: runCatching {
            if (FirebaseApp.getApps(context).isNotEmpty()) {
                FirebaseAnalytics.getInstance(context)
            } else {
                null
            }
        }.onFailure {
            Timber.w(it, "FirebaseAnalytics unavailable; analytics disabled")
        }.getOrNull()
    }

    override fun logEvent(event: String) {
        analytics?.logEvent(event, null)
    }

    override fun logEventWithParams(event: String, params: Map<String, Any?>) {
        val client = analytics ?: return
        val bundle = Bundle().apply {
            params.forEach { (key, value) ->
                when (value) {
                    is String -> putString(key, value)
                    is Int -> putInt(key, value)
                    is Long -> putLong(key, value)
                    is Double -> putDouble(key, value)
                    is Boolean -> putBoolean(key, value)
                }
            }
        }
        client.logEvent(event, bundle)
    }
}

package com.brainwallet.tools.manager;

import android.content.Context;
import android.os.Bundle;

import com.brainwallet.constants.BWConstants;
import com.google.firebase.FirebaseApp;
import com.google.firebase.analytics.FirebaseAnalytics;

import timber.log.Timber;

public final class AnalyticsManager {

    private static FirebaseAnalytics instance;

    private AnalyticsManager() {
        // NO-OP
    }

    public static void init(Context context) {
        try {
            if (!FirebaseApp.getApps(context).isEmpty()) {
                instance = FirebaseAnalytics.getInstance(context);
            }
        } catch (Throwable t) {
            Timber.w(t, "FirebaseAnalytics unavailable; analytics disabled");
        }
    }

    public static Object logCustomEvent(@BWConstants.Event String customEvent) {
        if (instance != null) {
            instance.logEvent(customEvent, null);
        }
        return null;
    }

    public static Object logCustomAdHocEvent(String adHocEvent, Bundle params) {
        if (instance != null) {
            instance.logEvent(adHocEvent, params);
        }
        return null;
    }

    public static void logCustomEventWithParams(@BWConstants.Event String customEvent, Bundle params) {
        if (instance != null) {
            instance.logEvent(customEvent, params);
        }
    }
}

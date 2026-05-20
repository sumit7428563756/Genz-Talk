package com.genz.genztalks.helper;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.genz.genztalks.activities.call.ChatCallActivity;
import com.genz.genztalks.activities.call.IncomingCallActivity;
import com.genz.genztalks.utils.socket.SocketManager;
import com.genz.genztalks.utils.webtrc.CallManager;
import com.genz.genztalks.utils.webtrc.CallStateManager;

public class AppLifecycleTracker implements Application.ActivityLifecycleCallbacks {

    private static int activityReferences = 0;
    private static boolean isActivityChangingConfigurations = false;

    public static boolean isAppInForeground() {
        return activityReferences > 0 && !isActivityChangingConfigurations;
    }

    @Override
    public void onActivityStarted(Activity activity) {
        if (++activityReferences == 1 && !isActivityChangingConfigurations) {
            // App enters foreground

            if (CallManager.getInstance() != null) {
                CallManager.getInstance().start();
            }

        }
    }

    @Override
    public void onActivityStopped(Activity activity) {

        isActivityChangingConfigurations = activity.isChangingConfigurations();

        if (--activityReferences == 0 && !isActivityChangingConfigurations) {

            if (activity instanceof ChatCallActivity ||
                    activity instanceof IncomingCallActivity) {

                return;
            }

            CallStateManager state = CallStateManager.getInstance();
            state.load(activity);

            // IMPORTANT:
            if (state.isCallActive) {
                return;
            }

            if (CallManager.getInstance() != null) {
                CallManager.getInstance().stop();
            }
        }
    }

    // Empty overrides
    @Override public void onActivityCreated(Activity activity, Bundle bundle) {}
    @Override public void onActivityResumed(Activity activity) {}
    @Override public void onActivityPaused(Activity activity) {}
    @Override public void onActivitySaveInstanceState(Activity activity, Bundle bundle) {}


    @Override public void onActivityDestroyed(Activity activity) {}
}
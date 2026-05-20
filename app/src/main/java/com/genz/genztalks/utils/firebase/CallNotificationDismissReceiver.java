package com.genz.genztalks.utils.firebase;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import androidx.core.app.NotificationManagerCompat;

import com.genz.genztalks.utils.webtrc.CallStateManager;

public class CallNotificationDismissReceiver extends BroadcastReceiver {

    public void onReceive(Context context, Intent intent) {

        Log.d("CALL_DISMISS", "Notification dismissed → cleanup");

        context.stopService(new Intent(context, CallRingtoneService.class));

        CallStateManager state = CallStateManager.getInstance();
        state.isCallActive = false;
        state.isCallEnded = true;
        state.currentCallId = null;
        state.save(context);
    }
}
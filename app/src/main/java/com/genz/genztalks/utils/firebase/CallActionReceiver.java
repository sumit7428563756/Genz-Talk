package com.genz.genztalks.utils.firebase;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.core.app.NotificationManagerCompat;

import com.genz.genztalks.activities.call.AudioCallActivity;
import com.genz.genztalks.activities.call.ChatCallActivity;
import com.genz.genztalks.activities.call.IncomingCallActivity;
import com.genz.genztalks.utils.SharedPref;
import com.genz.genztalks.utils.socket.SocketManager;

import org.json.JSONObject;

import dagger.hilt.android.AndroidEntryPoint;


@AndroidEntryPoint
public class CallActionReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {


        String token = SharedPref.getInstance(context).getToken();

        String action = intent.getStringExtra("action");
        int callerId = intent.getIntExtra("USER_ID", -1);
        String source = intent.getStringExtra("SOURCE");

        Log.d("CALL_ACTION", "action = " + action + " callerId = " + callerId);

        if (callerId <= 0) return;

        try {
            JSONObject obj = new JSONObject();
            obj.put("callerId", callerId);

            if ("accept".equals(action)) {

                context.stopService(new Intent(context, CallRingtoneService.class));

                if (!SocketManager.getInstance().isConnected()) {
                    SocketManager.getInstance().connect(token);
                }


                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                    SocketManager.getInstance().emit("call:accept", obj);
                }, 500);

                Intent i;

                if ("chat".equals(source)) {
                    i = new Intent(context, ChatCallActivity.class);
                } else {
                    i = new Intent(context, AudioCallActivity.class);
                }

                i.putExtra("USER_ID", callerId);
                i.putExtra("IS_INCOMING", true);
                i.putExtra("IS_RECEIVER", true);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

                context.startActivity(i);

            } else if ("reject".equals(action)) {

                if (!SocketManager.getInstance().isConnected()) {
                    SocketManager.getInstance().connect(token);
                }

                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                    SocketManager.getInstance().emit("call:reject", obj);
                }, 300);

            }


            NotificationManagerCompat.from(context)
                    .cancel(MyFirebaseMessagingService.CALL_NOTIFICATION_ID);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
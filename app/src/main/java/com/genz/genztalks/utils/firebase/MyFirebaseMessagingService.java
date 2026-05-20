package com.genz.genztalks.utils.firebase;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.TaskStackBuilder;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.media.AudioAttributes;
import android.media.RingtoneManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresPermission;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.app.Person;

import com.genz.genztalks.R;
import com.genz.genztalks.activities.call.AudioCallActivity;
import com.genz.genztalks.activities.call.ChatCallActivity;
import com.genz.genztalks.activities.call.IncomingCallActivity;
import com.genz.genztalks.activities.chat.ChatActivity;
import com.genz.genztalks.activities.notification.NotificationActivity;
import com.genz.genztalks.helper.AppLifecycleTracker;
import com.genz.genztalks.helper.NotificationHandler;
import com.genz.genztalks.utils.SharedPref;
import com.genz.genztalks.utils.socket.SocketManager;
import com.genz.genztalks.utils.webtrc.CallStateManager;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import java.util.Map;


public class MyFirebaseMessagingService extends FirebaseMessagingService {
    public static final int CALL_NOTIFICATION_ID = 1;

    @SuppressLint("WrongThread")
    @Override
    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    public void onMessageReceived(@NonNull RemoteMessage message) {

        super.onMessageReceived(message);

        Map<String, String> data = message.getData();

        Log.e("FCM_ALL", "FULL MESSAGE: " + message.getData());


        String types = data.get("type");
        String reason = data.get("reason");

        if ("call_ended".equals(types)) {

            Log.d("CALL_END", "Call ended received from FCM");

            // ==== FIX: Don't end if reason is "disconnected" - might be temporary ====
            // Only end if reason is "ended", "rejected", "busy", "missed"
            if ("disconnected".equals(reason)) {
                Log.d("CALL_END", "Ignoring server disconnected - waiting for reconnect");
                // Don't update CallStateManager - let WebRTC handle it
                return;
            }

            stopService(new Intent(this, CallRingtoneService.class));

            NotificationManagerCompat.from(this).cancel(CALL_NOTIFICATION_ID);

            CallStateManager callState = CallStateManager.getInstance();
            callState.isCallActive = false;
            callState.isCallEnded = true;
            callState.currentCallId = null;
            callState.save(this);

            Log.d("CALL_END", "Call cleaned up successfully");

            return;
        }


        if (data != null && "incoming_call".equals(data.get("type"))) {


            String token = SharedPref.getInstance(this).getToken();


            if (!SocketManager.getInstance().isConnected()) {
                SocketManager.getInstance().connect(token);
            }

            CallStateManager callState = CallStateManager.getInstance();
            callState.load(this);


            String callerName = data.get("caller_name");
            String callerIdStr = data.get("caller_id");
            String channelId = data.get("channel_id");
            String callType = data.get("call_type");
            String source = data.get("source");


            if (source == null || source.isEmpty()) {
                source = "gt";
            }

            callState.currentCallId = channelId;
            callState.isCallActive = true;
            callState.isCallEnded = false;
            callState.save(this);


            Log.d("CALL_FCM_PARSED", "callerName = " + callerName);
            Log.d("CALL_FCM_PARSED", "callerId = " + callerIdStr);
            Log.d("CALL_FCM_PARSED", "channelId = " + channelId);
            Log.d("CALL_FCM_PARSED", "callType = " + callType);
            Log.d("CALL_FCM_PARSED", "source = " + source);

            int callerId = -1;

            try {
                if (callerIdStr != null && !callerIdStr.isEmpty()) {
                    callerId = Integer.parseInt(callerIdStr);
                }
            } catch (Exception e) {
                Log.e("CALL_FCM", "Invalid caller_id");
            }

            Intent fullScreenIntent = new Intent(this, IncomingCallActivity.class);
            fullScreenIntent.putExtra("caller_name", callerName);
            fullScreenIntent.putExtra("channel_id", channelId);
            fullScreenIntent.putExtra("call_type", callType);
            fullScreenIntent.putExtra("SOURCE", source);
            fullScreenIntent.putExtra("CALLER_ID", callerId);

            fullScreenIntent.addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TOP |
                            Intent.FLAG_ACTIVITY_SINGLE_TOP
            );


            if (channelId == null || channelId.isEmpty()) {
                Log.e("CALL_FCM", "channel_id missing");
                return;
            }

            Intent serviceIntent = new Intent(this, CallRingtoneService.class);

            boolean isForeground = AppLifecycleTracker.isAppInForeground();


            if (!isForeground) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    startForegroundService(serviceIntent);
                } else {
                    startService(serviceIntent);
                }
            }


            if (isForeground) {


                stopService(new Intent(this, CallRingtoneService.class));

                Log.d("CALL_FCM", "App in foreground → open call screen directly");

                Intent intent = new Intent(this, IncomingCallActivity.class);
                intent.putExtra("caller_name", callerName);
                intent.putExtra("channel_id", channelId);
                intent.putExtra("call_type", callType);
                intent.putExtra("SOURCE", source);
                intent.putExtra("CALLER_ID", callerId);

                intent.addFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK |
                                Intent.FLAG_ACTIVITY_CLEAR_TOP |
                                Intent.FLAG_ACTIVITY_SINGLE_TOP
                );

                startActivity(intent);

            } else {


                Log.d("CALL_FCM", "App in background → show notification");

                Intent serviceIntents = new Intent(this, CallRingtoneService.class);

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    startForegroundService(serviceIntents);
                } else {
                    startService(serviceIntents);
                }


                showIncomingCallNotification(
                        callerName,
                        channelId,
                        callType,
                        source,
                        callerId,
                        true
                );
//                new Handler(Looper.getMainLooper()).postDelayed(() -> {
//                    startActivity(fullScreenIntent);
//                }, 300);

            }

            return;
        }


        PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
        if (pm != null && !pm.isInteractive()) {
            PowerManager.WakeLock wl = pm.newWakeLock(
                    PowerManager.SCREEN_BRIGHT_WAKE_LOCK |
                            PowerManager.ACQUIRE_CAUSES_WAKEUP |
                            PowerManager.ON_AFTER_RELEASE,
                    "app:callWakeLock"
            );
            wl.acquire(3000);
        }


        Log.d("FCM", "Data received = " + message.getData());
        Log.d("FCM_SERVICE", "onMessageReceived called");
        Log.d("FCM_SERVICE", "Data Payload: " + message.getData());
        Log.d("FCM_SERVICE", "Raw Message = " + message);

        if (message.getNotification() != null) {
            Log.d("FCM_SERVICE", "Notification payload exists");
            Log.d("FCM_SERVICE", "notification.title = " + message.getNotification().getTitle());
            Log.d("FCM_SERVICE", "notification.body = " + message.getNotification().getBody());
        } else {
            Log.d("FCM_SERVICE", "No notification payload");
        }

        String title = message.getData().get("title");
        if (title == null || title.isEmpty()) {
            if (message.getNotification() != null &&
                    message.getNotification().getTitle() != null) {
                title = message.getNotification().getTitle();
            } else {
                title = "New Notification";
            }
        }

        String body = message.getData().get("body");
        if (body == null || body.isEmpty()) {
            if (message.getNotification() != null &&
                    message.getNotification().getBody() != null) {
                body = message.getNotification().getBody();
            } else {
                body = "";
            }
        }

        Log.d("FCM_SERVICE", "Final TITLE used = " + title);


        NotificationHandler.getInstance().pendingNotificationTitle.postValue(title);

        String type = message.getData().get("type");
        String senderName = message.getData().get("sender_name");

        String senderIdStr = message.getData().get("sender_id");
        int senderId = -1;


        try {
            if (senderIdStr != null && !senderIdStr.isEmpty()) {
                senderId = Integer.parseInt(senderIdStr);
            }
        } catch (Exception e) {
            Log.e("FCM_ERROR", "Invalid senderId: " + senderIdStr);
        }

        if ("incoming_call".equals(type)) {
            Log.d("FCM_BLOCK", "Incoming call blocked from normal notification flow");
            return;
        }

        boolean isForeground = AppLifecycleTracker.isAppInForeground();

        if (isForeground) {

            Log.d("FCM", "App in foreground → skip notification");


            if ("chat_message".equals(type)) {

                NotificationHandler.getInstance().incomingMessage.postValue(body);

            } else if ("missed_call".equals(type)) {

                NotificationHandler.getInstance().missedCall.postValue(senderId);

            } else {

                NotificationHandler.getInstance().generalNotification.postValue(title);

            }

        } else {

            if ("incoming_call".equals(type)) {
                Log.d("FCM_BLOCK", "Blocked incoming_call from showNotification()");
                return;
            }
            showNotification(title, body, type, senderId, senderName);
        }
    }


    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    private void showNotification(String title, String body,
                                  String type,
                                  int senderId,
                                  String senderName) {
        Log.d("FCM_SERVICE", "showNotification called with title=" + title);


        Log.d("FCM_DEBUG_TYPE", "==============================");
        Log.d("FCM_DEBUG_TYPE", "showNotification() CALLED");
        Log.d("FCM_DEBUG_TYPE", "RAW type = " + type);

        if (type != null) {
            Log.d("FCM_DEBUG_TYPE", "TRIMMED type = " + type.trim());
            Log.d("FCM_DEBUG_TYPE", "LOWER type = " + type.trim().toLowerCase());
            Log.d("FCM_DEBUG_TYPE", "length = " + type.length());
        } else {
            Log.d("FCM_DEBUG_TYPE", "type is NULL ");
        }

        if ("incoming_call".equals(type)) {
            Log.d("FCM_FIX", "Prevented incoming_call in showNotification()");
            return;
        }

        if ("call_ended".equals(type)) {
            Log.d("FCM_FIX", "Ignoring call_ended notification");
            return;
        }

        NotificationManager manager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);

        String channelId;

        if ("chat_message".equals(type)) {
            channelId = "chat_channel";
        } else if ("missed_call".equals(type)) {
            channelId = "call_channel";
        } else {
            channelId = "system_channel";
        }


        Log.d("FCM_CLICK_DEBUG", "receiverId = " + senderId);
        Log.d("FCM_CLICK_DEBUG", "type = " + type);

        // Create channel for Android 8+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    channelId,
                    "Default Notifications",
                    NotificationManager.IMPORTANCE_HIGH
            );

            channel.setImportance(NotificationManager.IMPORTANCE_HIGH);
            channel.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
            channel.setBypassDnd(true);
            channel.enableVibration(true);
            channel.setSound(
                    RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE),
                    new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
                            .build()
            );
            channel.enableLights(true);
            manager.createNotificationChannel(channel);
        }


        Intent intent;

        if ("chat_message".equals(type)) {

            Log.d("FCM", "Opening ChatActivity");

            intent = new Intent(this, ChatActivity.class);

            if (senderId > 0) {
                intent.putExtra("receiverId", senderId);
            } else {
                Log.e("FCM", "Invalid senderId → Chat won't open");
            }

            intent.putExtra("sender_name", senderName);

        } else if ("missed_call".equals(type)) {

            Log.d("FCM", "Opening ChatActivity (Missed Call)");

            intent = new Intent(this, ChatActivity.class);

            if (senderId > 0) {
                intent.putExtra("receiverId", senderId);
                intent.putExtra("type", type);
            }

            intent.putExtra("isMissedCall", true);

        } else {

            Log.d("FCM", "Opening NotificationActivity");

            intent = new Intent(this, NotificationActivity.class);
            intent.putExtra("notification_title", title);
            intent.putExtra("type", type);
        }
        intent.setFlags(
                Intent.FLAG_ACTIVITY_CLEAR_TOP |
                        Intent.FLAG_ACTIVITY_SINGLE_TOP
        );


        Log.d("FCM_SERVICE", "Intent created with extra notification_title=" + title);
        Log.d("FCM_DEBUG", "Type = " + type);
        Log.d("FCM_DEBUG", "senderId = " + senderId);


        int requestCode = (int) (System.currentTimeMillis() & 0xfffffff);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                this,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        Log.d("FCM_SERVICE", "PendingIntent created");

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, channelId)
                .setSmallIcon(R.drawable.logo)
                .setContentTitle(title)
                .setContentText(body)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setCategory(NotificationCompat.CATEGORY_MESSAGE)
                .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
                .setOnlyAlertOnce(false)
                .setContentIntent(pendingIntent)
                .setGroup(null);


        Log.d("FCM_SERVICE", "Sending Notification...");

        NotificationManagerCompat.from(this).notify(
                (int) System.currentTimeMillis(),
                builder.build()
        );
    }

    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    private void showIncomingCallNotification(
            String callerName,
            String channelId,
            String callType,
            String source,
            int callerId,
            boolean isFullScreen
    ) {

        String channelIdStr = "call_channel";

        NotificationManager manager =
                (NotificationManager) getSystemService(NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    channelIdStr,
                    "Incoming Calls",
                    NotificationManager.IMPORTANCE_HIGH
            );

            channel.setDescription("Incoming call alerts");
            channel.setImportance(NotificationManager.IMPORTANCE_HIGH);
            channel.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
            channel.setSound(null, null);
            channel.setBypassDnd(true);
            channel.enableVibration(false);

            manager.createNotificationChannel(channel);
        }


        Intent fullScreenIntent = new Intent(this, IncomingCallActivity.class);
        fullScreenIntent.putExtra("caller_name", callerName);
        fullScreenIntent.putExtra("channel_id", channelId);
        fullScreenIntent.putExtra("call_type", callType);
        fullScreenIntent.putExtra("SOURCE", source);
        fullScreenIntent.putExtra("CALLER_ID", callerId);

        fullScreenIntent.addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TOP |
                        Intent.FLAG_ACTIVITY_SINGLE_TOP
        );

        PendingIntent fullScreenPendingIntent = PendingIntent.getActivity(
                this,
                (int) System.currentTimeMillis(),
                fullScreenIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
//        Intent answerIntent;
//
//        if ("gt".equals(source)) {
//            answerIntent = new Intent(this, AudioCallActivity.class);
//        } else {
//            answerIntent = new Intent(this, ChatCallActivity.class);
//        }
//
//
//        answerIntent.putExtra("USER_ID", callerId);
//
//        answerIntent.setFlags(
//                Intent.FLAG_ACTIVITY_NEW_TASK |
//                        Intent.FLAG_ACTIVITY_CLEAR_TOP
//        );


        Intent answerIntent = new Intent(this, CallActionReceiver.class);
        answerIntent.putExtra("action", "accept");
        answerIntent.putExtra("USER_ID", callerId);
        answerIntent.putExtra("SOURCE", source);

        PendingIntent answerPendingIntent = PendingIntent.getBroadcast(
                this,
                ("answer_" + channelId).hashCode(),
                answerIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );


//        PendingIntent answerPendingIntent = PendingIntent.getActivity(
//                this,
//                ("answer_" + channelId).hashCode(),
//                answerIntent,
//                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
//        );

//        Intent declineIntent = new Intent(this, IncomingCallActivity.class);
//        declineIntent.putExtra("caller_name", callerName);
//        declineIntent.putExtra("channel_id", channelId);
//        declineIntent.putExtra("call_type", callType);
//        declineIntent.putExtra("SOURCE", source);
//        declineIntent.putExtra("CALLER_ID", callerId);
//        declineIntent.putExtra("action", "reject");
//        declineIntent.addFlags(
//                Intent.FLAG_ACTIVITY_NEW_TASK |
//                        Intent.FLAG_ACTIVITY_CLEAR_TOP |
//                        Intent.FLAG_ACTIVITY_SINGLE_TOP
//        );


        Intent declineIntent = new Intent(this, CallActionReceiver.class);
        declineIntent.putExtra("action", "reject");
        declineIntent.putExtra("USER_ID", callerId);

        PendingIntent declinePendingIntent = PendingIntent.getBroadcast(
                this,
                ("decline_" + channelId).hashCode(),
                declineIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        SpannableString declineLabel = new SpannableString("Decline");
        declineLabel.setSpan(
                new ForegroundColorSpan(Color.parseColor("#E53935")),
                0,
                declineLabel.length(),
                SpannableString.SPAN_EXCLUSIVE_EXCLUSIVE
        );
        SpannableString answerLabel = new SpannableString("Answer");
        answerLabel.setSpan(
                new ForegroundColorSpan(Color.parseColor("#43A047")),
                0,
                answerLabel.length(),
                SpannableString.SPAN_EXCLUSIVE_EXCLUSIVE
        );

        @SuppressLint("NotificationTrampoline") NotificationCompat.Builder builder =
                new NotificationCompat.Builder(this, channelIdStr)
                        .setSmallIcon(R.drawable.logo)
                        .setContentTitle("Incoming Call")
                        .setContentText(callerName + " is calling...")
                        .setPriority(NotificationCompat.PRIORITY_MAX)
                        .setCategory(NotificationCompat.CATEGORY_CALL)
                        .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                        .setOngoing(true)
                        .setAutoCancel(false)
                        .setSound(null)
                        .setOnlyAlertOnce(false)
                        .setDeleteIntent(getDeleteIntent())
                        .setFullScreenIntent(fullScreenPendingIntent, true)
                        .addAction(R.drawable.call_end, declineLabel, declinePendingIntent)
                        .addAction(R.drawable.call, answerLabel, answerPendingIntent);

        Notification notification = builder.build();
        notification.flags |= Notification.FLAG_NO_CLEAR;

        NotificationManagerCompat.from(this)
                .notify(CALL_NOTIFICATION_ID, notification);
    }

    private PendingIntent getDeleteIntent() {
        Intent intent = new Intent(this, CallNotificationDismissReceiver.class);
        return PendingIntent.getBroadcast(
                this,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
    }
}
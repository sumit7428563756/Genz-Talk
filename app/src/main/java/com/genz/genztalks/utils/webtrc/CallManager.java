package com.genz.genztalks.utils.webtrc;

import android.content.Context;
import android.content.Intent;
import android.util.Log;

import com.genz.genztalks.activities.call.IncomingCallActivity;
import com.genz.genztalks.helper.AppLifecycleTracker;
import com.genz.genztalks.utils.socket.SocketListener;
import com.genz.genztalks.utils.socket.SocketManager;

import org.json.JSONObject;

public class CallManager implements SocketListener {

    private static CallManager instance;
    private Context context;

    private boolean started = false;

    private boolean isIncomingScreenOpen = false;

    private CallManager(Context context) {
        this.context = context.getApplicationContext();
    }

    public static synchronized CallManager init(Context context) {
        if (instance == null) {
            instance = new CallManager(context);
        }
        return instance;
    }




    public static CallManager getInstance() {
        return instance;
    }

    public void start() {

        if (started) return;

        started = true;

        Log.d("CallManager", "CallManager started");
        SocketManager.getInstance().addListener(this);
    }

    public void stop() {

        if (!started) return;

        started = false;

        Log.d("CallManager", "CallManager stopped");
        SocketManager.getInstance().removeListener(this);
    }


    @Override
    public void onIncomingCall(JSONObject data) {


        CallStateManager callState = CallStateManager.getInstance();
        callState.load(context);

        String channelId = data.optString("channel_id", "");

        if (callState.isCallActive) {
            Log.d("CALL_BLOCK", "Already handled by FCM → ignore socket");
            return;
        }

        if (channelId.equals(callState.currentCallId)) {
            Log.d("CALL_BLOCK", "Duplicate socket call ignored");
            return;
        }

        if (isIncomingScreenOpen) {
            Log.d("CALL_DEBUG", "Incoming screen already open");
            return;
        }

        isIncomingScreenOpen = true;

        Log.e("CALL_DEBUG", "CallManager received incoming call: " + data);

        try {

            int callerId = data.getInt("callerId");
            String callType = data.getString("callType");
            String callerName = data.optString("caller_name");
            String source = data.optString("source", "gt");

            Log.e("CALL_DEBUG", "Incoming data: " + data.toString());

            Intent intent = new Intent(context, IncomingCallActivity.class);
            intent.putExtra("CALLER_ID", callerId);
            intent.putExtra("CALL_TYPE", callType);
            intent.putExtra("caller_name", callerName);
            intent.putExtra("SOURCE", source);

            intent.addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_SINGLE_TOP |
                            Intent.FLAG_ACTIVITY_CLEAR_TOP
            );

//            if (!AppLifecycleTracker.isAppInForeground()) {
//                Log.d("CALL_BLOCK", "Socket ignored (app in background/killed)");
//                return;
//            }

            context.startActivity(intent);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

//    public void resetIncomingScreen() {
//        isIncomingScreenOpen = false;
//    }
    // unused
    @Override public void onConnected() {
        Log.d("CallManager", "Socket connected");
    }
    @Override public void onDisconnected() {}


    @Override
    public void onCreatorAvailable(JSONObject data) {
    }
    @Override
    public void onCallBusy(JSONObject data) {
    }

    @Override
    public void onCallConnected(JSONObject data) {

    }

    @Override
    public void onCallFailed(JSONObject data) {

    }

    @Override
    public void onUnreadCountsSync(JSONObject data) {

    }

    @Override public void onConnectError(String error) {}
    @Override public void onNewMessage(JSONObject data) {}
    @Override public void onUserStatus(JSONObject data) {}
    @Override public void onUserTyping(JSONObject data) {}
    @Override public void onMessageReadReceipt(JSONObject data) {}

    @Override
    public void onMessagesDelivered(JSONObject data) {

    }

    @Override
    public void onMessagesRead(JSONObject data) {

    }

    @Override
    public void onConversationRead(JSONObject data) {

    }

    @Override public void onCallAccepted(JSONObject data) {}
    @Override public void onCallRejected(JSONObject data) {}
    @Override public void onCallEnded(JSONObject data) {}
    @Override public void onCallOffer(JSONObject data) {}
    @Override public void onCallAnswer(JSONObject data) {}
    @Override public void onIceCandidate(JSONObject data) {}

    @Override
    public void onNotificationRemoved(JSONObject data) {

    }
}
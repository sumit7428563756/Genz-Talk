package com.genz.genztalks.utils.socket;

import org.json.JSONObject;

public interface SocketListener {

    void onConnected();
    void onDisconnected();
    void onConnectError(String error);

    void onNewMessage(JSONObject data);
    void onUserStatus(JSONObject data);
    void onUserTyping(JSONObject data);
    void onMessageReadReceipt(JSONObject data);

    void onMessagesDelivered(JSONObject data);
    void onMessagesRead(JSONObject data);
    void onConversationRead(JSONObject data);

    // CALL EVENTS
    void onIncomingCall(JSONObject data);
    void onCallAccepted(JSONObject data);
    void onCallRejected(JSONObject data);
    void onCallEnded(JSONObject data);
    void onCallBusy(JSONObject data);
    void onCallConnected(JSONObject data);
    void onCallFailed(JSONObject data);

    void onUnreadCountsSync(JSONObject data);

    void onCreatorAvailable(JSONObject data);
    // WEBRTC SIGNALING
    void onCallOffer(JSONObject data);
    void onCallAnswer(JSONObject data);
    void onIceCandidate(JSONObject data);
    //Notification remove
    void onNotificationRemoved(JSONObject data);
}

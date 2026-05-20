package com.genz.genztalks.utils.socket;

import android.util.Log;
import android.util.Pair;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import io.socket.client.IO;
import io.socket.client.Socket;

public class SocketManager {

    private static final String TAG = "SocketManager";
    private static SocketManager instance;
    private Socket socket;

    private final Set<SocketListener> listeners = new HashSet<>();
    private final HashMap<Integer, Integer> conversationUnread = new HashMap<>();


    /**
     * Emits issued while offline are delivered in order after the next successful connect.
     */
    private final List<Pair<String, JSONObject>> pendingEmits = new ArrayList<>();

    private static final int MAX_PENDING_EMITS = 64;

    private SocketManager() {
    }

    public static synchronized SocketManager getInstance() {
        if (instance == null) instance = new SocketManager();
        return instance;
    }

    public HashMap<Integer, Integer> getConversationUnread() {
        return conversationUnread;
    }

    public synchronized void addListener(SocketListener listener) {

        if (listener == null) {
            Log.e(TAG, "Tried to add null SocketListener");
            return;
        }
        Log.d(TAG, "Listener added: " + listener.getClass().getSimpleName());

        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public synchronized void removeListener(SocketListener listener) {

        if (listener == null) return;

        listeners.remove(listener);
    }

    private void notifyListeners(ListenerAction action) {

        Log.d(TAG, "Total listeners: " + listeners.size());

        List<SocketListener> copy = new ArrayList<>(listeners);

        for (SocketListener listener : copy) {

            if (listener == null) {
                Log.e(TAG, "Null listener detected");
                continue;
            }

            Log.d(TAG, "Notifying: " + listener.getClass().getSimpleName());

            try {
                action.call(listener);
            } catch (Exception e) {
                Log.e(TAG, "Listener error: " + e.getMessage());
            }
        }
    }

    private interface ListenerAction {
        void call(SocketListener listener);
    }


    public void connect(String token) {

        if (token == null || token.trim().isEmpty()) {
            Log.e(TAG, "Token is null, socket will not connect");
            return;
        }

        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        try {

            if (socket != null) {
                socket.off();
                socket.disconnect();
                socket = null;
            }

            IO.Options options = new IO.Options();
            options.reconnection = true;
            options.reconnectionAttempts = Integer.MAX_VALUE;
            options.reconnectionDelay = 2000;
            options.timeout = 20000;

            Map<String, String> authMap = new HashMap<>();
            authMap.put("token", token);
            options.auth = authMap;

            String SOCKET_URL = "https://genztalkapp.com";

            socket = IO.socket(SOCKET_URL, options);

            setupListeners();

            socket.connect();

            Log.d(TAG, "Socket connecting with auth token...");

        } catch (Exception e) {
            Log.e(TAG, "Socket connect exception: " + e.getMessage());
        }
    }


    private void setupListeners() {



        socket.on(Socket.EVENT_DISCONNECT, args -> {

            Log.d(TAG, "Socket Disconnected");

            notifyListeners(SocketListener::onDisconnected);
        });

        socket.on(Socket.EVENT_CONNECT_ERROR, args -> {

            Log.e(TAG, "Socket Connect Error: " + args[0]);

            notifyListeners(l -> l.onConnectError(args[0].toString()));
        });

        // ---------------- CHAT EVENTS ----------------

        //        socket.on("new_message", args -> {
        //
        //            JSONObject data = (JSONObject) args[0];
        //
        //            Log.d(TAG, "New Message: " + data);
        //
        //            notifyListeners(l -> l.onNewMessage(data));
        //        });


        socket.on("new_message", args -> {

            try {
                JSONObject data = (JSONObject) args[0];

                int senderId = data.optInt("sender_id");

                synchronized (conversationUnread) {
                    int current = conversationUnread.getOrDefault(senderId, 0);
                    conversationUnread.put(senderId, current + 1);
                }

                notifyListeners(l -> l.onNewMessage(data));

            } catch (Exception e) {
                Log.e(TAG, "new_message error", e);
            }
        });

        socket.on("user_status", args -> {

            JSONObject data = (JSONObject) args[0];

            notifyListeners(l -> l.onUserStatus(data));
        });

        socket.on("user_typing", args -> {

            JSONObject data = (JSONObject) args[0];

            notifyListeners(l -> l.onUserTyping(data));
        });

        socket.on("message_read_receipt", args -> {

            JSONObject data = (JSONObject) args[0];

            notifyListeners(l -> l.onMessageReadReceipt(data));
        });

        // ---------------- CALL EVENTS ----------------

        socket.on("call:incoming", args -> {

            JSONObject data = (JSONObject) args[0];

            Log.d("CALL_DEBUG", "Incoming call event received: " + data);

            notifyListeners(l -> l.onIncomingCall(data));
        });

        socket.on("call:accepted", args -> {

            JSONObject data = (JSONObject) args[0];

            notifyListeners(l -> l.onCallAccepted(data));
        });

        socket.on("call:rejected", args -> {

            JSONObject data = (JSONObject) args[0];

            notifyListeners(l -> l.onCallRejected(data));
        });

        socket.on("call:ended", args -> {

            JSONObject data = (JSONObject) args[0];

            notifyListeners(l -> l.onCallEnded(data));
        });

        socket.on("call:busy", args -> {

            JSONObject data = (JSONObject) args[0];

            notifyListeners(l -> l.onCallBusy(data));

        });


        socket.on("creator:available", args -> {

            JSONObject data = (JSONObject) args[0];

            Log.d("CREATOR_EVENT", "Creator available: " + data);

            notifyListeners(l -> l.onCreatorAvailable(data));

        });

        // ---------------- WEBRTC SIGNALING ----------------

        socket.on("call:offer", args -> {

            JSONObject data = (JSONObject) args[0];

            notifyListeners(l -> l.onCallOffer(data));
        });


        socket.on("call:answer", args -> {

            JSONObject data = (JSONObject) args[0];

            notifyListeners(l -> l.onCallAnswer(data));
        });

        socket.on("call:ice", args -> {

            JSONObject data = (JSONObject) args[0];

            notifyListeners(l -> l.onIceCandidate(data));
        });

        socket.on("call:connected", args -> {
            JSONObject data = (JSONObject) args[0];
            notifyListeners(l -> l.onCallConnected(data));
        });

        socket.on("call:failed", args -> {
            JSONObject data = (JSONObject) args[0];
            notifyListeners(l -> l.onCallFailed(data));
        });

        // ---------------- UNREAD COUNT SYNC ----------------

        //        socket.on("sync_unread_counts", args -> {
        //
        //            JSONObject data = (JSONObject) args[0];
        //
        //            Log.d("SYNC_DEBUG", "Unread counts sync: " + data);
        //
        //            notifyListeners(l -> l.onUnreadCountsSync(data));
        //        });


        socket.on("sync_unread_counts", args -> {

            try {
                JSONObject data = (JSONObject) args[0];

                Log.d("SYNC_DEBUG", "Unread counts sync: " + data);

                JSONObject unreadMap = data.optJSONObject("conversation_unread");

                if (unreadMap != null) {

                    synchronized (conversationUnread) {
                        conversationUnread.clear();

                        Iterator<String> keys = unreadMap.keys();

                        while (keys.hasNext()) {
                            String key = keys.next();

                            int partnerId = Integer.parseInt(key);
                            int count = unreadMap.optInt(key, 0);

                            conversationUnread.put(partnerId, count);
                        }
                    }
                }

                notifyListeners(l -> l.onUnreadCountsSync(data));

            } catch (Exception e) {
                Log.e(TAG, "sync_unread_counts parse error", e);
            }
        });


        socket.on("messages_delivered", args -> {

            JSONObject data = (JSONObject) args[0];

            Log.d(TAG, "Messages Delivered: " + data);

            notifyListeners(l -> l.onMessagesDelivered(data));
        });

        socket.on("messages_read", args -> {

            JSONObject data = (JSONObject) args[0];

            Log.d(TAG, "Messages Read: " + data);

            notifyListeners(l -> l.onMessagesRead(data));
        });

        //        socket.on("conversation_read", args -> {
        //
        //            JSONObject data = (JSONObject) args[0];
        //
        //            Log.d(TAG, "Conversation Read: " + data);
        //
        //            notifyListeners(l -> l.onConversationRead(data));
        //        });


        socket.on("conversation_read", args -> {

            try {
                JSONObject data = (JSONObject) args[0];

                int partnerId = data.optInt("partner_id");
                int count = data.optInt("unread_count", 0);

                synchronized (conversationUnread) {
                    conversationUnread.put(partnerId, count);
                }

                notifyListeners(l -> l.onConversationRead(data));

            } catch (Exception e) {
                Log.e(TAG, "conversation_read error", e);
            }
        });


        // ---------------- NOTIFICATION EVENTS ----------------

        socket.on("notification_removed", args -> {

            JSONObject data = (JSONObject) args[0];

            Log.d(TAG, "Notification Removed: " + data);

            notifyListeners(l -> l.onNotificationRemoved(data));
        });



        socket.on(Socket.EVENT_CONNECT, args -> {

            notifyListeners(SocketListener::onConnected);

            socket.emit("user_online");

            socket.emit("get_unread_counts");

            flushPendingEmits();
        });



    }


    // ---------------- EMIT ----------------

    public void emit(String event, JSONObject data) {

        if (socket == null) {
            Log.w(TAG, "emit(" + event + "): socket null — queued");
            enqueuePendingEmit(event, data);
            return;
        }

        if (!socket.connected()) {
            Log.w(TAG, "emit(" + event + "): not connected — queued");
            enqueuePendingEmit(event, data);
            return;
        }

        try {
            socket.emit(event, data);
        } catch (Exception e) {
            Log.e(TAG, "emit failed: " + event, e);
            enqueuePendingEmit(event, data);
        }
    }

    private void enqueuePendingEmit(String event, JSONObject data) {

        synchronized (pendingEmits) {
            while (pendingEmits.size() >= MAX_PENDING_EMITS) {
                Pair<String, JSONObject> dropped = pendingEmits.remove(0);
                Log.w(TAG, "Pending emit cap reached, dropped: " + dropped.first);
            }
            JSONObject copy;
            try {
                copy = data == null ? new JSONObject() : new JSONObject(data.toString());
            } catch (Exception e) {
                copy = data;
            }
            pendingEmits.add(new Pair<>(event, copy));
        }
    }

    private void flushPendingEmits() {

        List<Pair<String, JSONObject>> batch;
        synchronized (pendingEmits) {
            if (pendingEmits.isEmpty()) {
                return;
            }
            batch = new ArrayList<>(pendingEmits);
            pendingEmits.clear();
        }

        if (socket == null || !socket.connected()) {
            synchronized (pendingEmits) {
                pendingEmits.addAll(0, batch);
            }
            return;
        }

        for (Pair<String, JSONObject> item : batch) {
            try {
                socket.emit(item.first, item.second);
                Log.d(TAG, "Flushed pending emit: " + item.first);
            } catch (Exception e) {
                Log.e(TAG, "Flush emit failed: " + item.first, e);
                enqueuePendingEmit(item.first, item.second);
            }
        }
    }

    // ---------------- HELPERS ----------------

    public Socket getSocket() {
        return socket;
    }

    public boolean isConnected() {
        return socket != null && socket.connected();
    }

    public void disconnect() {

        synchronized (pendingEmits) {
            pendingEmits.clear();
        }

        if (socket != null) {

            socket.off();
            socket.disconnect();
            socket = null;

            Log.d(TAG, "Socket destroyed completely");
        }
    }
}
package com.genz.genztalks.helper;

import android.util.Log;

import androidx.lifecycle.DefaultLifecycleObserver;
import androidx.lifecycle.LifecycleOwner;

import com.genz.genztalks.utils.SharedPref;
import com.genz.genztalks.utils.socket.SocketManager;
import com.genz.genztalks.utils.webtrc.CallStateManager;

public class AppLifecycleObserver implements DefaultLifecycleObserver {

    private final android.app.Application app;

    public AppLifecycleObserver(android.app.Application app) {
        this.app = app;
    }

    @Override
    public void onStart(LifecycleOwner owner) {
        String token = SharedPref.getInstance(app).getToken();

        if (token != null && !token.isEmpty()) {
            Log.d("SOCKET", "App Foreground -> Connect Socket");
            SocketManager.getInstance().connect(token);

            // emit online
            SocketManager.getInstance().emit("user_online", null);
        }
    }

    @Override
    public void onStop(LifecycleOwner owner) {
        Log.d("SOCKET", "App Background -> Disconnect Socket");

        // emit offline
        SocketManager.getInstance().emit("user_offline", null);

        if (!CallStateManager.getInstance().isCallActive) {
            SocketManager.getInstance().disconnect();
        }
    }
}

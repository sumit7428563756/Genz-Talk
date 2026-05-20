package com.genz.genztalks.utils.webtrc;

import android.content.Context;
import android.content.SharedPreferences;

public class CallStateManager {

    private static CallStateManager instance;

    public boolean isCallActive = false;
    public boolean isCallEnded = false;
    public String currentCallId = "";

    public static CallStateManager getInstance() {
        if (instance == null) {
            instance = new CallStateManager();
        }
        return instance;
    }

    public void save(Context context) {
        SharedPreferences pref = context.getSharedPreferences("call_state", Context.MODE_PRIVATE);
        pref.edit()
                .putBoolean("isCallActive", isCallActive)
                .putBoolean("isCallEnded", isCallEnded)
                .putString("callId", currentCallId)
                .apply();
    }

    public void load(Context context) {
        SharedPreferences pref = context.getSharedPreferences("call_state", Context.MODE_PRIVATE);
        isCallActive = pref.getBoolean("isCallActive", false);
        isCallEnded = pref.getBoolean("isCallEnded", false);
        currentCallId = pref.getString("callId", "");
    }

}
package com.genz.genztalks.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.genz.genztalks.model.data.UserData;
import com.genz.genztalks.model.data.userLoginData;


public class SharedPref {

    private static final String PREF_NAME = "genz_prefs";

    private static final String KEY_TOKEN = "auth_token";
    private static final String KEY_Temp_TOKEN = "tempToken";
    private static final String KEY_ID = "id";
    private static final String KEY_NAME = "name";
    private static final String KEY_PHONE = "phone";
    private static final String KEY_USERNAME = "username";

    private static final String KEY_FCM_TOKEN = "fcm_token";

    private static SharedPref instance;
    private final SharedPreferences pref;
    private final SharedPreferences.Editor editor;

    private SharedPref(Context context) {
        pref = context.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
    }

    public static synchronized SharedPref getInstance(Context context) {
        if (instance == null) {
            instance = new SharedPref(context);
        }
        return instance;
    }

    public void saveTempToken(String tempToken){
        editor.putString(KEY_Temp_TOKEN,tempToken);
        editor.apply();
    }

    public void saveFcmToken(String token) {
        editor.putString(KEY_FCM_TOKEN, token);
        editor.apply();
    }

    public String getTempToken(){return pref.getString(KEY_Temp_TOKEN,null);}

    public String getFcmToken() {
        return pref.getString(KEY_FCM_TOKEN, null);
    }

    public void saveLoginData(String token, userLoginData user) {
        editor.putString(KEY_TOKEN, token);
        editor.putInt(KEY_ID, user.getId());
        editor.putString(KEY_NAME, user.getFullName());
        editor.putString(KEY_PHONE, user.getMobile());
        editor.apply();
    }


    public String getToken() {
        return pref.getString(KEY_TOKEN, null);
    }


    public userLoginData getUser() {
        userLoginData user = new userLoginData();
        user.setId(pref.getInt(KEY_ID, -1));
        user.setFullName(pref.getString(KEY_NAME, ""));
        user.setMobile(pref.getString(KEY_PHONE, ""));
        return user;
    }


    public void clear() {
        editor.clear();
        editor.apply();
    }


    public boolean isLoggedIn() {
        return getToken() != null;
    }
}

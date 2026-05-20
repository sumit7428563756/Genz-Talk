package com.genz.genztalks.model.request;

import com.google.gson.annotations.SerializedName;

public class tokenRequest {

    @SerializedName("fcm_token")
    private String fcmToken;

    public tokenRequest(String fcmToken) {
        this.fcmToken = fcmToken;
    }
}

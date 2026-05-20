package com.genz.genztalks.model.response;

import com.google.gson.annotations.SerializedName;

public class waitlistNotifyResponse {

    @SerializedName("success")
    private boolean success;

    @SerializedName("message")
    private String message;

    public waitlistNotifyResponse(){}

    public String getMessage() {
        return message;
    }

    public boolean isSuccess() {
        return success;
    }
}

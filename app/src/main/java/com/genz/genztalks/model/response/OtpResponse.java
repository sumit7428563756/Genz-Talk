package com.genz.genztalks.model.response;

import android.service.autofill.UserData;

import com.google.gson.annotations.SerializedName;

public class OtpResponse {

    @SerializedName("success")
    private boolean success;

    @SerializedName("message")
    private String message;



    public OtpResponse() {
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }


}

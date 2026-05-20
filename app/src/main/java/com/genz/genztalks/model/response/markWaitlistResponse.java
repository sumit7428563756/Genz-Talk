package com.genz.genztalks.model.response;

import com.google.gson.annotations.SerializedName;

public class markWaitlistResponse {

    @SerializedName("success")
    private boolean success;

    @SerializedName("message")
    private String message;

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

}

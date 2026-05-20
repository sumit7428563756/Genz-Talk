package com.genz.genztalks.model.response;

import com.google.gson.annotations.SerializedName;

public class markCallResponse {

    @SerializedName("success")
    private boolean success;

    @SerializedName("message")
    private String message;

    @SerializedName("missed_calls")
    private int missedCalls;

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public int getMissedCalls() {
        return missedCalls;
    }
}
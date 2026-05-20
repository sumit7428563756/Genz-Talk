package com.genz.genztalks.model.response;

import com.google.gson.annotations.SerializedName;

public class pauseMembershipResponse {

    @SerializedName("success")
    private boolean success;

    @SerializedName("message")
    private String message;

    @SerializedName("remaining_seconds")
    private Integer remainingSeconds;


    public pauseMembershipResponse(){
    }


    public String getMessage() {
        return message;
    }


    public boolean isSuccess() {
        return success;
    }


    public Integer getRemainingSeconds() {
        return remainingSeconds;
    }
}

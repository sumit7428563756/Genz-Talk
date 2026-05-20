package com.genz.genztalks.model.response;

import com.google.gson.annotations.SerializedName;

public class resumeMembershipResponse {


    @SerializedName("success")
    private boolean success;

    @SerializedName("message")
    private String message;

    @SerializedName("new_expiry")
    private String  newExpiry;


    public resumeMembershipResponse(){
    }


    public String getMessage() {
        return message;
    }


    public boolean isSuccess() {
        return success;
    }


    public String getNewExpiry() {
        return newExpiry;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}

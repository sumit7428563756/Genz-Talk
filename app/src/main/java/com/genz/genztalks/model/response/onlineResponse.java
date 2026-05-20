package com.genz.genztalks.model.response;

import com.google.gson.annotations.SerializedName;

public class onlineResponse {

    @SerializedName("success")
    private boolean success;

    @SerializedName("user_id")
    private Integer userId;

    @SerializedName("is_online")
    private boolean isOnline;

    public onlineResponse(){}

    public boolean isSuccess() {
        return success;
    }

    public boolean isOnline() {
        return isOnline;
    }
}

package com.genz.genztalks.model.request;

import com.google.gson.annotations.SerializedName;

public class waitlistNotifyRequest {

    @SerializedName("user_id")
    private Integer userId;

    public waitlistNotifyRequest(Integer userId) {
        this.userId = userId;
    }
}

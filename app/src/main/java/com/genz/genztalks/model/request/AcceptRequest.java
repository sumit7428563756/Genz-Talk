package com.genz.genztalks.model.request;

import com.google.gson.annotations.SerializedName;

public class AcceptRequest {

    @SerializedName("follower_id")
    private Integer followerId;

    public AcceptRequest(Integer followerId) {
        this.followerId = followerId;
    }
}

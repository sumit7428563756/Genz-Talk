package com.genz.genztalks.model.request;

import com.google.gson.annotations.SerializedName;

public class FollowRequest {

    @SerializedName("following_id")
    private Integer followingID;

    public FollowRequest(Integer followingID) {
        this.followingID = followingID;
    }
}

package com.genz.genztalks.model.request;

import com.google.gson.annotations.SerializedName;

public class waitlistRequest {

    @SerializedName("creator_id")
    private Integer creatorId;

    public waitlistRequest(Integer creatorId) {
        this.creatorId = creatorId;
    }
}

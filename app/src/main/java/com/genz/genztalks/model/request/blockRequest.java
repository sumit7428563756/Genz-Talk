package com.genz.genztalks.model.request;

import com.google.gson.annotations.SerializedName;

public class blockRequest {

    @SerializedName("blocked_id")
    private Integer blockedId;

    public blockRequest(Integer blockedId) {
        this.blockedId = blockedId;

    }
}

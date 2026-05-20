package com.genz.genztalks.model.request;

import com.google.gson.annotations.SerializedName;

public class UnblockRequest {

    @SerializedName("blocked_id")
    private Integer blockedId;

    public UnblockRequest(Integer blockedId) {
        this.blockedId = blockedId;

    }
}

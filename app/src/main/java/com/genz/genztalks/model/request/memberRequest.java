package com.genz.genztalks.model.request;

import com.google.gson.annotations.SerializedName;

public class memberRequest {

    @SerializedName("bundle_id")
    private int bundleId;

    public memberRequest(int bundleId) {
        this.bundleId = bundleId;
    }

    public int getBundleId() {
        return bundleId;
    }
}

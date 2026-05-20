package com.genz.genztalks.model.response;

import com.google.gson.annotations.SerializedName;

public class buyBundlesResponse {

    @SerializedName("success")
    private boolean success;

    public buyBundlesResponse(){}

    public boolean isSuccess() {
        return success;
    }
}

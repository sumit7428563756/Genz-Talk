package com.genz.genztalks.model.response;

import com.genz.genztalks.model.data.ApplicationData;
import com.google.gson.annotations.SerializedName;

public class favStatusResponse {

    @SerializedName("success")
    private boolean success;

    @SerializedName("application")
    private ApplicationData application;

    public boolean isSuccess() {
        return success;
    }

    public ApplicationData getApplication() {
        return application;
    }
}
package com.genz.genztalks.model.response;

import com.google.gson.annotations.SerializedName;

public class buyCoinsResponse {

    @SerializedName("success")
    private boolean success;

    public buyCoinsResponse(){}

    public boolean isSuccess() {
        return success;
    }
}

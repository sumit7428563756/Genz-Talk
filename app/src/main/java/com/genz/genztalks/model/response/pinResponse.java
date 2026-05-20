package com.genz.genztalks.model.response;

import com.google.gson.annotations.SerializedName;

public class pinResponse {

    @SerializedName("success")
    public boolean Success;

    @SerializedName("is_pinned")
    public boolean  isPinned;


    public pinResponse(){}

    public boolean isSuccess() {
        return Success;
    }

    public boolean isPinned() {
        return isPinned;
    }
}

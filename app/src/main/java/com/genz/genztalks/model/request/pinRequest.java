package com.genz.genztalks.model.request;

import com.google.gson.annotations.SerializedName;

public class pinRequest {


    @SerializedName("partner_id")
    private Integer partnerId;

    public pinRequest(Integer partnerId) {
        this.partnerId = partnerId;
    }
}

package com.genz.genztalks.model.request;

import com.google.gson.annotations.SerializedName;

public class OtpRequest {

    @SerializedName("mobile_number")
    private String mobileNumber;

    public OtpRequest(String mobileNumber) {
        this.mobileNumber = mobileNumber;
    }
}

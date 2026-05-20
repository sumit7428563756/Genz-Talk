package com.genz.genztalks.model.request;

import com.google.gson.annotations.SerializedName;

public class Forgot_OtpRequest {

    @SerializedName("mobile_number")
     private String mobile;

    public Forgot_OtpRequest(String mobileNumber) {
        this.mobile = mobileNumber;
    }
}

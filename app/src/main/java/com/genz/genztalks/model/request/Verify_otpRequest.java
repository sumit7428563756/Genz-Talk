package com.genz.genztalks.model.request;

import com.google.gson.annotations.SerializedName;

public class Verify_otpRequest {

    @SerializedName("mobile_number")
    private String mobileNumber;

    @SerializedName("otp")
    private String otp;



    public Verify_otpRequest(String mobileNumber,String otp) {
        this.mobileNumber = mobileNumber;
        this.otp = otp;
    }
}

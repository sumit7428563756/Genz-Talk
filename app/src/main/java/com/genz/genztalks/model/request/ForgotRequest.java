package com.genz.genztalks.model.request;

import com.google.gson.annotations.SerializedName;

public class ForgotRequest {

    @SerializedName("mobile_number")
    private String mobileNumber;

    @SerializedName("otp")
    private String otp;

    @SerializedName("new_password")
    private String newPassword;

    @SerializedName("confirm_password")
    private String confirmPassword;

    public ForgotRequest(String mobileNumber,String otp, String newPassword, String confirmPassword) {
        this.mobileNumber = mobileNumber;
        this.otp = otp;
        this.newPassword = newPassword;
        this.confirmPassword = confirmPassword;
    }
}

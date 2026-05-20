package com.genz.genztalks.model.response;

import com.google.gson.annotations.SerializedName;

public class ForgotOtpResponse {

    @SerializedName("success")
    private boolean success;

    @SerializedName("message")
    private String message;

    @SerializedName("otp")
    private String otp;

    public ForgotOtpResponse() {
    }

    public Boolean getSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }


    public String getOtp() {
        return otp;
    }


}


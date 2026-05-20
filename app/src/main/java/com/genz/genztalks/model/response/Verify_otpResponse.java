package com.genz.genztalks.model.response;

import com.google.gson.annotations.SerializedName;

public class Verify_otpResponse {

    @SerializedName("success")
    private boolean success;

    @SerializedName("verified")
    private boolean verified;

    @SerializedName("tempToken")
    private String tempToken;


    @SerializedName("expiresIn")
    private String expiresIn;

    public Verify_otpResponse() {
    }

    public boolean isSuccess() {
        return success;
    }

    public boolean isVerified() {
        return verified;
    }

    public String getTempToken() {
        return tempToken;
    }


    public String getExpiresIn() {
        return expiresIn;
    }


}

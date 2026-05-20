package com.genz.genztalks.model.response;

import com.genz.genztalks.model.data.SignupData;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class SignupResponse {

    @SerializedName("success")
    private boolean success;

    @SerializedName("message")
    private String message;


    @SerializedName("token")
    private String token;

    @SerializedName("user")
    private SignupData user;

    // Required empty constructor (Gson)
    public SignupResponse() {
    }

    public Boolean getSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public String getToken() {
        return token;
    }

    public SignupData getUser() {
        return user;
    }
}

package com.genz.genztalks.model.response;

import com.genz.genztalks.model.data.UserData;

import com.genz.genztalks.model.data.userLoginData;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class loginResponse {

    @SerializedName("success")
    private boolean success;

    @SerializedName("message")
    private String message;

    @SerializedName("token")
    private String token;

    @SerializedName("user")
    private userLoginData userLogin;

    public loginResponse() {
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


    public userLoginData getUserLogin() {
        return userLogin;
    }
}

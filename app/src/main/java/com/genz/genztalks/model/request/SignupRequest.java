package com.genz.genztalks.model.request;

import com.google.gson.annotations.SerializedName;

public class SignupRequest {

    @SerializedName("full_name")
    private String fullName;

    @SerializedName("username")
    private String userName;

    @SerializedName("mobile_number")
    private String mobileNumber;

    @SerializedName("email")
    private String email;

    @SerializedName("gender")
    private String gender;

    @SerializedName("password")
    private String password;



    public SignupRequest(String mobileNumber,String fullName, String username, String email,String gender, String password) {
        this.mobileNumber = mobileNumber;
        this.fullName = fullName;
        this.userName = username;
        this.email = email;
        this.password = password;
        this.gender = gender;
    }
}

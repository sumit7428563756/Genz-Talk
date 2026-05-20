package com.genz.genztalks.model.data;

import com.google.gson.annotations.SerializedName;

public class SignupData {

    @SerializedName("id")
    private Integer id;

    @SerializedName("full_name")
    private String fullName;

    @SerializedName("username")
    private String username;

    @SerializedName("mobile_number")
    private String mobileNumber;

    @SerializedName("email")
    private String email;

    @SerializedName("gender")
    private String gender;

    public SignupData() {
    }

    public Integer getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getMobile() {
        return mobileNumber;
    }

    public String getGender() {
        return gender;
    }
}

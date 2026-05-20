package com.genz.genztalks.model.data;

import com.google.gson.annotations.SerializedName;

public class userLoginData {

    @SerializedName("id")
    private Integer id;

    @SerializedName("mobile_number")
    private String mobileNumber;

    @SerializedName("full_name")
    private String fullName;

    @SerializedName("username")
    private String username;

    public userLoginData() {
    }

    public Integer getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getUsername() {
        return username;
    }

    public String getMobile() {
        return mobileNumber;
    }


    public void setId(Integer id) {
        this.id = id;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setMobile(String mobileNumber) {
        this.mobileNumber = mobileNumber;
    }


}

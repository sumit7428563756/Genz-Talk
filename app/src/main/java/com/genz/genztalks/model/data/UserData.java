package com.genz.genztalks.model.data;


import com.google.gson.annotations.SerializedName;

public class UserData {

    @SerializedName("id")
    private String id;

    @SerializedName("name")
    private String name;

    @SerializedName("email")
    private String email;

    @SerializedName("mobile")
    private String mobile;

    @SerializedName("district")
    private String district;

    @SerializedName("password")
    private String password;

    @SerializedName("username")
    private String username;

    @SerializedName("otp")
    private String otp;

    public UserData() {
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }  

    public String getMobile() {
        return mobile;
    }

    public String getPassword() {
        return password;
    }

    public String getUsername() {
        return username;
    }


    public String getDistrict() {
        return district;
    }

    public String getOtp() {
        return otp;
    }


    public void setId(String id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setOtp(String otp) {
        this.otp = otp;
    }


}

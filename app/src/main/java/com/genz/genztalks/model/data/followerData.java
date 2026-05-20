package com.genz.genztalks.model.data;

import com.google.gson.annotations.SerializedName;

public class followerData {

    @SerializedName("id")
    private Integer id;

    @SerializedName("full_name")
    private String fullName;

    @SerializedName("avatar_url")
    private String avatarUrl;

    public followerData(){}

    public Integer getId(){return id;}

    public String getFullName(){return fullName;}

    public String getAvatarUrl(){return avatarUrl;}
}

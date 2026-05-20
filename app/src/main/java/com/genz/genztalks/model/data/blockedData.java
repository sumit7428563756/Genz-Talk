package com.genz.genztalks.model.data;

import com.google.gson.annotations.SerializedName;

public class blockedData {

    @SerializedName("id")
    private Integer id;

    @SerializedName("full_name")
    private String fullName;
    @SerializedName("username")
    private String userName;

    @SerializedName("avatar_url")
    private String avatarUrl;

    @SerializedName("blocked_at")
    private String blockedAt;

    public blockedData(){}

    public Integer getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getUserName() {
        return userName;
    }


    public String getAvatarUrl() {
        return avatarUrl;
    }


    public String getBlockedAt() {
        return blockedAt;
    }

}

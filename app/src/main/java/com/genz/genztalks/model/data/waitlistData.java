package com.genz.genztalks.model.data;

import com.google.gson.annotations.SerializedName;

public class waitlistData {

    @SerializedName("waitlist_id")
    private int waitlistId;

    @SerializedName("user_id")
    private int userId;

    @SerializedName("joined_at")
    private String joinedAt;

    @SerializedName("full_name")
    private String fullName;

    @SerializedName("username")
    private String username;

    @SerializedName("avatar_url")
    private String avatarUrl;


    public int getWaitlistId() {
        return waitlistId;
    }

    public int getUserId() {
        return userId;
    }

    public String getJoinedAt() {
        return joinedAt;
    }

    public String getFullName() {
        return fullName;
    }

    public String getUsername() {
        return username;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    // 🔹 Optional Setters (if needed)

    public void setWaitlistId(int waitlistId) {
        this.waitlistId = waitlistId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public void setJoinedAt(String joinedAt) {
        this.joinedAt = joinedAt;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }
}
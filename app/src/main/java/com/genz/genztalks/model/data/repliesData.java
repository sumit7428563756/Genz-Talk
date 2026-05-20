package com.genz.genztalks.model.data;

import com.google.gson.annotations.SerializedName;

public class repliesData {

    @SerializedName("id")
    private Integer id;

    @SerializedName("user_id")
    private Integer userId;

    @SerializedName("post_id")
    private Integer postId;

    @SerializedName("content")
    private String content;

    @SerializedName("full_name")
    private String fullName;

    @SerializedName("created_at")
    private String createdAt;

    @SerializedName("avatar_url")
    private String avatarUrl;


    public repliesData(){}

    public Integer getId() {
        return id;
    }


    public Integer getPostId() {
        return postId;
    }

    public Integer getUserId() {
        return userId;
    }

    public String getContent() {
        return content;
    }

    public String getFullName() {
        return fullName;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }
}

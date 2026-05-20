package com.genz.genztalks.model.data;

import com.google.gson.annotations.SerializedName;

public class commentData {

    @SerializedName("id")
    private Integer id;

    @SerializedName("user_id")
    private Integer userId;

    @SerializedName("parent_id")
    private Integer parentId;

    @SerializedName("post_id")
    private Integer postId;

    @SerializedName("content")
    private String content;

    @SerializedName("created_at")
    private String createdAt;

    @SerializedName("deleted_at")
    private String deletedAt;

    @SerializedName("full_name")
    private String fullName;

    @SerializedName("username")
    private String userName;

    @SerializedName("avatar_url")
    private String avatarUrl;

    @SerializedName("replies_count")
    private Integer repliesCount;

    @SerializedName("likes_count")
    private Integer likesCount;


    @SerializedName("is_liked")
    private Integer isLiked;


    public commentData(){}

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

    public String getCreatedAt() {
        return createdAt;
    }

    public String getDeletedAt() {
        return deletedAt;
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

    public Integer getParentId() {
        return parentId;
    }

    public Integer getRepliesCount() {
        return repliesCount;
    }

    public Integer getLikesCount() {
        return likesCount;
    }


    public Integer getIsLiked() {
        return isLiked;
    }
}

package com.genz.genztalks.model.data;

import com.google.gson.annotations.SerializedName;

public class replyData {

    @SerializedName("id")
    private Integer id;

    @SerializedName("user_id")
    private Integer userId;

    @SerializedName("post_id")
    private Integer postId;

    @SerializedName("parent_id")
    private Integer parentId;

    @SerializedName("content")
    private String content;

    @SerializedName("created_at")
    private String createdAt;

    @SerializedName("deleted_at")
    private String deletedAt;

    @SerializedName("full_name")
    private String fullName;

    @SerializedName("username")
    private String username;

    @SerializedName("avatar_url")
    private String avatarUrl;

    @SerializedName("likes_count")
    private Integer likesCount;

    @SerializedName("is_liked")
    private Integer isLiked;

    public replyData() {}


    public Integer getId() {
        return id;
    }

    public Integer getUserId() {
        return userId;
    }

    public Integer getPostId() {
        return postId;
    }

    public Integer getParentId() {
        return parentId;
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

    public String getUsername() {
        return username;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public Integer getLikesCount() {
        return likesCount;
    }


    public boolean isLiked() {
        return isLiked != null && isLiked == 1;
    }

    public void setLiked(boolean liked) {
        this.isLiked = liked ? 1 : 0;
    }




    public void setContent(String content) {
        this.content = content;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public void setLikesCount(Integer likesCount) {
        this.likesCount = likesCount;
    }
}
package com.genz.genztalks.model.data;

import com.google.gson.annotations.SerializedName;

public class getCommentData {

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


    public getCommentData(){}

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


    public void setIsLiked(Integer isLiked) {
        this.isLiked = isLiked;
    }

    public void setLikesCount(Integer likesCount) {
        this.likesCount = likesCount;
    }


    public void setId(Integer id) {
        this.id = id;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public void setPostId(Integer postId) {
        this.postId = postId;
    }

    public void setParentId(Integer parentId) {
        this.parentId = parentId;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public void setRepliesCount(Integer repliesCount) {
        this.repliesCount = repliesCount;
    }
}

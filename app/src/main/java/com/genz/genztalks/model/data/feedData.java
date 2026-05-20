package com.genz.genztalks.model.data;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class feedData {

    @SerializedName("id")
    private Integer id;

    @SerializedName("user_id")
    private Integer userId;

    @SerializedName("type")
    private String type;

    @SerializedName("full_name")
    private String fullName;

    @SerializedName("caption")
    private String caption;

    @SerializedName("comments_count")
    private Integer commentsCount;

    @SerializedName("likes_count")
    private Integer likesCount;

    @SerializedName("shares_count")
    private Integer sharesCount;

    @SerializedName("saved_count")
    private Integer savedCount;

    @SerializedName("is_saved")
    private Integer isSaved;

    @SerializedName("is_liked")
    private Integer isLiked;

    @SerializedName("is_shared")
    private Integer isShared;

    @SerializedName("created_at")
    private String createdAt;

    @SerializedName(value = "media_url", alternate = {"media_urls", "media", "mediaUrl"})
    private List<MediaData> mediaUrl;

//    @SerializedName("media_urls")
//    private List<MediaData> mediaUrls;

    @SerializedName("avatar_url")
    private String avatarUrl;

    @SerializedName("updated_at")
    private String updateAt;

    @SerializedName("deleted_at")
    private String deletedAt;


    public feedData() {
    }

    public Integer getId() {
        return id;
    }

    public Integer getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getType() {
        return type;
    }

    public String getCaption() {
        return caption;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public String getDeletedAt() {
        return deletedAt;
    }

    public String getUpdateAt() {
        return updateAt;
    }

    public List<MediaData> getMediaUrl() {
        return mediaUrl;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public Integer getCommentsCount() {
        return commentsCount;
    }

    public Integer getLikesCount() {
        return likesCount;
    }

    public Integer getSharesCount() {
        return sharesCount;
    }

    public Integer getIsLiked() {
        return isLiked;
    }

    public Integer getIsShared() {
        return isShared;
    }

//    public List<MediaData> getMediaUrls() {
//        return mediaUrls;
//    }

    public Integer getIsSaved() {
        return isSaved;
    }

    public Integer getSavedCount() {
        return savedCount;
    }

    public void setIsSaved(int isSaved) {
        this.isSaved = isSaved;
    }

    public void setSavedCount(Integer savedCount) {
        this.savedCount = savedCount;
    }

    public void setIsLiked(int isLiked) {
        this.isLiked = isLiked;
    }

    public void setLikesCount(Integer likesCount) {
        this.likesCount = likesCount;
    }

    public void setIsShared(Integer isShared) {
        this.isShared = isShared;
    }

    public void setSharesCount(Integer sharesCount) {
        this.sharesCount = sharesCount;
    }

    public void setCommentsCount(Integer commentsCount) {
        this.commentsCount = commentsCount;
    }
}

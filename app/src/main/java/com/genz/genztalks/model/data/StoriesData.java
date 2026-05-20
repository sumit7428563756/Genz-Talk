package com.genz.genztalks.model.data;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class StoriesData {

    @SerializedName("id")
    private Integer Id;

    @SerializedName("user_id")
    private Integer userId;

    @SerializedName("full_name")
    private String fullName;

    @SerializedName("type")
    private String type;

    @SerializedName("media_url")
    private List<MediaData> mediaUrl;

    @SerializedName("avatar_url")
    private String avatarUrl;

    @SerializedName("expires_at")
    private String expiresAt;

    @SerializedName("created_at")
    private String createdAt;

    @SerializedName("is_viewed")
    private Integer isViewed;


    public StoriesData() {
    }

    public Integer getId(){return Id;}

    public String getType(){return type;}

    public String getCreatedAt(){return createdAt;}

    public String getExpiresAt(){return expiresAt;}

    public List<MediaData> getMediaUrl(){return mediaUrl;}

    public Integer getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public Integer getIsViewed() {
        return isViewed;
    }

    public void setIsViewed(Integer viewed) { this.isViewed = viewed; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }

}

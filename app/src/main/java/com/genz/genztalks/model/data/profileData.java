package com.genz.genztalks.model.data;

import com.google.gson.annotations.SerializedName;

import java.util.List;



public class profileData {


    @SerializedName("is_requested")
    private Boolean isRequested;

    @SerializedName("id")
    private Integer id;

    @SerializedName("full_name")
    private String fullName;

    @SerializedName("username")
    private String username;

    @SerializedName("mobile_number")
    private String mobileNumber;

    @SerializedName("email")
    private String email;

    @SerializedName("gender")
    private String gender;

    @SerializedName("age")
    private Integer age;

    @SerializedName("bio")
    private String bio;

    @SerializedName("is_following")
    private Boolean isFollowing;

    @SerializedName("is_blocked")
    private Boolean isBlocked;

    @SerializedName("is_self")
    private Boolean is_self;

    @SerializedName("is_fav")
    private Integer isFav;


    @SerializedName("fav_status")
    private String favStatus;

    @SerializedName("is_private")
    private Integer isPrivate;

    @SerializedName("followers_count")
    private Integer followersCount;

    @SerializedName("following_count")
    private Integer followingCount;

    @SerializedName("posts_count")
    private Integer postsCount;

    @SerializedName("created_at")
    private String createdAt;

    @SerializedName("availability_status")
    private String status;

    @SerializedName("avatar_url")
    private String avatarUrl;

    @SerializedName("banner_url")
    private String bannerUrl;


    @SerializedName("posts")
    private List<postData> posts;


    public profileData() {
    }

    public Integer getIsFav() {
        return isFav;
    }

    public String getFavStatus(){return favStatus;}

    public String getStatus() {
        return status;
    }

    public Integer getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getMobile() {
        return mobileNumber;
    }

    public String getUsername() {
        return username;
    }

    public String getBio() {
        return bio;
    }

    public Integer getAge() {
        return age;
    }

    public Integer getIsPrivate() {
        return isPrivate;
    }

    public Integer getFollowersCount() {
        return followersCount;
    }

    public Integer getFollowingCount() {
        return followingCount;
    }

    public Integer getPostsCount() {
        return postsCount;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }
    public String getBannerUrl() {
        return bannerUrl;
    }

    public String getGender() {
        return gender;
    }

    public Boolean getIsFollowing(){return isFollowing;}

    public Boolean getBlocked() {
        return isBlocked;
    }

    public Boolean getIs_self(){return is_self;}

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public void setBannerUrl(String bannerUrl) {
        this.bannerUrl = bannerUrl;
    }

    public void setIsFollowing(Boolean value) {
        this.isFollowing = value;
    }

    public List<postData> getPosts() {
        return posts;
    }

    public boolean isRequested() {
        return isRequested != null && isRequested;
    }
    public void setRequested(boolean requested) {
        isRequested = requested;
    }

    public void setFollowersCount(Integer followersCount) {
        this.followersCount = followersCount;
    }
    public void setFollowingCount(Integer followingCount) {
        this.followingCount = followingCount;
    }

    public void setBlocked(Boolean blocked) {
        this.isBlocked = blocked;
    }

}

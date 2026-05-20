package com.genz.genztalks.model.data;

import com.google.gson.annotations.SerializedName;

public class searchData {

    @SerializedName("id")
    private Integer id;

    @SerializedName("full_name")
    private String fullName;

    @SerializedName("username")
    private String userName;

    @SerializedName("avatar_url")
    private String avatarUrl;

    @SerializedName("followers_count")
    private String followersCount;

    @SerializedName("is_following")
    private boolean isFollowing;

    public searchData(){}

    public Integer getId(){return id;}

    public String getFullName(){return fullName;}

    public String getAvatarUrl(){return avatarUrl;}

    public String getUserName(){return userName;}

    public String getFollowersCount(){return followersCount;}

    public boolean getIsFollowing(){return isFollowing;}

}

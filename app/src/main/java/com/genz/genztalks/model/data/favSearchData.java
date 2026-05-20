package com.genz.genztalks.model.data;

import com.google.gson.annotations.SerializedName;

public class favSearchData {


    @SerializedName("id")
    private Integer id;

    @SerializedName("full_name")
    private String fullName;

    @SerializedName("username")
    private String userName;


    @SerializedName("call_rate")
    private String callRate;

    @SerializedName("availability_status")
    private String availabilityStatus;

    @SerializedName("avatar_url")
    private String avatarUrl;

    @SerializedName("is_fav")
    private Integer isFav;


    @SerializedName("is_blocked")
    private Integer isBlocked;

    @SerializedName("followers_count")
    private Integer followersCount;

    @SerializedName("is_Following")
    private Integer isFollowing;

    @SerializedName("is_requested")
    private Boolean isRequested;

    @SerializedName("is_on_waitlist")
    private Boolean isOnWaitlist;

    public favSearchData(){}

    public Integer getId(){return id;}

    public String getFullName(){return fullName;}

    public String getAvatarUrl(){return avatarUrl;}

    public String getUserName(){return userName;}

    public Boolean getOnWaitlist() {
        return isOnWaitlist;
    }

    public String getCallRate(){return callRate;}

    public Integer getFollowersCount(){return followersCount;}

    public Integer getIsFollowing(){return isFollowing;}

    public Integer getIsFav() {
        return isFav;
    }

    public Integer getIsBlocked() {
        return isBlocked;
    }


    public boolean isRequested() {
        return isRequested != null && isRequested;
    }

    public String getAvailabilityStatus() {
        return availabilityStatus;
    }

    public void setOnWaitlist(Boolean onWaitlist) {
        this.isOnWaitlist = onWaitlist;
    }



}

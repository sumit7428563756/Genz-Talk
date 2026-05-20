package com.genz.genztalks.model.data;

import android.content.Intent;

import com.google.gson.annotations.SerializedName;

public class creatorData {

    @SerializedName("id")
    private Integer id;

    @SerializedName("full_name")
    private String fullName;
    @SerializedName("username")
    private String userName;

    @SerializedName("avatar_url")
    private String avatarUrl;

    @SerializedName("is_fav")
    private Integer isFav;

    @SerializedName("is_blocked")
    private Integer isBlocked;

    @SerializedName("call_rate")
    private String callRate;

    @SerializedName("availability_status")
    private String availabilityStatus;

    @SerializedName("followers_count")
    private Integer followerCount;


    @SerializedName("is_on_waitlist")
    private Boolean isOnWaitlist;

    public creatorData(){}

    public Integer getId() {
        return id;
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

    public Integer getIsFav() {
        return isFav;
    }

    public Boolean getOnWaitlist() {
        return isOnWaitlist;
    }

    public Integer getIsBlocked() {
        return isBlocked;
    }

    public String getCallRate(){return callRate;}

    public Integer getFollowerCount() {
        return followerCount;
    }

    public String getAvailabilityStatus() {
        return availabilityStatus;
    }

    public void setOnWaitlist(Boolean onWaitlist) {
        this.isOnWaitlist = onWaitlist;
    }
}

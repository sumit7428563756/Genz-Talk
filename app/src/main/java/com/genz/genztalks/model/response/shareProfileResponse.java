package com.genz.genztalks.model.response;

import com.google.gson.annotations.SerializedName;

public class shareProfileResponse {


    @SerializedName("success")
    private boolean success;

    @SerializedName("share_url")
    private String shareUrl;

    @SerializedName("profile")
    private Profile profile;

    public shareProfileResponse(){}

    public boolean isSuccess() {
        return success;
    }

    public String getShareUrl() {
        return shareUrl;
    }

    public Profile getProfile() {
        return profile;
    }


    public static class Profile {

        @SerializedName("id")
        private int id;

        @SerializedName("full_name")
        private String fullName;

        @SerializedName("username")
        private String username;

        @SerializedName("avatar_url")
        private String avatarUrl;

        @SerializedName("is_fav")
        private int isFav;

        @SerializedName("bio")
        private String bio;

        @SerializedName("followers_count")
        private int followersCount;

        public int getId() {
            return id;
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

        public int getIsFav() {
            return isFav;
        }

        public String getBio() {
            return bio;
        }

        public int getFollowersCount() {
            return followersCount;
        }
    }

}

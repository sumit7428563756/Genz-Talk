package com.genz.genztalks.model.response;

import com.google.gson.annotations.SerializedName;

public class membershipStatusResponse {

    @SerializedName("success")
    private boolean success;

    @SerializedName("application")
    private Application application;

    public boolean isSuccess() {
        return success;
    }

    public Application getApplication() {
        return application;
    }

    public static class Application {

        @SerializedName("fav_expiry")
        private String favExpiry;

        @SerializedName("is_expired")
        private boolean isExpired;

        @SerializedName("is_fav")
        private int isFav;

        public String getFavExpiry() {
            return favExpiry;
        }

        public boolean isExpired() {
            return isExpired;
        }

        public int getIsFav() {
            return isFav;
        }
    }
}
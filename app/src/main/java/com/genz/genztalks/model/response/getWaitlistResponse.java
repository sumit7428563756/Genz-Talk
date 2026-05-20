package com.genz.genztalks.model.response;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class getWaitlistResponse {

    @SerializedName("success")
    private boolean success;

    @SerializedName("count")
    private int count;

    @SerializedName("waitlist")
    private List<WaitlistItem> waitlist;

    public boolean isSuccess() {
        return success;
    }

    public int getCount() {
        return count;
    }

    public List<WaitlistItem> getWaitlist() {
        return waitlist;
    }

    public static class WaitlistItem {

        @SerializedName("waitlist_id")
        private int waitlistId;

        @SerializedName("user_id")
        private int userId;

        @SerializedName("joined_at")
        private String joinedAt;

        @SerializedName("full_name")
        private String fullName;

        @SerializedName("username")
        private String username;

        @SerializedName("avatar_url")
        private String avatarUrl;

        public int getWaitlistId() {
            return waitlistId;
        }

        public int getUserId() {
            return userId;
        }

        public String getJoinedAt() {
            return joinedAt;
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
    }
}
package com.genz.genztalks.model.response;

import com.google.gson.annotations.SerializedName;

public class markNotificationResponse {

    @SerializedName("success")
    private boolean success;

    @SerializedName("message")
    private String message;

    @SerializedName("unread_notifications")
    private int unreadNotifications;

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public int getUnreadNotifications() {
        return unreadNotifications;
    }
}
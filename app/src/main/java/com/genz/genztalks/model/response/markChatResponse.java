package com.genz.genztalks.model.response;

import com.google.gson.annotations.SerializedName;

public class markChatResponse {

    @SerializedName("success")
    private boolean success;

    @SerializedName("message")
    private String message;

    @SerializedName("unread_count")
    private int unreadCount;

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public int getUnreadCount() {
        return unreadCount;
    }
}
package com.genz.genztalks.model.response;

import com.google.gson.annotations.SerializedName;

public class countsResponse {

    @SerializedName("success")
    private boolean success;

    @SerializedName("unread_chat_messages")
    private int unreadChatMessages;

    @SerializedName("unread_notifications")
    private int unreadNotifications;

    @SerializedName("unread_missed_calls")
    private int unreadMissedCalls;

    @SerializedName("unread_waitlist_count")
    private int unreadWaitlist;

    public boolean isSuccess() {
        return success;
    }

    public int getUnreadChatMessages() {
        return unreadChatMessages;
    }

    public int getUnreadNotifications() {
        return unreadNotifications;
    }

    public int getUnreadMissedCalls() {
        return unreadMissedCalls;
    }

    public int getUnreadWaitlist() {
        return unreadWaitlist;
    }
}
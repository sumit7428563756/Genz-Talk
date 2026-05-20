package com.genz.genztalks.model.data;

import com.google.gson.annotations.SerializedName;

public class conversationData {

    @SerializedName("partner_id")
    private Integer partnerId;

    @SerializedName("full_name")
    private String fullName;


    @SerializedName("last_message")
    private String lastMessage;

    @SerializedName("message_type")
    private String messageType;


    @SerializedName("last_message_sender_id")
    private Integer lastMessageSenderId;

    @SerializedName("avatar_url")
    private String avatarUrl;


    @SerializedName("unread_count")
    private Integer unreadCount;

    @SerializedName("is_online")
    private Integer isOnline;

    @SerializedName("is_blocked")
    private Integer isBlocked;


    @SerializedName("is_muted")
    private Integer isMuted;


    @SerializedName("is_pinned")
    private Integer isPinned;

    @SerializedName("last_message_at")
    private String lastMessageAt;


    public conversationData(){}


    public String getFullName() {
        return fullName;
    }

    public Integer getPartnerId() {
        return partnerId;
    }

    public String getLastMessage() {
        return lastMessage;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public Integer getIsOnline() {
        return isOnline;
    }

    public Integer getLastMessageSenderId() {
        return lastMessageSenderId;
    }

    public Integer getUnreadCount() {
        return unreadCount;
    }

    public String getLastMessageAt() {
        return lastMessageAt;
    }

    public String getMessageType() {
        return messageType;
    }

    public Integer getIsBlocked() {
        return isBlocked;
    }

    public Integer getIsMuted() {
        return isMuted;
    }

    public Integer getIsPinned() {
        return isPinned;
    }


    public void setIsMuted(Integer isMuted) {
        this.isMuted = isMuted;
    }

    public void setIsPinned(Integer isPinned) {
        this.isPinned = isPinned;
    }
}

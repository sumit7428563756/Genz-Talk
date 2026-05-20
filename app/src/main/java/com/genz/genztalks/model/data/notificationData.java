package com.genz.genztalks.model.data;

import android.content.Intent;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class notificationData {
    @SerializedName("id")
    private Integer id;

    @SerializedName("user_id")
    private Integer userId;

    @SerializedName("sender_id")
    private Integer SenderId;

    @SerializedName("sender_name")
    private String SenderName;

    @SerializedName("type")
    private String type;

    @SerializedName("content")
    private String content;

    @SerializedName("reference_id")
    private Integer referenceId;

    @SerializedName("is_read")
    private Integer isRead;

    @SerializedName("group_count")
    private Integer groupCount;


    @SerializedName("created_at")
    private String createdAt;

    @SerializedName("sender_avatar")
    private String senderAvatar;

    @SerializedName("sender_username")
    private String senderUserName;

    @SerializedName("follow_status")
    private String followStatus;

    @SerializedName("post_caption")
    private String postCaption;

    @SerializedName("post_media")
    private String postMedia;


    @SerializedName("latest_users")
    private List<latestData> latestUsers;


    @SerializedName("primary_sender")
    private primarySender primarySender;


    public notificationData() {
    }

    public Integer getId() {
        return id;
    }

    public Integer getUserId() {
        return userId;
    }

    public String getSenderName() {
        return SenderName;
    }

    public Integer getSenderId() {
        return SenderId;
    }


    public String getType() {
        return type;
    }

    public Integer getReferenceId() {
        return referenceId;
    }

    public Integer getIsRead() {
        return isRead;
    }

    public String getContent() {
        return content;
    }

    public String getPostCaption(){return postCaption;}

    public String getPostMedia(){return postMedia;}

    public List<latestData> getLatestUsers(){return latestUsers;}

    public primarySender getPrimarySender() {
        return primarySender;
    }

    public String getFollowStatus() {
        return followStatus;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public String getSenderAvatar() {
        return senderAvatar;
    }

    public void setFollowStatus(String followStatus) {
        this.followStatus = followStatus;
    }

    public String getDisplayName() {

        if (latestUsers != null && !latestUsers.isEmpty() && latestUsers.get(0) != null) {
            return latestUsers.get(0).getName();
        }

        if (primarySender != null) {
            return primarySender.getName();
        }

        return SenderName != null ? SenderName : "";
    }

    public String getDisplayAvatar() {

        if (latestUsers != null && !latestUsers.isEmpty() && latestUsers.get(0) != null) {
            return latestUsers.get(0).getAvatar();
        }

        if (primarySender != null) {
            return primarySender.getAvatar();
        }

        return senderAvatar;
    }

    public int getDisplayUserId() {

        if (latestUsers != null && !latestUsers.isEmpty() && latestUsers.get(0) != null) {
            return latestUsers.get(0).getId() != null ? latestUsers.get(0).getId() : 0;
        }

        return SenderId != null ? SenderId : 0;
    }


    public void setType(String type) {
        this.type = type;
    }

    public void setSenderName(String senderName) {
        this.SenderName = senderName;
    }

    public void setSenderId(Integer senderId) {
        this.SenderId = senderId;
    }

    public void setSenderAvatar(String senderAvatar) {
        this.senderAvatar = senderAvatar;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }




}

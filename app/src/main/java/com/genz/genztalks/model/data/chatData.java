package com.genz.genztalks.model.data;

import com.google.gson.annotations.SerializedName;

public class chatData {

    @SerializedName("id")
    private Integer id;

    @SerializedName("sender_id")
    private Integer senderId;

    @SerializedName("receiver_id")
    private Integer receiverId;

    @SerializedName("content")
    private String content;

    @SerializedName("type")
    private String type;

    @SerializedName("read_at")
    private String readAt;

    @SerializedName("created_at")
    private String createdAt;

    public chatData(){}


    public Integer getId() {
        return id;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public Integer getReceiverId() {
        return receiverId;
    }

    public Integer getSenderId() {
        return senderId;
    }

    public String getContent() {
        return content;
    }

    public String getReadAt() {
        return readAt;
    }

    public String getType() {
        return type;
    }

}

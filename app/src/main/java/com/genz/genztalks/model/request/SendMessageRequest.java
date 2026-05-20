package com.genz.genztalks.model.request;

import com.google.gson.annotations.SerializedName;

public class SendMessageRequest {

    @SerializedName("receiver_id")
    private int receiverId;

    @SerializedName("content")
    private String content;

    @SerializedName("type")
    private String type;
    public SendMessageRequest(int receiverId, String content, String type) {
        this.receiverId = receiverId;
        this.content = content;
        this.type = type;
    }

    public int getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(int receiverId) {
        this.receiverId = receiverId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}

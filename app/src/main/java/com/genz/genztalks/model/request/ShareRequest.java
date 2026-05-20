package com.genz.genztalks.model.request;

import com.google.gson.annotations.SerializedName;

public class ShareRequest {


    @SerializedName("receiver_id")
    private int receiverId;

    public ShareRequest(int receiverId) {
        this.receiverId = receiverId;
    }

    public int getReceiverId() {
        return receiverId;
    }
}

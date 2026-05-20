package com.genz.genztalks.model.request;

import com.google.gson.annotations.SerializedName;

public class ConversationDeleteRequest {

    @SerializedName("partner_id")
    private int partnerId;

    public ConversationDeleteRequest(int partnerId) {
        this.partnerId = partnerId;
    }

    public int getPartnerId() {
        return partnerId;
    }
}

package com.genz.genztalks.model.response;

import com.google.gson.annotations.SerializedName;

public class UnblockResponse {

    @SerializedName("message")
    private String messages;

    public UnblockResponse(){}

    public String getMessages() {
        return messages;
    }
}

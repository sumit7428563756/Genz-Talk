package com.genz.genztalks.model.response;

import com.google.gson.annotations.SerializedName;

public class BlockResponse {

    @SerializedName("message")
    private String messages;

    public BlockResponse(){}

    public String getMessages() {
        return messages;
    }
}

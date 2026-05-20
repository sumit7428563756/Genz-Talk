package com.genz.genztalks.model.response;

import com.google.gson.annotations.SerializedName;

public class CreatePostResponse {

    @SerializedName("success")
    private boolean success;

    @SerializedName("message")
    private String message;

    public CreatePostResponse() {
    }

    public Boolean getSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }
}

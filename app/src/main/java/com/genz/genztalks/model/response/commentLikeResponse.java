package com.genz.genztalks.model.response;

import com.google.gson.annotations.SerializedName;

public class commentLikeResponse {

    @SerializedName("message")
    public String message;


    @SerializedName("is_liked")
    public boolean isLiked;


    public commentLikeResponse(){}

    public String getMessage() {
        return message;
    }

    public boolean isLiked() {
        return isLiked;
    }

    public void setLiked(boolean liked) {
        isLiked = liked;
    }
}

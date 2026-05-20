package com.genz.genztalks.model.response;

import com.google.gson.annotations.SerializedName;

public class LikeResponse {

    @SerializedName("message")
    private String message;

    @SerializedName("is_liked")
    private Boolean isLiked;

    public LikeResponse(){
    }

    public String getMessage(){return message;}

    public Boolean getIsLiked(){return isLiked;}

    public void setIsLiked(Boolean value) {
        this.isLiked = value;
    }
}

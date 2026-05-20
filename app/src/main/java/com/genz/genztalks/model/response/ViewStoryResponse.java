package com.genz.genztalks.model.response;

import com.google.gson.annotations.SerializedName;

public class ViewStoryResponse {


    @SerializedName("success")
    private boolean success;

    @SerializedName("message")
    private String message;

    public  ViewStoryResponse() {
    }

    public Boolean getSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

}

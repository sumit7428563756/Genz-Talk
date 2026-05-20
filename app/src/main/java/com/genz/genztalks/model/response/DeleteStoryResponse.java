package com.genz.genztalks.model.response;

import com.google.gson.annotations.SerializedName;

public class DeleteStoryResponse {

    @SerializedName("message")
    private String message;

    public DeleteStoryResponse(){}

    public String getMessage(){return message;}
}

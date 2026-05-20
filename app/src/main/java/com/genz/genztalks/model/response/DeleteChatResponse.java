package com.genz.genztalks.model.response;

import com.google.gson.annotations.SerializedName;

public class DeleteChatResponse {

    @SerializedName("message")
    private String message;

    public DeleteChatResponse(){}

    public String getMessage(){return message;}
}

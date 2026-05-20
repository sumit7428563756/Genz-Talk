package com.genz.genztalks.model.response;

import com.google.gson.annotations.SerializedName;

public class DeletePostResponse {

    @SerializedName("message")
    private String message;

    public DeletePostResponse(){}

    public String getMessage(){return message;}
}

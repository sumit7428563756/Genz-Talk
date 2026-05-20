package com.genz.genztalks.model.response;

import com.google.gson.annotations.SerializedName;

public class FollowResponse {

    @SerializedName("message")
    private String message;

    public  FollowResponse(){}


    public String getMessage(){return message;}
}

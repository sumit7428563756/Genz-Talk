package com.genz.genztalks.model.response;

import com.google.gson.annotations.SerializedName;

public class DeleteNotificationResponse {

    @SerializedName("message")
    private String message;

    public DeleteNotificationResponse(){}

    public String getMessage(){return message;}
}

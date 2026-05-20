package com.genz.genztalks.model.response;

import com.google.gson.annotations.SerializedName;

public class updateProfileResponse {

    @SerializedName("message")
    private String message;

    public updateProfileResponse(){
    }

    public String getMessage(){return message;}
}

package com.genz.genztalks.model.response;

import com.google.gson.annotations.SerializedName;

public class FavApplyResponse {

    @SerializedName("message")
    private String message;

    public FavApplyResponse(){}

    public String getMessage() {
        return message;
    }
}

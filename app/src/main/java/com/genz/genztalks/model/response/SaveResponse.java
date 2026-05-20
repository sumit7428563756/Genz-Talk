package com.genz.genztalks.model.response;

import com.google.gson.annotations.SerializedName;

public class SaveResponse {

    @SerializedName("message")
    private String Message;

    @SerializedName("is_saved")
    private boolean isSaved;

    public SaveResponse(){}

    public boolean isSaved() {
        return isSaved;
    }

    public String getMessage() {
        return Message;
    }
}

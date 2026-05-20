package com.genz.genztalks.model.request;

import com.google.gson.annotations.SerializedName;

import java.io.File;
import java.util.ArrayList;
import com.google.gson.annotations.SerializedName;

public class CreatePostRequest {

    @SerializedName("caption")
    private String caption;

    @SerializedName("type")
    private String type;

    public CreatePostRequest(String caption, String type) {
        this.caption = caption;
        this.type = type;
    }

    public String getCaption() {
        return caption;
    }

    public String getType() {
        return type;
    }
}


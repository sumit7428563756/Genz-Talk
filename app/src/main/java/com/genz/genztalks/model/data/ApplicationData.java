package com.genz.genztalks.model.data;

import com.google.gson.annotations.SerializedName;

public class ApplicationData {

    @SerializedName("status")
    private String status;

    @SerializedName("created_at")
    private String createdAt;

    public String getStatus() {
        return status;
    }

    public String getCreatedAt() {
        return createdAt;
    }
}
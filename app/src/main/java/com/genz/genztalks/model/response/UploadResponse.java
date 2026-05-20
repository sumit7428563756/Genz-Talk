package com.genz.genztalks.model.response;

import com.google.gson.annotations.SerializedName;

public class UploadResponse {

    @SerializedName("status")
    private boolean status;

    @SerializedName("file_url")
    private String fileUrl;

    public boolean isStatus() {
        return status;
    }

    public String getFileUrl() {
        return fileUrl;
    }
}
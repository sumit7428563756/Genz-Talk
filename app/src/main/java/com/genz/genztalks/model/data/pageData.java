package com.genz.genztalks.model.data;

import com.google.gson.annotations.SerializedName;

public class pageData {

    @SerializedName("title")
    private String title;

    @SerializedName("content")
    private String content;

    @SerializedName("updated_at")
    private String updatedAt;

    public pageData() {
    }

    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }
}

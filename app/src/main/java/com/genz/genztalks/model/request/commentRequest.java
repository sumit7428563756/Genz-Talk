package com.genz.genztalks.model.request;

import com.google.gson.annotations.SerializedName;

public class commentRequest {

    @SerializedName("content")
    private String content;

    @SerializedName("parent_id")
    private Integer parentId;

    // For normal comment
    public commentRequest(String content) {
        this.content = content;
        this.parentId = null;
    }

    public commentRequest(String content, Integer parentId) {
        this.content = content;
        this.parentId = parentId;
    }

    public String getContent() {
        return content;
    }

    public Integer getParentId() {
        return parentId;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public void setParentId(Integer parentId) {
        this.parentId = parentId;
    }
}
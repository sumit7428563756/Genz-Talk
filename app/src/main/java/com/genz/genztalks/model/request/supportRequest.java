package com.genz.genztalks.model.request;

import com.google.gson.annotations.SerializedName;

public class supportRequest {


    @SerializedName("subject")
    private String subject;

    @SerializedName("description")
    private String description;

    @SerializedName("category")
    private String category;

    @SerializedName("call_id")
    private Integer callId;

    public supportRequest(String subject, String description, String category, Integer callId) {
        this.subject = subject;
        this.description = description;
        this.category = category;
        this.callId = callId;
    }
}

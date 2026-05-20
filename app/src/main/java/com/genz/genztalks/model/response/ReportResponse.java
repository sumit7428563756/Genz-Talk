package com.genz.genztalks.model.response;

import com.google.gson.annotations.SerializedName;

public class ReportResponse {

    @SerializedName("message")
    private String messages;

    public ReportResponse(){}

    public String getMessages() {
        return messages;
    }
}

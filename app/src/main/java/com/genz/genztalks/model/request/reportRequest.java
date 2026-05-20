package com.genz.genztalks.model.request;

import com.google.gson.annotations.SerializedName;

public class reportRequest {

    @SerializedName("reported_id")
    private Integer reportedId;

    @SerializedName("reason")
    private String reason;

    public reportRequest(Integer reportedId, String reason) {
        this.reportedId = reportedId;
        this.reason = reason;
    }

    public Integer getReportedId() {
        return reportedId;
    }

    public String getReason() {
        return reason;
    }
}

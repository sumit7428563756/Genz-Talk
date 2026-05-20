package com.genz.genztalks.model.data;

import com.google.gson.annotations.SerializedName;

public class ticketData {
    @SerializedName("id")
    private Integer id;

    @SerializedName("user_id")
    private Integer userId;

    @SerializedName("call_id")
    private Integer callId;

    @SerializedName("category")
    private String category;

    @SerializedName("subject")
    private String subject;

    @SerializedName("description")
    private String description;

    @SerializedName("status")
    private String status;

    @SerializedName("admin_remarks")
    private String adminRemarks;

    @SerializedName("created_at")
    private String createdAt;

    public String getCategory() {
        return category;
    }

    public String getSubject() {
        return subject;
    }

    public String getDescription() {
        return description;
    }

    public String getStatus() {
        return status;
    }

    public String getCreatedAt() {
        return createdAt;
    }
}

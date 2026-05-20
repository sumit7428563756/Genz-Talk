package com.genz.genztalks.model.data;

import com.google.gson.annotations.SerializedName;

public class transactionData {


    @SerializedName("id")
    private Integer id;

    @SerializedName("user_id")
    private Integer userId;

    @SerializedName("amount")
    private String amount;

    @SerializedName("type")
    private String type;

    @SerializedName("description")
    private String description;

    @SerializedName("reference_id")
    private String referenceId;

    @SerializedName("created_at")
    private String createdAt;

    @SerializedName("status")
    private String status;

    public transactionData(){}

    public Integer getId() {
        return id;
    }

    public Integer getUserId() {
        return userId;
    }

    public String getAmount() {
        return amount;
    }

    public String getType() {
        return type;
    }

    public String getDescription() {
        return description;
    }


    public String getReferenceId() {
        return referenceId;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public String getStatus() {
        return status;
    }
}

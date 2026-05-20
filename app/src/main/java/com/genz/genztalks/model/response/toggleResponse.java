package com.genz.genztalks.model.response;

import com.google.gson.annotations.SerializedName;

public class toggleResponse {

    @SerializedName("success")
    private boolean success;

    @SerializedName("message")
    private String message;

    @SerializedName("availability_status")
    private String availabilityStatus;

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public String getAvailabilityStatus() {
        return availabilityStatus;
    }
}

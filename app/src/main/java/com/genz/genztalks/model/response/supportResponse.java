package com.genz.genztalks.model.response;

import com.google.gson.annotations.SerializedName;

public class supportResponse {


    @SerializedName("success")
    private boolean success;

    @SerializedName("message")
    private String message;

    @SerializedName("ticket_id")
    private int ticketId;

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public int getTicketId() {
        return ticketId;
    }

}

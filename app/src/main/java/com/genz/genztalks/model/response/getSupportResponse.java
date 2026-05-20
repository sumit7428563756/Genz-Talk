package com.genz.genztalks.model.response;

import com.genz.genztalks.model.data.ticketData;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class getSupportResponse {

    @SerializedName("success")
    private Boolean success;

    @SerializedName("count")
    private Integer count;

    @SerializedName("tickets")
    private List<ticketData> tickets;

    public Boolean getSuccess() {
        return success;
    }

    public Integer getCount() {
        return count;
    }

    public List<ticketData> getTickets() {
        return tickets;
    }
}

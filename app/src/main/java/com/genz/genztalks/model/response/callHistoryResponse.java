package com.genz.genztalks.model.response;

import com.genz.genztalks.model.data.callHistoryData;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class callHistoryResponse {

    @SerializedName("success")
    private boolean success;

    @SerializedName("count")
    private int count;

    @SerializedName("history")
    private List<callHistoryData> history;

    public boolean isSuccess() {
        return success;
    }

    public int getCount() {
        return count;
    }

    public List<callHistoryData> getHistory() {
        return history;
    }
}

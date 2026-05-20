package com.genz.genztalks.model.response;

import com.genz.genztalks.model.data.blockedData;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class getBlockedResponse {

    @SerializedName("blocked_users")
    private List<blockedData> blockedData;


    public getBlockedResponse() {
    }

    public List<blockedData> getBlockedData() {
        return blockedData;
    }
}

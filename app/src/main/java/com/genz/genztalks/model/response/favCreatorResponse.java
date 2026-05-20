package com.genz.genztalks.model.response;

import com.genz.genztalks.model.data.creatorData;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class favCreatorResponse {

    @SerializedName("success")
    private boolean success;

    @SerializedName("creators")
    private List<creatorData> creatorData;

    public favCreatorResponse(){}

    public boolean isSuccess() {
        return success;
    }

    public List<creatorData> getCreatorData() {
        return creatorData;
    }
}

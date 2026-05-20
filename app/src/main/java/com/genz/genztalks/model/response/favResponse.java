package com.genz.genztalks.model.response;

import com.genz.genztalks.model.data.requirementsData;
import com.google.gson.annotations.SerializedName;

import kotlinx.serialization.SerialInfo;

public class favResponse {

    @SerializedName("success")
    private boolean success;

    @SerializedName("requirements")
    private requirementsData requirementsData;

    public favResponse(){}

    public boolean isSuccess() {
        return success;
    }

    public requirementsData getRequirementsData() {
        return requirementsData;
    }
}

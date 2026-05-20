package com.genz.genztalks.model.response;

import com.genz.genztalks.model.data.bundlesData;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class bundlesResponse {

    @SerializedName("bundles")
    private List<bundlesData> bundles;

    public bundlesResponse(){}

    public List<bundlesData> getBundles() {
        return bundles;
    }
}

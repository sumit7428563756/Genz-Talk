package com.genz.genztalks.model.response;

import com.genz.genztalks.model.data.MembershipData;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class membershipResponse {

    @SerializedName("success")
    private boolean success;

    @SerializedName("bundles")
    private List<MembershipData> plans;

    public boolean isSuccess() {
        return success;
    }

    public List<MembershipData> getPlans() {
        return plans;
    }
}

package com.genz.genztalks.model.response;

import com.genz.genztalks.model.data.MembershipData;
import com.genz.genztalks.model.data.myMembershipData;
import com.google.gson.annotations.SerializedName;

import java.util.List;
public class myMembershipResponse {

    @SerializedName("success")
    private boolean success;

    @SerializedName("has_membership")
    private boolean hasMembership;

    @SerializedName("membership")
    private myMembershipData membership;

    @SerializedName("status")
    private String status;

    public boolean isSuccess() {
        return success;
    }

    public boolean isHasMembership() {
        return hasMembership;
    }

    public myMembershipData getMembership() {
        return membership;
    }

    public String getStatus() {
        return status;
    }
}
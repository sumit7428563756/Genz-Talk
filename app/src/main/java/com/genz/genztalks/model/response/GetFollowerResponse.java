package com.genz.genztalks.model.response;

import com.genz.genztalks.model.data.followerData;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class GetFollowerResponse {

    @SerializedName("followers")
    private List<followerData> followers;

    public GetFollowerResponse(){}

    public List<followerData> getFollowers(){return followers;}
}

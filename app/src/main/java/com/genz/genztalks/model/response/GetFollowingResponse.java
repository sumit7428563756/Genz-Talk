package com.genz.genztalks.model.response;

import com.genz.genztalks.model.data.followerData;
import com.genz.genztalks.model.data.followingData;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class GetFollowingResponse {

    @SerializedName("following")
    private List<followingData> following;

    public GetFollowingResponse(){}

    public List<followingData> getFollowing(){return following;}
}

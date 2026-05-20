package com.genz.genztalks.model.response;

import com.genz.genztalks.model.data.feedData;
import com.genz.genztalks.model.data.profileData;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class GetFeedResponse {


    @SerializedName("feed")
    private List<feedData> feedData;

    public GetFeedResponse(){
    }

    public List<feedData>  getFeedData(){return feedData;}

}

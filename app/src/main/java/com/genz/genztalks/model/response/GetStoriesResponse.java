package com.genz.genztalks.model.response;

import com.genz.genztalks.model.data.StoriesData;
import com.genz.genztalks.model.data.notificationData;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class GetStoriesResponse {

    @SerializedName("stories")
    private List<StoriesData> Stories;



    public GetStoriesResponse(){
    }

    public List<StoriesData> getStories() {
        return Stories;
    }
}

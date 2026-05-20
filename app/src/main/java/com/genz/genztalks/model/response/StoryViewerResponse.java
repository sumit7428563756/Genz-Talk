package com.genz.genztalks.model.response;

import com.genz.genztalks.model.data.viewersData;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class StoryViewerResponse {

    @SerializedName("viewers")
    private List<viewersData> viewers;

    @SerializedName("count")
    private Integer count;


    public StoryViewerResponse() {
    }

    public Integer getCount() {
        return count;
    }

    public List<viewersData> getViewers() {
        return viewers;
    }

}

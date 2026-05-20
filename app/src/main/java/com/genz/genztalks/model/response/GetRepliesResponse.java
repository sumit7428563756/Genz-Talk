package com.genz.genztalks.model.response;

import com.genz.genztalks.model.data.repliesData;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class GetRepliesResponse {

    @SerializedName("replies")
    private List<repliesData> Replies;

    public GetRepliesResponse(){}

    public List<repliesData> getReplies() {
        return Replies;
    }
}

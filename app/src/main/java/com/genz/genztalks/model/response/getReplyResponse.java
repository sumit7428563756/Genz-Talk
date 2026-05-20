package com.genz.genztalks.model.response;

import com.genz.genztalks.model.data.replyData;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class getReplyResponse {

    @SerializedName("replies")
    private List<replyData> replies;


    public getReplyResponse(){}

    public List<replyData> getReplies() {
        return replies;
    }

}

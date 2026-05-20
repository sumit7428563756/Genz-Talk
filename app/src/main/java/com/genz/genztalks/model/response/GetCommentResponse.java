package com.genz.genztalks.model.response;

import com.genz.genztalks.model.data.commentData;
import com.genz.genztalks.model.data.getCommentData;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class GetCommentResponse {

    @SerializedName("comments")
    private List<getCommentData> comments;

    public GetCommentResponse(){
    }

    public List<getCommentData> getComments(){return comments;}
}

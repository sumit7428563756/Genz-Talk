package com.genz.genztalks.model.response;

import com.genz.genztalks.model.data.commentData;
import com.genz.genztalks.model.data.replyData;
import com.google.gson.annotations.SerializedName;

public class replyResponse {

    @SerializedName("Comment added")
    private String commentAdded;

    @SerializedName("comment")
    private replyData comment;

    public replyResponse(){
    }

    public String getCommentAdded(){return commentAdded;}

    public replyData getComment(){return comment;}
}

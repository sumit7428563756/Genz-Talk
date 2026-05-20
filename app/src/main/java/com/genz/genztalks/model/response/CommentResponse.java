package com.genz.genztalks.model.response;

import com.genz.genztalks.model.data.commentData;
import com.genz.genztalks.model.data.getCommentData;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class CommentResponse {

    @SerializedName("Comment added")
    private String commentAdded;

    @SerializedName("comment")
    private getCommentData comment;

    public CommentResponse(){
    }

    public String getCommentAdded(){return commentAdded;}

    public getCommentData getComment(){return comment;}
}

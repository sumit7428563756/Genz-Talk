package com.genz.genztalks.model.response;

import com.genz.genztalks.model.data.postData;
import com.genz.genztalks.model.data.profileData;
import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;

public class userPostResponse {

    @SerializedName("posts")
    private ArrayList<postData> userPost;

    public userPostResponse() {
    }

    public ArrayList<postData> getUserPost() {
        return userPost;
    }

}

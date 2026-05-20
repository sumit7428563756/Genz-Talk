package com.genz.genztalks.model.response;

import com.genz.genztalks.model.data.postData;
import com.google.gson.annotations.SerializedName;

public class postResponse {

        @SerializedName("post")
        private postData postData;

        public postResponse(){}

    public postData getPostData() {
        return postData;
    }
}

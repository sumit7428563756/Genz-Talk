package com.genz.genztalks.model.request;

import com.google.gson.annotations.SerializedName;

public class CreateStoryRequest {

        @SerializedName("type")
        private String type;

        public CreateStoryRequest( String type) {
            this.type = type;
        }


        public String getType() {
            return type;
        }

}

package com.genz.genztalks.model.response;

import com.genz.genztalks.model.data.ApplicationData;
import com.google.gson.annotations.SerializedName;

public class fcmTokenResponse {


        @SerializedName("success")
        private boolean success;

        @SerializedName("message")
        private String message;

        public boolean isSuccess() {
            return success;
        }

    public String getMessage() {
        return message;
    }
}

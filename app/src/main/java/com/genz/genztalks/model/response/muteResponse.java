package com.genz.genztalks.model.response;

import com.google.gson.annotations.SerializedName;

public class muteResponse {

        @SerializedName("success")
        public boolean Success;

        @SerializedName("is_muted")
        public boolean  isMuted;


        public muteResponse(){}

        public boolean isSuccess() {
            return Success;
        }

        public boolean isMuted() {
            return isMuted;
        }


}

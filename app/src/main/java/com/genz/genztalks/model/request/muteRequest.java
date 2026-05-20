package com.genz.genztalks.model.request;

import com.google.gson.annotations.SerializedName;

public class muteRequest {

        @SerializedName("partner_id")
        private Integer partnerId;

        public muteRequest (Integer partnerId) {
            this.partnerId = partnerId;
        }
    }


